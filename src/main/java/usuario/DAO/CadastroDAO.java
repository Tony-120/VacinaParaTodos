package usuario.DAO;

import baseProject.Cadastro;
import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Operações de persistência dos usuários.
 */
public class CadastroDAO {

    public boolean buscarCadastro(Cadastro cadastro) throws SQLException {
        String sql = "SELECT iduser, nome, fone, login, senha, perfil FROM tb_usuario WHERE iduser = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, cadastro.getIduser());
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                preencherCadastro(cadastro, rs);
                return true;
            }
        }
    }

    public int incluirCadastro(Cadastro cadastro) throws SQLException {
        String sql = "INSERT INTO tb_usuario(nome, fone, login, senha, perfil) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, cadastro.getNome());
            pst.setString(2, cadastro.getFone());
            pst.setString(3, cadastro.getLogin());
            pst.setString(4, cadastro.getSenha());
            pst.setString(5, cadastro.getPerfil());

            if (pst.executeUpdate() != 1) {
                return 0;
            }
            try (ResultSet keys = pst.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public boolean alterarCadastro(Cadastro cadastro) throws SQLException {
        String sql = "UPDATE tb_usuario SET nome=?, fone=?, login=?, senha=?, perfil=? WHERE iduser=?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, cadastro.getNome().trim());
            pst.setString(2, cadastro.getFone().trim());
            pst.setString(3, cadastro.getLogin().trim());
            pst.setString(4, cadastro.getSenha());
            pst.setString(5, cadastro.getPerfil().trim());
            pst.setInt(6, cadastro.getIduser());
            return pst.executeUpdate() == 1;
        }
    }

    public boolean removerCadastro(int id) throws SQLException {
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

    private void preencherCadastro(Cadastro cadastro, ResultSet rs) throws SQLException {
        cadastro.setNome(rs.getString("nome"));
        cadastro.setFone(rs.getString("fone"));
        cadastro.setLogin(rs.getString("login"));
        cadastro.setSenha(rs.getString("senha"));
        cadastro.setPerfil(rs.getString("perfil"));
    }
}
