package authentication;

import java.util.List;
import java.util.Map;
import java.sql.SQLException;
import swing.Db;
import swing.Passwords;

/** Uses Yasir's original AVL tree for user-ID indexing, MySQL for durable records. */
public class AuthBridge {
    private final AuthAVLTree tree = new AuthAVLTree();
    public AuthBridge() throws SQLException {
        for(Map<String,Object> r:Db.query("SELECT id,email,password_hash FROM users ORDER BY id"))
            tree.importUser(Math.toIntExact(Db.lng(r,"id")),Db.str(r,"email"),Db.str(r,"password_hash"));
    }
    public long register(String email,char[] password) throws Exception {
        if(email==null||!email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalArgumentException("Enter a valid email address");
        if(password.length<8) throw new IllegalArgumentException("Use a password of at least 8 characters");
        String clean=email.trim().toLowerCase(java.util.Locale.ROOT);
        long id=Db.insert("INSERT INTO users(email,password_hash) VALUES (?,?)",clean,Passwords.hash(password));
        tree.importUser(Math.toIntExact(id),clean,"");
        return id;
    }
    public UserSession login(String email,char[] password) throws Exception {
        List<Map<String,Object>> rows=Db.query("SELECT id,email,password_hash FROM users WHERE email=?",email.trim().toLowerCase(java.util.Locale.ROOT));
        if(rows.isEmpty()||!Passwords.verify(password,Db.str(rows.get(0),"password_hash"))) throw new IllegalArgumentException("Incorrect email or password");
        long id=Db.lng(rows.get(0),"id");
        if(!tree.containsUserId(Math.toIntExact(id))) throw new IllegalStateException("AVL user lookup failed");
        return new UserSession(id,Db.str(rows.get(0),"email"));
    }
    public record UserSession(long id,String email) {}
}
