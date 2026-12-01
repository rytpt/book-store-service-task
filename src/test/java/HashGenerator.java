import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGenerator {
    public static void main(String[] args) {
        var encoder = new BCryptPasswordEncoder();
        for (String p : new String[]{"pass123", "abc456", "qwerty789", "secret567", "mypassword", "letmein1230", "pass4321", "securepwd", "access123", "1234abcd", "password123", "securepass", "abc123", "pass456", "letmein789", "adminpass", "mypassword", "test123", "qwerty123", "pass789"}) {
            System.out.println(p + " -> " + encoder.encode(p));
        }
    }
}