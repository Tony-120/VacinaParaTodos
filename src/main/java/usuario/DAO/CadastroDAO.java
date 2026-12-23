package usuario.DAO;

import baseProject.Cadastro;
import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import security.PasswordHasher;
import security.SessionContext;

/** Persistência de usuários. Senhas nunca são retornadas em consultas. */
public class CadastroDAO {
    public boolean buscarCadastro(Cadastro cadastro) throws SQLException {
        SessionContext.requireAdmin();
        String sql = "SELECT iduser, nome, fone, login, perfil FROM tb_usuario WHERE iduser = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, cadastro.getIduser());
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) return false;
                cadastro.setNome(rs.getString("nome"));
                cadastro.setFone(rs.getString("fone"));
                cadastro.setLogin(rs.getString("login"));
                cadastro.setPerfil(rs.getString("perfil"));
                cadastro.setSenha("");
                return true;
            }
        }
    }

    public int incluirCadastro(Cadastro cadastro) throws SQLException {
        SessionContext.requireAdmin();
        if (cadastro == null || cadastro.getSenha() == null
                || cadastro.getSenha().length() < 12 || cadastro.getSenha().length() > 72) {
            throw new IllegalArgumentException("A senha deve conter entre 12 e 72 caracteres.");
        }
        validarPerfil(cadastro.getPerfil());
        String sql = "INSERT INTO tb_usuario(nome, fone, login, senha, perfil) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, cadastro.getNome().trim());
            pst.setString(2, cadastro.getFone() == null ? "" : cadastro.getFone().trim());
            pst.setString(3, cadastro.getLogin().trim());
            pst.setString(4, PasswordHasher.hash(cadastro.getSenha()));
            pst.setString(5, cadastro.getPerfil().trim());
            if (pst.executeUpdate() != 1) return 0;
            try (ResultSet keys = pst.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public boolean alterarCadastro(Cadastro cadastro) throws SQLException {
        SessionContext.requireAdmin();
        validarPerfil(cadastro.getPerfil());
        boolean changePassword = cadastro.getSenha() != null && !cadastro.getSenha().trim().isEmpty();
        if (changePassword && (cadastro.getSenha().length() < 12 || cadastro.getSenha().length() > 72)) {
            throw new IllegalArgumentException("A senha deve conter entre 12 e 72 caracteres.");
        }

        String sql = changePassword
                ? "UPDATE tb_usuario SET nome=?, fone=?, login=?, senha=?, perfil=? WHERE iduser=?"
                : "UPDATE tb_usuario SET nome=?, fone=?, login=?, perfil=? WHERE iduser=?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, cadastro.getNome().trim());
            pst.setString(2, cadastro.getFone() == null ? "" : cadastro.getFone().trim());
            pst.setString(3, cadastro.getLogin().trim());
            if (changePassword) {
                pst.setString(4, PasswordHasher.hash(cadastro.getSenha()));
                pst.setString(5, cadastro.getPerfil().trim());
                pst.setInt(6, cadastro.getIduser());
            } else {
                pst.setString(4, cadastro.getPerfil().trim());
                pst.setInt(5, cadastro.getIduser());
            }
            return pst.executeUpdate() == 1;
        }
    }

    public boolean removerCadastro(int id) throws SQLException {
        SessionContext.requireAdmin();
        String sql = "DELETE FROM tb_usuario WHERE iduser = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() == 1;
        }
    }

    public boolean pesquisarCadastro(Cadastro cadastro) throws SQLException {
        return buscarCadastro(cadastro);
    }

    private void validarPerfil(String perfil) {
        if (!"Admin".equalsIgnoreCase(perfil) && !"Atendente".equalsIgnoreCase(perfil)) {
            throw new IllegalArgumentException("Perfil de usuário inválido.");
        }
    }
}