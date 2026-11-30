package org.example.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Patron Creacional: SINGLETON + Failover Resiliente Multi-Motor.
 * Permite trabajar con MySQL local (XAMPP) y hacer conmutacion automatica
 * hacia PostgreSQL en la nube (Supabase) si el servidor local no esta disponible.
 */
public class ConexionDB {

    private static volatile ConexionDB instancia;

    private final Properties props = new Properties();
    private ModoConexion modoConfigurado = ModoConexion.AUTO;
    private volatile MotorBD motorActivo = null;
    private volatile boolean conectado = false;
    private volatile String ultimoDetalleEstado = "Sin verificar";

    private ConexionDB() {
        cargarPropiedades();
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
            Connection cn = conectarMySql();
            conectado = true;
            motorActivo = MotorBD.MYSQL;
            return cn;
        }

        if (modoConfigurado == ModoConexion.SUPABASE_CLOUD) {
            Connection cn = conectarPostgres();
            conectado = true;
            motorActivo = MotorBD.POSTGRESQL;
            return cn;
        }

        // Modo AUTO: intenta el motor activo; si cae en caliente, intenta el respaldo
        if (motorActivo == MotorBD.MYSQL) {
            try {
                Connection cn = conectarMySql();
                conectado = true;
                return cn;
            } catch (SQLException ex) {
                System.err.println("[ConexionDB] Falló MySQL local en caliente, intentando Supabase...");
                Connection cnCloud = conectarPostgres();
                motorActivo = MotorBD.POSTGRESQL;
                conectado = true;
                return cnCloud;
            }
        } else {
            try {
                Connection cn = conectarPostgres();
                conectado = true;
                motorActivo = MotorBD.POSTGRESQL;
                return cn;
            } catch (SQLException ex) {
                Connection cnLocal = conectarMySql();
                motorActivo = MotorBD.MYSQL;
                conectado = true;
                return cnLocal;
            }
        }
    }

    private boolean probarYActivarMySql(boolean estricto) {
        try (Connection cn = conectarMySql()) {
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
        try (Connection cn = conectarPostgres()) {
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
