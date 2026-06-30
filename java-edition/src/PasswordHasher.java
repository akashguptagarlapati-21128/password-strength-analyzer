import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for hashing passwords using standard cryptographic algorithms.
 * Provides SHA-256 and MD5 hashing for educational demonstration.
 *
 * Note: In production systems, use bcrypt, scrypt, or Argon2 for password hashing.
 */
public class PasswordHasher {

    /**
     * Computes the SHA-256 hash of the given password.
     *
     * @param password the plain-text password
     * @return the hexadecimal SHA-256 hash string
     */
    public static String hashSHA256(String password) {
        return hash(password, "SHA-256");
    }

    /**
     * Computes the MD5 hash of the given password.
     *
     * @param password the plain-text password
     * @return the hexadecimal MD5 hash string
     */
    public static String hashMD5(String password) {
        return hash(password, "MD5");
    }

    /**
     * Generic hash method using Java's MessageDigest.
     *
     * @param input     the string to hash
     * @param algorithm the hashing algorithm (e.g., "SHA-256", "MD5")
     * @return the hexadecimal hash string, or an error message if the algorithm is unavailable
     */
    private static String hash(String input, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] hashBytes = digest.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return "Error: " + algorithm + " not available";
        }
    }
}
