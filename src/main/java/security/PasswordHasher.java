package security;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {
    private static final int ITERATIONS = 600_000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PREFIX = "pbkdf2-sha256";

    private PasswordHasher() {}

    public static String hash(String password) {
        if (password == null || password.isEmpty() || password.length() > 1024) {
            throw new IllegalArgumentException("Informe uma senha válida (1 a 1024 caracteres).");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return PREFIX + "$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(derive(password, salt));
    }

    public static boolean verify(String password, String encoded) {
        if (password == null || password.isEmpty() || password.length() > 1024
                || encoded == null || encoded.length() > 255) return false;
        String[] fields = encoded.split("\\$", -1);
        if (fields.length != 4 || !PREFIX.equals(fields[0])
                || !Integer.toString(ITERATIONS).equals(fields[1])) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(fields[2]);
            byte[] expected = Base64.getDecoder().decode(fields[3]);
            if (salt.length != 16 || expected.length != 32) return false;
            return MessageDigest.isEqual(expected, derive(password, salt));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("PBKDF2 unavailable", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
