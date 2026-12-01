package swing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2 replaces the prototype's educational, non-cryptographic password hash. */
public final class Passwords {
    private Passwords() {}
    private static final int ITERATIONS=150000;
    public static String hash(char[] password) {
        byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
        return "pbkdf2$"+ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(derive(password,salt,ITERATIONS));
    }
    public static boolean verify(char[] password,String encoded) {
        try {
            String[] parts=encoded.split("\\$");
            if(parts.length!=4 || !parts[0].equals("pbkdf2")) return false;
            int rounds=Integer.parseInt(parts[1]);
            if(rounds < 10000 || rounds > 1000000) return false;
            byte[] salt=Base64.getDecoder().decode(parts[2]);
            byte[] desired=Base64.getDecoder().decode(parts[3]);
            return MessageDigest.isEqual(desired,derive(password,salt,rounds));
        } catch(Exception ex) {return false;}
    }
    private static byte[] derive(char[] password,byte[] salt,int rounds) {
        PBEKeySpec spec=new PBEKeySpec(password,salt,rounds,256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch(Exception ex) {throw new IllegalStateException("Password hashing unavailable",ex);}
        finally {spec.clearPassword();}
    }
}
