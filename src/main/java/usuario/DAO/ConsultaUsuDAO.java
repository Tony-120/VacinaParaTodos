package usuario.DAO;

import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import security.SessionContext;

/** Consultas administrativas sem retornar hashes de senha. */
public final class ConsultaUsuDAO {
    private static final Set<String> CAMPOS_PESQUISAVEIS = new HashSet<String>(
            Arrays.asList("iduser", "nome", "fone", "login", "perfil"));

    private ConsultaUsuDAO() { }

    public static ResultSet carregaTabela() throws Exception {
        SessionContext.requireAdmin();
        String sql = "SELECT iduser, nome, fone, login, perfil FROM tb_usuario";
        Connection connection = ConexaoDB.obtemConexao();
        PreparedStatement statement = connection.prepareStatement(sql);
        return statement.executeQuery();
    }

    public static ResultSet getResultSet(String tipo, String argumento) throws Exception {
        SessionContext.requireAdmin();
        if (!CAMPOS_PESQUISAVEIS.contains(tipo)) {
            throw new IllegalArgumentException("Campo de pesquisa não permitido.");
        }
        String sql = "SELECT iduser, nome, fone, login, perfil FROM tb_usuario WHERE " + tipo + " LIKE ?";
        Connection connection = ConexaoDB.obtemConexao();
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, "%" + (argumento == null ? "" : argumento.trim()) + "%");
        return statement.executeQuery();
    }
}