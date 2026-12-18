package usuario.DAO;

import conexao.ConexaoDB;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Consultas de usuários utilizadas pelas telas de gerenciamento.
 *
 * Os métodos preservam o contrato legado de retorno de ResultSet.
 * O chamador deve encerrar os recursos JDBC associados após o uso.
 */
public final class ConsultaUsuDAO {

    private static final Set<String> CAMPOS_PESQUISAVEIS = new HashSet<String>(
            Arrays.asList("iduser", "nome", "fone", "login", "perfil"));

    private ConsultaUsuDAO() {
    }

    public static ResultSet carregaTabela() throws Exception {
        String sql = "SELECT iduser, nome, fone, login, perfil FROM tb_usuario";
        PreparedStatement statement = ConexaoDB.obtemConexao().prepareStatement(sql);
        return statement.executeQuery();
    }

    public static ResultSet getResultSet(String tipo, String argumento) throws Exception {
        if (!CAMPOS_PESQUISAVEIS.contains(tipo)) {
            throw new IllegalArgumentException("Campo de pesquisa não permitido: " + tipo);
        }

        String sql = "SELECT iduser, nome, fone, login, perfil FROM tb_usuario WHERE "
                + tipo + " LIKE ?";
        PreparedStatement statement = ConexaoDB.obtemConexao().prepareStatement(sql);
        statement.setString(1, "%" + (argumento == null ? "" : argumento.trim()) + "%");
        return statement.executeQuery();
    }
}
