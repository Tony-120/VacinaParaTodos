package conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDB {
    public static Connection obtemConexao() throws SQLException {
        String url = System.getenv("VACINA_DB_URL");
        String user = System.getenv("VACINA_DB_USER");
        String password = System.getenv("VACINA_DB_PASSWORD");
        if (url == null || !url.startsWith("jdbc:mysql://")
                || user == null || user.isBlank() || password == null || password.isEmpty()) {
            throw new SQLException("Configure VACINA_DB_URL, VACINA_DB_USER e VACINA_DB_PASSWORD.");
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            // Do not disclose the JDBC URL, credentials or driver message to the UI.
            throw new SQLException("Não foi possível conectar ao banco de dados.", ex.getSQLState());
        }
    }
}
