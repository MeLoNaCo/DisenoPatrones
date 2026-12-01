package org.example.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Patron Creacional: SINGLETON + Failover Resiliente Multi-Motor + Mini-Pool de Conexiones.
 * Permite trabajar con MySQL local (XAMPP) y hacer conmutacion automatica
 * hacia PostgreSQL en la nube (Supabase) si el servidor local no esta disponible,
 * reutilizando conexiones abiertas para reducir latencia TLS en redes lentas.
 */
public class ConexionDB {

    private static final int MAX_POOL_SIZE = 4;
    private static final long VALIDATE_IDLE_MS = 15_000L;
    private static final long MAX_IDLE_MS = 120_000L;

    private static final class PooledEntry {
        final Connection conn;
        final long lastUsedMs;

        PooledEntry(Connection conn, long lastUsedMs) {
            this.conn = conn;
            this.lastUsedMs = lastUsedMs;
        }
    }

    private static volatile ConexionDB instancia;

    private final Properties props = new Properties();
    private final ConcurrentLinkedDeque<PooledEntry> poolMysql = new ConcurrentLinkedDeque<>();
    private final ConcurrentLinkedDeque<PooledEntry> poolPostgres = new ConcurrentLinkedDeque<>();
    private ModoConexion modoConfigurado = ModoConexion.AUTO;
    private volatile MotorBD motorActivo = null;
    private volatile boolean conectado = false;
    private volatile String ultimoDetalleEstado = "Sin verificar";

    private ConexionDB() {
        cargarPropiedades();
        Runtime.getRuntime().addShutdownHook(new Thread(this::vaciarPools));
    }

    public static ConexionDB getInstancia() {
        if (instancia == null) {
            synchronized (ConexionDB.class) {
                if (instancia == null) {
                    instancia = new ConexionDB();
                }
            }
        }
        return instancia;
    }

    private void cargarPropiedades() {
        // 1. Primero intenta leer ./db.properties externo (util junto al JAR en sustentacion)
        File externo = new File("db.properties");
        if (externo.exists() && externo.isFile()) {
            try (InputStream in = new FileInputStream(externo);
                 InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                props.load(reader);
                inicializarModoDesdeProps();
                return;
            } catch (IOException ex) {
                System.err.println("[ConexionDB] No se pudo leer ./db.properties externo: " + ex.getMessage());
            }
        }

        // 2. Si no hay externo, carga desde src/main/resources/db.properties
        try (InputStream in = ConexionDB.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    props.load(reader);
                }
            }
        } catch (IOException ex) {
            System.err.println("[ConexionDB] Error cargando db.properties interno: " + ex.getMessage());
        }
        inicializarModoDesdeProps();
    }

    private void inicializarModoDesdeProps() {
        String rawMode = System.getenv("DB_MODE");
        if (rawMode == null || rawMode.isBlank()) {
            rawMode = props.getProperty("db.mode", "AUTO");
        }
        try {
            modoConfigurado = ModoConexion.valueOf(rawMode.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            modoConfigurado = ModoConexion.AUTO;
        }
    }

    /**
     * Firma conservada por compatibilidad con todos los DAOs existentes del equipo.
     */
    public static Connection getConnection()
            throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        return getInstancia().abrirConexion();
    }

    public synchronized void cambiarModo(ModoConexion nuevoModo) {
        if (nuevoModo != null) {
            vaciarPools();
            this.modoConfigurado = nuevoModo;
            this.motorActivo = null;
            this.conectado = false;
            resolverMotorActivo();
        }
    }

    public ModoConexion getModoConfigurado() {
        return modoConfigurado;
    }

    /**
     * Determina y devuelve el motor activo (MYSQL o POSTGRESQL) segun disponibilidad.
     */
    public MotorBD getMotorActivo() {
        if (motorActivo == null) {
            resolverMotorActivo();
        }
        return motorActivo != null ? motorActivo : MotorBD.MYSQL;
    }

    public boolean isConectado() {
        return conectado;
    }

    public String getResumenEstado() {
        if (motorActivo == null) {
            resolverMotorActivo();
        }
        if (!conectado) {
            return "Sin conexión BD (" + ultimoDetalleEstado + ")";
        }
        return motorActivo == MotorBD.POSTGRESQL ? "BD: Supabase Cloud" : "BD: Local (MySQL)";
    }

    public synchronized void resolverMotorActivo() {
        switch (modoConfigurado) {
            case MYSQL_LOCAL:
                probarYActivarMySql(true);
                break;
            case SUPABASE_CLOUD:
                probarYActivarPostgres(true);
                break;
            case AUTO:
            default:
                if (!probarYActivarMySql(false)) {
                    System.out.println("[ConexionDB] MySQL local no disponible. Conmutando a Supabase (PostgreSQL)...");
                    probarYActivarPostgres(false);
                }
                break;
        }
    }

    private Connection abrirConexion() throws SQLException, ClassNotFoundException {
        if (motorActivo == null) {
            resolverMotorActivo();
        }

        if (modoConfigurado == ModoConexion.MYSQL_LOCAL) {
            Connection cn = obtenerConexionPool(MotorBD.MYSQL);
            conectado = true;
            motorActivo = MotorBD.MYSQL;
            return cn;
        }

        if (modoConfigurado == ModoConexion.SUPABASE_CLOUD) {
            Connection cn = obtenerConexionPool(MotorBD.POSTGRESQL);
            conectado = true;
            motorActivo = MotorBD.POSTGRESQL;
            return cn;
        }

        // Modo AUTO: intenta el motor activo; si cae en caliente, intenta el respaldo
        if (motorActivo == MotorBD.MYSQL) {
            try {
                Connection cn = obtenerConexionPool(MotorBD.MYSQL);
                conectado = true;
                return cn;
            } catch (SQLException ex) {
                System.err.println("[ConexionDB] Falló MySQL local en caliente, intentando Supabase...");
                Connection cnCloud = obtenerConexionPool(MotorBD.POSTGRESQL);
                motorActivo = MotorBD.POSTGRESQL;
                conectado = true;
                return cnCloud;
            }
        } else {
            try {
                Connection cn = obtenerConexionPool(MotorBD.POSTGRESQL);
                conectado = true;
                motorActivo = MotorBD.POSTGRESQL;
                return cn;
            } catch (SQLException ex) {
                Connection cnLocal = obtenerConexionPool(MotorBD.MYSQL);
                motorActivo = MotorBD.MYSQL;
                conectado = true;
                return cnLocal;
            }
        }
    }

    private Connection obtenerConexionPool(MotorBD motor) throws SQLException, ClassNotFoundException {
        ConcurrentLinkedDeque<PooledEntry> pool = poolPara(motor);
        long ahora = System.currentTimeMillis();
        PooledEntry entry;
        while ((entry = pool.pollFirst()) != null) {
            if (ahora - entry.lastUsedMs > MAX_IDLE_MS) {
                cerrarSilencioso(entry.conn);
                continue;
            }
            try {
                if (entry.conn.isClosed()) {
                    continue;
                }
                if (ahora - entry.lastUsedMs > VALIDATE_IDLE_MS && !entry.conn.isValid(1)) {
                    cerrarSilencioso(entry.conn);
                    continue;
                }
                return envolverParaPool(entry.conn, motor);
            } catch (SQLException ex) {
                cerrarSilencioso(entry.conn);
            }
        }
        Connection nueva = motor == MotorBD.POSTGRESQL ? conectarPostgres() : conectarMySql();
        return envolverParaPool(nueva, motor);
    }

    private Connection envolverParaPool(Connection real, MotorBD motor) {
        AtomicBoolean cerrado = new AtomicBoolean(false);
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("close".equals(name)) {
                        if (cerrado.compareAndSet(false, true)) {
                            devolverAlPool(real, motor);
                        }
                        return null;
                    }
                    if ("isClosed".equals(name)) {
                        return cerrado.get() || real.isClosed();
                    }
                    if (cerrado.get()) {
                        throw new SQLException("La conexión ya fue cerrada.");
                    }
                    try {
                        return method.invoke(real, args);
                    } catch (InvocationTargetException ex) {
                        throw ex.getTargetException();
                    }
                }
        );
    }

    private void devolverAlPool(Connection real, MotorBD motor) {
        if (real == null) {
            return;
        }
        try {
            if (real.isClosed()) {
                return;
            }
            if (!real.getAutoCommit()) {
                try {
                    real.rollback();
                } catch (SQLException ignored) {
                }
                real.setAutoCommit(true);
            }
            ConcurrentLinkedDeque<PooledEntry> pool = poolPara(motor);
            if (pool.size() >= MAX_POOL_SIZE) {
                cerrarSilencioso(real);
                return;
            }
            pool.offerFirst(new PooledEntry(real, System.currentTimeMillis()));
        } catch (SQLException ex) {
            cerrarSilencioso(real);
        }
    }

    private ConcurrentLinkedDeque<PooledEntry> poolPara(MotorBD motor) {
        return motor == MotorBD.POSTGRESQL ? poolPostgres : poolMysql;
    }

    private void vaciarPools() {
        vaciarPool(poolMysql);
        vaciarPool(poolPostgres);
    }

    private void vaciarPool(ConcurrentLinkedDeque<PooledEntry> pool) {
        PooledEntry entry;
        while ((entry = pool.pollFirst()) != null) {
            cerrarSilencioso(entry.conn);
        }
    }

    private void cerrarSilencioso(Connection cn) {
        if (cn != null) {
            try {
                cn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private boolean probarYActivarMySql(boolean estricto) {
        try {
            Connection cn = conectarMySql();
            devolverAlPool(cn, MotorBD.MYSQL);
            motorActivo = MotorBD.MYSQL;
            conectado = true;
            ultimoDetalleEstado = "Conectado a MySQL Local";
            return true;
        } catch (Exception ex) {
            if (estricto) {
                motorActivo = MotorBD.MYSQL;
                conectado = false;
            }
            ultimoDetalleEstado = "MySQL: " + ex.getMessage();
            return false;
        }
    }

    private boolean probarYActivarPostgres(boolean estricto) {
        try {
            Connection cn = conectarPostgres();
            devolverAlPool(cn, MotorBD.POSTGRESQL);
            motorActivo = MotorBD.POSTGRESQL;
            conectado = true;
            ultimoDetalleEstado = "Conectado a Supabase PostgreSQL";
            return true;
        } catch (Exception ex) {
            if (estricto || motorActivo == null) {
                motorActivo = MotorBD.POSTGRESQL;
                conectado = false;
            }
            ultimoDetalleEstado = "Supabase: " + ex.getMessage();
            return false;
        }
    }

    private Connection conectarMySql() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String url = props.getProperty("mysql.url",
                "jdbc:mysql://localhost:3306/restaurante_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&connectTimeout=2000&socketTimeout=5000");
        String user = props.getProperty("mysql.user", "root");
        String pass = props.getProperty("mysql.password", "");

        Properties connProps = new Properties();
        connProps.setProperty("user", user);
        connProps.setProperty("password", pass);
        return DriverManager.getConnection(url, connProps);
    }

    private Connection conectarPostgres() throws SQLException, ClassNotFoundException {
        Class.forName("org.postgresql.Driver");
        String customUrl = System.getenv("SUPABASE_JDBC_URL");
        if (customUrl == null || customUrl.isBlank()) {
            customUrl = props.getProperty("postgres.url", "").trim();
        }

        String host = props.getProperty("postgres.host", "db.jnbsghlfyqfpwmlggvsx.supabase.co").trim();
        String port = props.getProperty("postgres.port", "5432").trim();
        String db = props.getProperty("postgres.db", "postgres").trim();
        String user = props.getProperty("postgres.user", "postgres").trim();
        String pass = props.getProperty("postgres.password", "diseñodepatrones");
        boolean ssl = Boolean.parseBoolean(props.getProperty("postgres.ssl", "true"));

        String url = !customUrl.isEmpty()
                ? customUrl
                : String.format("jdbc:postgresql://%s:%s/%s?connectTimeout=10%s",
                        host, port, db, ssl ? "&sslmode=require" : "");

        Properties connProps = new Properties();
        connProps.setProperty("user", user);
        connProps.setProperty("password", pass);
        return DriverManager.getConnection(url, connProps);
    }
}
