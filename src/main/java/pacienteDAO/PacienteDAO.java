package pacienteDAO;

import baseProject.Paciente;
import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import security.SessionContext;

/** Operações de persistência de pacientes; exigem sessão autenticada. */
public class PacienteDAO {
    private static final String DATE_PATTERN = "dd/MM/yyyy HH:mm:ss";

    public boolean buscarPaciente(Paciente paciente) throws Exception {
        SessionContext.requireAuthenticated();
        String sql = "SELECT * FROM tb_pacientes WHERE pac_id = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, paciente.getPac_id());
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() && preencherPaciente(paciente, rs);
            }
        }
    }

    public int incluirPaciente(Paciente paciente) throws SQLException {
        SessionContext.requireAuthenticated();
        validarPaciente(paciente);
        String sql = "INSERT INTO tb_pacientes(pac_nome, pac_idade, pac_ende, pac_tel, pac_rg, pac_dtcadastro, pac_area_saude) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, paciente.getPac_nome().trim());
            pst.setInt(2, paciente.getPac_idade());
            pst.setString(3, paciente.getPac_ende().trim());
            pst.setString(4, paciente.getPac_tel().trim());
            pst.setString(5, paciente.getPac_rg().trim());
            pst.setString(6, formatarData(paciente.getPac_dtcadastro()));
            pst.setInt(7, paciente.getPac_area_saude());
            if (pst.executeUpdate() != 1) return 0;
            try (ResultSet keys = pst.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public boolean alterarPaciente(Paciente paciente) throws Exception {
        SessionContext.requireAuthenticated();
        validarPaciente(paciente);
        String sql = "UPDATE tb_pacientes SET pac_nome=?, pac_idade=?, pac_ende=?, pac_tel=?, pac_rg=?, pac_area_saude=?, pac_dtvacinacao=? WHERE pac_id=?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, paciente.getPac_nome().trim());
            pst.setInt(2, paciente.getPac_idade());
            pst.setString(3, paciente.getPac_ende().trim());
            pst.setString(4, paciente.getPac_tel().trim());
            pst.setString(5, paciente.getPac_rg().trim());
            pst.setInt(6, paciente.getPac_area_saude());
            pst.setString(7, formatarData(paciente.getPac_dtvacinacao()));
            pst.setInt(8, paciente.getPac_id());
            return pst.executeUpdate() == 1;
        }
    }

    public boolean alterarData(int id) throws SQLException {
        SessionContext.requireAuthenticated();
        String sql = "UPDATE tb_pacientes SET pac_dtvacinacao = ? WHERE pac_id = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, formatarData(new Date()));
            pst.setInt(2, id);
            return pst.executeUpdate() == 1;
        }
    }

    public boolean removerPaciente(int id) throws SQLException {
        SessionContext.requireAuthenticated();
        String sql = "DELETE FROM tb_pacientes WHERE pac_id = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() == 1;
        }
    }

    public boolean pesquisarPaciente(Paciente paciente) throws Exception {
        SessionContext.requireAuthenticated();
        return buscarPaciente(paciente);
    }

    public static List<Paciente> carregarLista() {
        SessionContext.requireAuthenticated();
        List<Paciente> pacientes = new ArrayList<Paciente>();
        String sql = "SELECT pac_id, pac_nome, pac_tel, pac_idade, pac_ende, pac_rg, pac_dtcadastro, pac_area_saude, pac_dtvacinacao FROM tb_pacientes";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Paciente paciente = new Paciente();
                paciente.setPac_id(rs.getInt("pac_id"));
                paciente.setPac_nome(rs.getString("pac_nome"));
                paciente.setPac_tel(rs.getString("pac_tel"));
                paciente.setPac_idade(rs.getInt("pac_idade"));
                paciente.setPac_ende(rs.getString("pac_ende"));
                paciente.setPac_rg(rs.getString("pac_rg"));
                paciente.setPac_area_saude(rs.getInt("pac_area_saude"));
                paciente.setPac_dtcadastro(parseData(rs.getString("pac_dtcadastro")));
                paciente.setPac_dtvacinacao(parseData(rs.getString("pac_dtvacinacao")));
                pacientes.add(paciente);
            }
        } catch (SQLException | ParseException e) {
            throw new IllegalStateException("Não foi possível carregar os pacientes.", e);
        }
        return pacientes;
    }

    private boolean preencherPaciente(Paciente paciente, ResultSet rs) throws SQLException, ParseException {
        paciente.setPac_nome(rs.getString("pac_nome"));
        paciente.setPac_idade(rs.getInt("pac_idade"));
        paciente.setPac_ende(rs.getString("pac_ende"));
        paciente.setPac_tel(rs.getString("pac_tel"));
        paciente.setPac_rg(rs.getString("pac_rg"));
        paciente.setPac_dtcadastro(parseData(rs.getString("pac_dtcadastro")));
        paciente.setPac_area_saude(rs.getInt("pac_area_saude"));
        paciente.setPac_dtvacinacao(parseData(rs.getString("pac_dtvacinacao")));
        return true;
    }

    private static void validarPaciente(Paciente paciente) {
        if (paciente == null || paciente.getPac_nome() == null || paciente.getPac_nome().trim().isEmpty()
                || paciente.getPac_ende() == null || paciente.getPac_tel() == null
                || paciente.getPac_rg() == null || paciente.getPac_idade() < 0
                || paciente.getPac_idade() > 125) {
            throw new IllegalArgumentException("Dados do paciente inválidos.");
        }
    }

    private static String formatarData(Date data) {
        if (data == null) return null;
        return new SimpleDateFormat(DATE_PATTERN).format(data);
    }

    private static Date parseData(String valor) throws ParseException {
        if (valor == null || valor.trim().isEmpty()) return null;
        SimpleDateFormat formato = new SimpleDateFormat(DATE_PATTERN);
        formato.setLenient(false);
        return formato.parse(valor);
    }
}