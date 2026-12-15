package usuario.DAO;

import baseProject.Usuario;
import conexao.ConexaoDB;
import security.PasswordHasher;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;
import javax.swing.JOptionPane;
import viewProject.TelaPrincipal;

public class UsuarioDAO {
    public record AuthenticatedUser(String nome, String perfil) {}

    // Separates database authentication from the Swing UI for headless tests.
    public Optional<AuthenticatedUser> autenticar(Usuario usuario) throws Exception {
        String sql = "SELECT nome, senha, perfil FROM tb_usuario WHERE login = ?";
        String nome;
        String perfil;
        try (Connection conn = ConexaoDB.obtemConexao();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, usuario.getUsuario());
            try (ResultSet resultado = pst.executeQuery()) {
                if (!resultado.next() || !PasswordHasher.verify(usuario.getSenha(), resultado.getString("senha"))) {
                    return Optional.empty();
                }
                nome = resultado.getString("nome");
                perfil = resultado.getString("perfil");
                if (resultado.next() || (!"Admin".equals(perfil) && !"Atendente".equals(perfil))) {
                    return Optional.empty();
                }
            }
        }
        return Optional.of(new AuthenticatedUser(nome, perfil));
    }

    public boolean existe(Usuario usuario) throws Exception {
        Optional<AuthenticatedUser> result = autenticar(usuario);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Usuário e/ou senha inválida!");
            return false;
        }
        AuthenticatedUser authenticated = result.get();
        TelaPrincipal principal = new TelaPrincipal();
        boolean admin = "Admin".equals(authenticated.perfil());
        TelaPrincipal.MenuCadastro.setEnabled(admin);
        TelaPrincipal.MenuCadUsu.setEnabled(admin);
        TelaPrincipal.MenuCadPac.setEnabled(admin);
        TelaPrincipal.MenuRelVac.setEnabled(admin);
        TelaPrincipal.UsuarioLabel.setText(authenticated.nome());
        principal.setVisible(true);
        return true;
    }
}
