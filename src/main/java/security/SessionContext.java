package security;

/**
 * Contexto da sessão local da aplicação desktop.
 * Não substitui autorização no servidor: o banco deve aceitar conexões
 * somente de hosts confiáveis e com uma conta de privilégio mínimo.
 */
public final class SessionContext {
    private static volatile String username;
    private static volatile String displayName;
    private static volatile String role;

    private SessionContext() { }

    public static void login(String user, String name, String userRole) {
        username = user;
        displayName = name;
        role = userRole;
    }

    public static void logout() {
        username = null;
        displayName = null;
        role = null;
    }

    public static boolean isAuthenticated() {
        return username != null && !username.trim().isEmpty();
    }

    public static String getUsername() { return username; }
    public static String getDisplayName() { return displayName; }
    public static String getRole() { return role; }

    public static void requireAuthenticated() {
        if (!isAuthenticated()) {
            throw new SecurityException("Autenticação obrigatória.");
        }
    }

    public static void requireAdmin() {
        requireAuthenticated();
        if (!"Admin".equalsIgnoreCase(role)) {
            throw new SecurityException("Operação restrita a administradores.");
        }
    }
}