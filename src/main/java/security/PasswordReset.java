package security;

import conexao.ConexaoDB;
import java.io.Console;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Arrays;

/** Operator-only migration utility; requires direct access to the database. */
public final class PasswordReset {
    public static void main(String[] args) throws Exception {
        Console console = System.console();
        if (console == null || args.length != 1) {
            throw new IllegalArgumentException("Execute em terminal: java -cp JAR security.PasswordReset LOGIN");
        }
        char[] password = console.readPassword("Nova senha: ");
        char[] confirmation = console.readPassword("Confirme: ");
        if (password == null || confirmation == null) throw new IllegalArgumentException("Entrada cancelada.");
        try {
            if (!Arrays.equals(password, confirmation) || password.length < 12) {
                throw new IllegalArgumentException("As senhas devem coincidir e conter pelo menos 12 caracteres.");
            }
            String hash = PasswordHasher.hash(new String(password));
            try (Connection conn = ConexaoDB.obtemConexao();
                 PreparedStatement pst = conn.prepareStatement("UPDATE tb_usuario SET senha = ? WHERE login = ?")) {
                conn.setAutoCommit(false);
                pst.setString(1, hash);
                pst.setString(2, args[0]);
                if (pst.executeUpdate() != 1) {
                    conn.rollback();
                    throw new IllegalStateException("Login inexistente ou duplicado; nenhuma senha alterada.");
                }
                conn.commit();
                System.out.println("Senha redefinida com sucesso.");
            }
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }
}
