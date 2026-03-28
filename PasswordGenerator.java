import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String password1 = "admin123";
        String password2 = "123456";
        
        String hash1 = encoder.encode(password1);
        String hash2 = encoder.encode(password2);
        
        System.out.println("Password: " + password1);
        System.out.println("Hash: " + hash1);
        System.out.println("Matches: " + encoder.matches(password1, hash1));
        System.out.println();
        System.out.println("Password: " + password2);
        System.out.println("Hash: " + hash2);
        System.out.println("Matches: " + encoder.matches(password2, hash2));
    }
}
