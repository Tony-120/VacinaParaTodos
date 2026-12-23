package security;

import org.mindrot.jbcrypt.BCrypt;

/** Armazenamento adaptativo de senhas com BCrypt. */
public final class PasswordHasher {
    private static final int WORK_FACTOR = 12;

    private PasswordHasher() { }

    /**
     * Hash usado também na migração de credenciais legadas.
     * A política de senha nova (12 a 72 caracteres) é aplicada na camada de cadastro.
     */
    public static String hash(String password) {
        if (password == null || password.isEmpty() || password.length() > 72) {
            throw new IllegalArgumentException("A senha precisa ter entre 1 e 72 caracteres para hashing BCrypt.");
        }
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
}