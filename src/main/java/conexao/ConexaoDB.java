package conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza a criação de conexões JDBC.
 *
 * Configure as variáveis de ambiente DB_HOST, DB_PORT, DB_NAME,
 * DB_USER e DB_PASSWORD antes de iniciar a aplicação.
 */
public final class ConexaoDB {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DATABASE = "dbprojectcovid";

    private ConexaoDB() {
        // Classe utilitária: não deve ser instanciada.
    }

    public static Connection obtemConexao() throws SQLException {
        String host = envOrDefault("DB_HOST", DEFAULT_HOST);
        String port = envOrDefault("DB_PORT", DEFAULT_PORT);
        String database = envOrDefault("DB_NAME", DEFAULT_DATABASE);
        String username = requiredEnv("DB_USER");
        String password = requiredEnv("DB_PASSWORD");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";

        return DriverManager.getConnection(url, username, password);
    }

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                    "A variável de ambiente " + name + " não foi configurada.");
        }
        return value;
    }
}
