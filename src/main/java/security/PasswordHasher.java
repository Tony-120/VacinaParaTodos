package security;

import org.mindrot.jbcrypt.BCrypt;

/** Armazenamento adaptativo de senhas com BCrypt. */
public final class PasswordHasher {
    private static final int WORK_FACTOR = 12;

    private PasswordHasher() { }

    public static String hash(String password) {
        validate(password);
        return BCrypt.hashpw(password, BCrypt.gensalt(WORK_FACTOR));
    }

    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null || !storedHash.startsWith("$2")) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, storedHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static void validate(String password) {
        if (password == null || password.length() < 12 || password.length() > 72) {
            throw new IllegalArgumentException("A senha deve conter entre 12 e 72 caracteres.");
        }
    }
}