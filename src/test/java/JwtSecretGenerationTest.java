import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

class JwtSecretGenerationTest {


    @Test
    @Disabled
    @DisplayName("Use this one to generate your JWT_secret_key if needed")
    void generateStrongJwtSecret() throws NoSuchAlgorithmException {

        KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
        keyGen.init(256);
        SecretKey sk = keyGen.generateKey();

        String encodedKey = Base64.getEncoder().encodeToString(sk.getEncoded());

        System.out.println("\n--- YOUR NEW JWT SECRET ---");
        System.out.println(encodedKey);
        System.out.println("---------------------------\n");
    }
}
