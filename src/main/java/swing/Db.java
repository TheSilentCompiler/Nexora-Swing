package swing;

import java.sql.*;
import java.util.*;

/** JDBC is the storage adapter; custom DSA classes stay separate from SQL. */
public final class Db {
    private Db() {}
    private static String url() { return System.getenv().getOrDefault("NEXORA_DB_URL", "jdbc:mysql://localhost:3306/nexora_swing?useSSL=false&serverTimezone=UTC"); }
    private static String user() { return System.getenv().getOrDefault("NEXORA_DB_USER", "root"); }
    private static String pass() { return System.getenv().getOrDefault("NEXORA_DB_PASSWORD", ""); }
    public static Connection connect() throws SQLException { return DriverManager.getConnection(url(), user(), pass()); }
    public static void check() throws SQLException { try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT COUNT(*) FROM users")) { r.next(); } }

    public static List<Map<String,Object>> query(String sql, Object... args) throws SQLException {
        try(Connection c=connect(); PreparedStatement p=prepare(c,sql,args); ResultSet r=p.executeQuery()) {
            ArrayList<Map<String,Object>> rows=new ArrayList<>();
            ResultSetMetaData meta=r.getMetaData();
            while(r.next()) { Map<String,Object> row=new LinkedHashMap<>(); for(int i=1;i<=meta.getColumnCount();i++) row.put(meta.getColumnLabel(i), r.getObject(i)); rows.add(row); }
            return rows;
        }
    }
    public static int update(String sql, Object... args) throws SQLException {
        try(Connection c=connect(); PreparedStatement p=prepare(c,sql,args)) { return p.executeUpdate(); }
    }
    public static long insert(String sql, Object... args) throws SQLException {
        try(Connection c=connect(); PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            bind(p,args); p.executeUpdate();
            try(ResultSet keys=p.getGeneratedKeys()) { if(keys.next()) return keys.getLong(1); }
            throw new SQLException("No generated key for INSERT");
        }
    }
    public static PreparedStatement prepare(Connection c,String sql,Object... args) throws SQLException { PreparedStatement p=c.prepareStatement(sql);bind(p,args);return p; }
    private static void bind(PreparedStatement p,Object[] args) throws SQLException {
        for(int i=0;i<args.length;i++) {
            Object v=args[i]; if(v instanceof java.time.LocalDate d) p.setDate(i+1,java.sql.Date.valueOf(d)); else p.setObject(i+1,v);
        }
    }
    public static String str(Map<String,Object> r,String col) { return Objects.toString(r.get(col),""); }
    public static long lng(Map<String,Object> r,String col) { return ((Number)r.get(col)).longValue(); }
    public static int integer(Map<String,Object> r,String col) { Object x=r.get(col); return x instanceof Boolean b ? (b ? 1:0):((Number)x).intValue(); }
    public static double dec(Map<String,Object> r,String col) { return ((Number)r.get(col)).doubleValue(); }
}
