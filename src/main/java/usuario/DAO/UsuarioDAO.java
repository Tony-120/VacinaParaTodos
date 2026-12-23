package usuario.DAO;

import baseProject.Usuario;
import conexao.ConexaoDB;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import security.PasswordHasher;
import security.SessionContext;
import viewProject.TelaPrincipal;

/** Autenticação com migração transparente de senhas legadas em texto puro. */
public class UsuarioDAO {
    public boolean existe(Usuario usuario) throws Exception {
        if (usuario == null || usuario.getLogin() == null || usuario.getSenha() == null) {
            return false;
        }

        String sql = "SELECT nome, perfil, senha FROM tb_usuario WHERE login = ?";
        try (Connection connection = ConexaoDB.obtemConexao();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usuario.getLogin().trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return false;
                }

                String stored = result.getString("senha");
                String supplied = usuario.getSenha();
                boolean valid;
                if (stored != null && stored.startsWith("$2")) {
                    valid = PasswordHasher.verify(supplied, stored);
                } else {
                    valid = stored != null && MessageDigest.isEqual(
                            stored.getBytes(StandardCharsets.UTF_8),
                            supplied.getBytes(StandardCharsets.UTF_8));
                    if (valid) {
                        migrateLegacyPassword(connection, usuario.getLogin().trim(), stored, supplied);
                    }
                }

                if (!valid) {
                    return false;
                }

                String profile = result.getString("perfil");
                String name = result.getString("nome");
                SessionContext.login(usuario.getLogin().trim(), name, profile);
                abrirTelaPrincipal(name, "Admin".equalsIgnoreCase(profile));
                return true;
            }
        }
    }

    private void migrateLegacyPassword(Connection connection, String login,
            String oldPassword, String suppliedPassword) throws Exception {
        String sql = "UPDATE tb_usuario SET senha = ? WHERE login = ? AND senha = ?";
        try (PreparedStatement update = connection.prepareStatement(sql)) {
            update.setString(1, PasswordHasher.hash(suppliedPassword));
            update.setString(2, login);
            update.setString(3, oldPassword);
            update.executeUpdate();
        }
    }

    private void abrirTelaPrincipal(String nomeUsuario, boolean administrador) {
        TelaPrincipal principal = new TelaPrincipal();
        TelaPrincipal.UsuarioLabel.setText(nomeUsuario);
        if (administrador) {
            TelaPrincipal.MenuCadastro.setEnabled(true);
            TelaPrincipal.MenuCadUsu.setEnabled(true);
            TelaPrincipal.MenuCadPac.setEnabled(true);
            TelaPrincipal.MenuRelVac.setEnabled(true);
        }
        principal.setVisible(true);
    }
}