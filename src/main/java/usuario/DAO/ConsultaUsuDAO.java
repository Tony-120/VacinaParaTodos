package usuario.DAO;

import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class ConsultaUsuDAO {
    private static final String SELECT = "SELECT iduser,nome,fone,login,perfil FROM tb_usuario";

    public static ResultSet carregaTabela() throws Exception {
        return query(SELECT, null);
    }

    public static ResultSet getResultSet(String tipo, String arg) throws Exception {
        String column = switch (tipo) {
            case "nome" -> "nome";
            case "login" -> "login";
            default -> throw new IllegalArgumentException("Campo de pesquisa inválido.");
        };
        return query(SELECT + " WHERE " + column + " LIKE ?", "%" + arg + "%");
    }

    private static ResultSet query(String sql, String arg) throws Exception {
        try (Connection conn = ConexaoDB.obtemConexao();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            if (arg != null) pst.setString(1, arg);
            try (ResultSet rs = pst.executeQuery()) {
                CachedRowSet rows = RowSetProvider.newFactory().createCachedRowSet();
                rows.populate(rs);
                return rows;
            }
        }
    }
}
