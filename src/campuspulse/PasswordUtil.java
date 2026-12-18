
package campuspulse;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    // HASH PASSWORD
    public static String hash(String password) {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        int iterations = 210000;

        char[] passwordChars = password.toCharArray();

        PBEKeySpec spec = new PBEKeySpec(
                passwordChars,
                salt,
                iterations,
                256
        );

        try {

            byte[] result = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            return "pbkdf2$" + iterations + "$"
                    + Base64.getEncoder().encodeToString(salt)
                    + "$"
                    + Base64.getEncoder().encodeToString(result);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Password hashing failed", e
            );

        } finally {

            spec.clearPassword();

            java.util.Arrays.fill(passwordChars, '\0');
        }
    }


    // VERIFY PASSWORD
    public static boolean verify(
            String password, String stored) {

        if (password == null || stored == null) {
            return false;
        }

        stored = stored.trim();

        try {

            String[] parts = stored.split("\\$", -1);

            /*System.out.println("Parts count: " + parts.length);
            System.out.println("Algorithm: " + parts[0]);
            System.out.println("Iterations: " + parts[1]);
            System.out.println("Salt length: " + parts[2].length());
            System.out.println("Hash length: " + parts[3].length());*/
            
            if (parts.length != 4
                    || !parts[0].equals("pbkdf2")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100000 || iterations > 1000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder()
                    .decode(parts[2]);

            byte[] expected = Base64.getDecoder()
                    .decode(parts[3]);

            if (salt.length != 16 || expected.length != 32) {
                return false;
            }

            char[] passwordChars = password.toCharArray();

            PBEKeySpec spec = new PBEKeySpec(
                    passwordChars,
                    salt,
                    iterations,
                    256
            );

            byte[] actual;

            try {

                actual = SecretKeyFactory
                        .getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec)
                        .getEncoded();

            } finally {

                spec.clearPassword();

                java.util.Arrays.fill(passwordChars, '\0');
            }

            return MessageDigest.isEqual(actual, expected);

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }
}


