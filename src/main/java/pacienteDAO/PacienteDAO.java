package pacienteDAO;

import baseProject.Paciente;
import conexao.ConexaoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PacienteDAO {
    private static final String FORMAT = "dd/MM/yyyy HH:mm:ss";

    private static String format(Date date) {
        return date == null ? null : new SimpleDateFormat(FORMAT).format(date);
    }

    private static Date parse(String value) throws ParseException {
        if (value == null || value.isEmpty()) return null;
        SimpleDateFormat parser = new SimpleDateFormat(FORMAT);
        parser.setLenient(false);
        return parser.parse(value);
    }

    private static void readPatient(ResultSet rs, Paciente patient) throws Exception {
        patient.setPac_id(rs.getInt("pac_id"));
        patient.setPac_nome(rs.getString("pac_nome"));
        patient.setPac_idade(rs.getInt("pac_idade"));
        patient.setPac_ende(rs.getString("pac_ende"));
        patient.setPac_tel(rs.getString("pac_tel"));
        patient.setPac_rg(rs.getString("pac_rg"));
        patient.setPac_dtcadastro(parse(rs.getString("pac_dtcadastro")));
        patient.setPac_area_saude(rs.getInt("pac_area_saude"));
        patient.setPac_dtvacinacao(parse(rs.getString("pac_dtvacinacao")));
    }

    public boolean buscarPaciente(Paciente paciente) throws Exception {
        String sql = "SELECT * FROM tb_pacientes WHERE pac_id = ?";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, paciente.getPac_id());
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) return false;
                readPatient(rs, paciente);
                return true;
            }
        }
    }

    public int incluirPaciente(Paciente paciente) throws Exception {
        String sql = "INSERT INTO tb_pacientes(pac_nome,pac_idade,pac_ende,pac_tel,pac_rg,pac_dtcadastro,pac_area_saude) VALUES (?,?,?,?,?,?,?)";
        if (paciente.getPac_dtcadastro() == null) throw new IllegalArgumentException("Data de cadastro obrigatória.");
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, paciente.getPac_nome());
            pst.setInt(2, paciente.getPac_idade());
            pst.setString(3, paciente.getPac_ende());
            pst.setString(4, paciente.getPac_tel());
            pst.setString(5, paciente.getPac_rg());
            pst.setString(6, format(paciente.getPac_dtcadastro()));
            pst.setInt(7, paciente.getPac_area_saude());
            if (pst.executeUpdate() != 1) throw new SQLException("Cadastro não realizado.");
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("Identificador indisponível.");
        }
    }

    public boolean alterarPaciente(Paciente paciente) throws Exception {
        String sql = "UPDATE tb_pacientes SET pac_nome=?, pac_idade=?, pac_ende=?, pac_tel=?, pac_rg=?, pac_area_saude=?, pac_dtvacinacao=? WHERE pac_id=?";
        try (Connection conexao = ConexaoDB.obtemConexao(); PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, paciente.getPac_nome().toUpperCase().trim());
            pst.setInt(2, paciente.getPac_idade());
            pst.setString(3, paciente.getPac_ende().trim());
            pst.setString(4, paciente.getPac_tel().trim());
            pst.setString(5, paciente.getPac_rg().trim());
            pst.setInt(6, paciente.getPac_area_saude());
            if (paciente.getPac_dtvacinacao() == null) pst.setNull(7, Types.VARCHAR);
            else pst.setString(7, format(paciente.getPac_dtvacinacao()));
            pst.setInt(8, paciente.getPac_id());
            return pst.executeUpdate() == 1;
        }
    }

    public boolean alterarData(int id) throws Exception {
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement("UPDATE tb_pacientes SET pac_dtvacinacao = ? WHERE pac_id=?")) {
            pst.setString(1, format(new Date()));
            pst.setInt(2, id);
            return pst.executeUpdate() == 1;
        }
    }

    public boolean removerPaciente(int paciente) throws Exception {
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement("DELETE FROM tb_pacientes WHERE pac_id=?")) {
            pst.setInt(1, paciente);
            return pst.executeUpdate() == 1;
        }
    }

    public boolean pesquisarPaciente(Paciente paciente) throws Exception {
        return buscarPaciente(paciente);
    }

    public static List<Paciente> carregarLista() throws Exception {
        List<Paciente> pacientes = new ArrayList<>();
        String sql = "SELECT pac_id,pac_nome,pac_tel,pac_idade,pac_ende,pac_rg,pac_dtcadastro,pac_area_saude,pac_dtvacinacao FROM tb_pacientes";
        try (Connection conexao = ConexaoDB.obtemConexao();
             PreparedStatement pst = conexao.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Paciente paciente = new Paciente();
                readPatient(rs, paciente);
                pacientes.add(paciente);
            }
        }
        return pacientes;
    }
}
