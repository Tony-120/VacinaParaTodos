package pacienteDAO;

import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import security.SessionContext;

/** Consultas de pacientes disponíveis somente em sessão autenticada. */
public final class ColsultaPacDAO {
    private static final String SELECT_BASE =
            "SELECT pac_id, pac_nome, pac_tel, pac_idade, pac_ende, pac_rg, pac_area_saude FROM tb_pacientes";
    private static final Set<String> CAMPOS_PESQUISAVEIS = new HashSet<String>(
            Arrays.asList("pac_id", "pac_nome", "pac_tel", "pac_idade", "pac_ende", "pac_rg", "pac_area_saude"));

    private ColsultaPacDAO() { }

    public static ResultSet carregaTabela() throws Exception {
        SessionContext.requireAuthenticated();
        Connection connection = ConexaoDB.obtemConexao();
        PreparedStatement statement = connection.prepareStatement(SELECT_BASE);
        return statement.executeQuery();
    }

    public static ResultSet getResultSet(String tipo, String argumento) throws Exception {
        SessionContext.requireAuthenticated();
        String campo = tipo != null && tipo.startsWith("pac_") ? tipo : "pac_" + tipo;
        if (!CAMPOS_PESQUISAVEIS.contains(campo)) {
            throw new IllegalArgumentException("Campo de pesquisa não permitido.");
        }
        Connection connection = ConexaoDB.obtemConexao();
        PreparedStatement statement = connection.prepareStatement(SELECT_BASE + " WHERE " + campo + " LIKE ?");
        statement.setString(1, "%" + (argumento == null ? "" : argumento.trim()) + "%");
        return statement.executeQuery();
    }
}