# Reglas para crear DAOs

Proyecto Java (Swing + MySQL, procedimientos almacenados), paquete raíz org.example.
Los DAOs van en org.example.Repository, junto a ICrudDao, IProceso y ConexionDB.
Cada DAO implementa ICrudDao<Entidad> con las clases de dominio que YA existen.
No crees clases con sufijo "To".

## Formato (molde del profesor)
- Variables de instancia al inicio: Connection cn = null; Statement stm = null;
  PreparedStatement ps = null; ResultSet rs = null; String sql = "";
- Cada método obtiene la conexión con el método real de ConexionDB, usa try/catch/finally
  y cierra cn.close() en el finally.
- El catch es multi-excepción con throw e, ajustado a lo que ConexionDB realmente declara.
- Un método privado cargaLista(ResultSet) por DAO.
- Todos los métodos declaran throws Exception.
- Nombres exactos: create, update, delete, find, readAll, Procesar (con mayúscula).

Molde de lectura:

    @Override
    public List<X> readAll() throws Exception {
        List<X> lista = new ArrayList<>();
        try {
            cn = ConexionDB.getConnection();   // usar el método real de ConexionDB
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            lista = cargaLista(rs);
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return lista;
    }

## Diferencias que pido
- Usa CallableStatement: "{call sp_<entidad>_<accion>(?, ...)}".
  Acciones: insertar, actualizar, eliminar, buscar, listar.
- Nada de SELECT *; columnas en el mismo orden que cargaLista.
- Ids mezclados int/Long: usa getInt o getLong según el tipo real del campo.
- Si el id es autoincremental y la clase no tiene setId, no lo asignes. No agregues
  setters al dominio sin avisarme.
- Si la entidad tiene un campo "activa", delete hace baja lógica.
- Los procedimientos y tablas se AGREGAN al final de sql/script.sql (no lo reescribas).
  Usa la base de datos configurada en ConexionDB.

## Prohibido
No modifiques ConexionDB, ICrudDao, IProceso ni Repository. No agregues librerías.
No inventes entidades que no existan: sáltalas y anótalo.

## Eficiencia
- Lee SOLO los archivos que te nombre el prompt. No explores el proyecto.
- No ejecutes build ni tests; yo compilo en IntelliJ.
- Escribe cada archivo una sola vez. No repitas código en tu respuesta.

## Reporte final
Máximo 20 líneas: archivos creados o modificados, suposiciones y pendientes.
Sin explicar el código.