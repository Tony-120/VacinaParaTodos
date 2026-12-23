package conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza conexões JDBC sem armazenar credenciais no código. */
public final class ConexaoDB {
    private ConexaoDB() { }

    public static Connection obtemConexao() throws SQLException {
        String host = requiredEnv("DB_HOST");
        String port = envOrDefault("DB_PORT", "3306");
        String database = requiredEnv("DB_NAME");
        String username = requiredEnv("DB_USER");
        String password = requiredEnv("DB_PASSWORD");
        String sslMode = envOrDefault("DB_SSL_MODE", "VERIFY_IDENTITY");

        if (!"VERIFY_IDENTITY".equals(sslMode) && !"REQUIRED".equals(sslMode)
                && !"DISABLED".equals(sslMode)) {
            throw new IllegalStateException("DB_SSL_MODE inválido.");
        }

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?sslMode=" + sslMode
                + "&serverTimezone=UTC&characterEncoding=UTF-8"
                + "&connectTimeout=10000&socketTimeout=30000";
        return DriverManager.getConnection(url, username, password);
    }

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Variável de ambiente obrigatória não configurada: " + name);
        }
        return value.trim();
    }
}