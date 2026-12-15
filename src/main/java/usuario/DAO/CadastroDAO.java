package usuario.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import baseProject.Cadastro;
import conexao.ConexaoDB;
import security.PasswordHasher;

public class CadastroDAO {
    public boolean buscarCadastro(Cadastro cadastro) throws SQLException {
        String sql = "SELECT nome, fone, login, perfil FROM tb_usuario WHERE iduser = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, cadastro.getIduser());
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) return false;
                cadastro.setNome(rs.getString("nome"));
                cadastro.setFone(rs.getString("fone"));
                cadastro.setLogin(rs.getString("login"));
                cadastro.setSenha("");
                cadastro.setPerfil(rs.getString("perfil"));
                return true;
            }
        }
    }

    public int incluirCadastro(Cadastro cadastro) throws Exception {
        String hash = PasswordHasher.hash(cadastro.getSenha());
        String sql = "INSERT INTO tb_usuario(nome,fone,login,senha,perfil) VALUES (?,?,?,?,?)";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, cadastro.getNome());
            pst.setString(2, cadastro.getFone());
            pst.setString(3, cadastro.getLogin());
            pst.setString(4, hash);
            pst.setString(5, cadastro.getPerfil());
            if (pst.executeUpdate() != 1) throw new SQLException("Cadastro não realizado.");
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("Identificador do cadastro não disponível.");
        }
    }

    public boolean alterarCadastro(Cadastro cadastro) throws SQLException {
        boolean alterarSenha = cadastro.getSenha() != null && !cadastro.getSenha().isEmpty();
        String sql = alterarSenha
                ? "UPDATE tb_usuario SET nome=?, fone=?, login=?, perfil=?, senha=? WHERE iduser=?"
                : "UPDATE tb_usuario SET nome=?, fone=?, login=?, perfil=? WHERE iduser=?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, cadastro.getNome().toUpperCase().trim());
            pst.setString(2, cadastro.getFone().trim());
            pst.setString(3, cadastro.getLogin().trim());
            pst.setString(4, cadastro.getPerfil().trim());
            if (alterarSenha) pst.setString(5, PasswordHasher.hash(cadastro.getSenha()));
            pst.setInt(alterarSenha ? 6 : 5, cadastro.getIduser());
            return pst.executeUpdate() == 1;
        }
    }

    public boolean removerCadastro(int cadastro) throws SQLException {
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement("DELETE FROM tb_usuario WHERE iduser = ?")) {
            pst.setInt(1, cadastro);
            return pst.executeUpdate() == 1;
        }
    }

    public boolean pesquisarCadastro(Cadastro cadastro) throws Exception {
        return buscarCadastro(cadastro);
    }
}
