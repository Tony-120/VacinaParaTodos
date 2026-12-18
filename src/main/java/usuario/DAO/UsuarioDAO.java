package usuario.DAO;

import baseProject.Usuario;
import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import viewProject.TelaPrincipal;

/**
 * Responsável pela autenticação de usuários.
 */
public class UsuarioDAO {

    public boolean existe(Usuario usuario) throws Exception {
        String sql = "SELECT nome, perfil FROM tb_usuario WHERE login = ? AND senha = ?";

        try (Connection connection = ConexaoDB.obtemConexao();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, usuario.getLogin());
            statement.setString(2, usuario.getSenha());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return false;
                }

                String perfil = result.getString("perfil");
                String nome = result.getString("nome");
                abrirTelaPrincipal(nome, "Admin".equalsIgnoreCase(perfil));
                return true;
            }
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
