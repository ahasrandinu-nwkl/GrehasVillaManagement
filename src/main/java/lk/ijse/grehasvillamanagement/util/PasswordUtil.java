package lk.ijse.grehasvillamanagement.util;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    // Generate random salt
    public static String generateSalt() {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    // Convert password into hash
    public static String hashPassword(
            String password, String salt) throws Exception {

        byte[] saltBytes =
                Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                saltBytes,
                ITERATIONS,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash =
                    factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder()
                    .encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    // Verify entered password
    public static boolean verifyPassword(
            String password,
            String salt,
            String storedHash) throws Exception {

        String enteredHash =
                hashPassword(password, salt);

        return MessageDigest.isEqual(
                Base64.getDecoder().decode(enteredHash),
                Base64.getDecoder().decode(storedHash)
        );
    }
}