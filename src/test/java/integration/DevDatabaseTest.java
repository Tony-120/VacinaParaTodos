package integration;

import baseProject.Cadastro;
import baseProject.Paciente;
import baseProject.Usuario;
import conexao.ConexaoDB;
import java.sql.*;
import java.util.Date;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import pacienteDAO.ColsultaPacDAO;
import pacienteDAO.PacienteDAO;
import usuario.DAO.CadastroDAO;
import usuario.DAO.ConsultaUsuDAO;
import usuario.DAO.UsuarioDAO;
import security.PasswordHasher;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "vacina.integration", matches = "true")
class DevDatabaseTest {
    @BeforeAll
    static void verifyDisposableDatabase() throws Exception {
        String url = System.getenv("VACINA_DB_URL");
        assertNotNull(url, "Integration tests require the provisioned development database");
        assertTrue(url.matches("jdbc:mysql://127\\.0\\.0\\.1:[0-9]+/vacina_dev\\?.*"), "Refusing any non-local test database");
        assertEquals("vacina_app", System.getenv("VACINA_DB_USER"));
        try (Connection c = ConexaoDB.obtemConexao();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT DATABASE(), CURRENT_USER(), VERSION()")) {
            assertTrue(rs.next());
            assertEquals("vacina_dev", rs.getString(1));
            assertTrue(rs.getString(2).startsWith("vacina_app@"));
            assertTrue(rs.getString(3).startsWith("8.4."));
        }
    }

    private static String unique() { return UUID.randomUUID().toString(); }

    private static Usuario credential(String login, String password) {
        Usuario u = new Usuario();
        u.setUsuario(login);
        u.setSenha(password);
        return u;
    }

    @Test void userPasswordLifecycle() throws Exception {
        CadastroDAO dao = new CadastroDAO();
        UsuarioDAO auth = new UsuarioDAO();
        String login = "test-" + unique();
        String password = "test-" + unique();
        String newPassword = "test-" + unique();
        Cadastro c = new Cadastro("FICTÍCIO", "SEM TELEFONE", login, password, "Admin");
        int id = dao.incluirCadastro(c);
        try {
            assertTrue(id > 0);
            assertEquals("Admin", auth.autenticar(credential(login, password)).orElseThrow().perfil());
            assertTrue(auth.autenticar(credential(login, "invalid")).isEmpty());
            try (Connection db = ConexaoDB.obtemConexao();
                 PreparedStatement ps = db.prepareStatement("SELECT senha FROM tb_usuario WHERE iduser = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    String stored = rs.getString(1);
                    assertNotEquals(password, stored);
                    assertTrue(PasswordHasher.verify(password, stored));
                }
            }
            Cadastro read = new Cadastro(id);
            assertTrue(dao.buscarCadastro(read));
            assertEquals("", read.getSenha());
            read.setNome("FICTÍCIO EDITADO");
            assertTrue(dao.alterarCadastro(read));
            assertTrue(auth.autenticar(credential(login, password)).isPresent());
            read.setSenha(newPassword);
            read.setPerfil("Atendente");
            assertTrue(dao.alterarCadastro(read));
            assertTrue(auth.autenticar(credential(login, password)).isEmpty());
            assertEquals("Atendente", auth.autenticar(credential(login, newPassword)).orElseThrow().perfil());
            assertTrue(dao.removerCadastro(id));
            assertTrue(auth.autenticar(credential(login, newPassword)).isEmpty());
            assertFalse(dao.buscarCadastro(new Cadastro(id)));
        } finally {
            dao.removerCadastro(id);
        }
    }

    @Test void legacyPlaintextIsRejected() throws Exception {
        String login = "legacy-" + unique();
        String legacy = "synthetic-" + unique();
        try (Connection db = ConexaoDB.obtemConexao();
             PreparedStatement ps = db.prepareStatement("INSERT INTO tb_usuario(nome,fone,login,senha,perfil) VALUES (?,?,?,?,?)")) {
            ps.setString(1, "FICTÍCIO");
            ps.setString(2, "SEM TELEFONE");
            ps.setString(3, login);
            ps.setString(4, legacy);
            ps.setString(5, "Admin");
            ps.executeUpdate();
        }
        try {
            assertTrue(new UsuarioDAO().autenticar(credential(login, legacy)).isEmpty());
        } finally {
            try (Connection db = ConexaoDB.obtemConexao();
                 PreparedStatement ps = db.prepareStatement("DELETE FROM tb_usuario WHERE login=?")) {
                ps.setString(1, login);
                ps.executeUpdate();
            }
        }
    }

    @Test void patientLifecycleAndVaccination() throws Exception {
        PacienteDAO dao = new PacienteDAO();
        String name = "FICTICIO-" + unique();
        Paciente patient = new Paciente(0, name, 75, "ENDERECO FICTICIO", "SEM TELEFONE", "TESTE-" + unique().substring(0, 8), new Date(), null, 0);
        int id = dao.incluirPaciente(patient);
        try {
            assertTrue(id > 0);
            patient.setPac_id(id);
            Paciente read = new Paciente();
            read.setPac_id(id);
            assertTrue(dao.pesquisarPaciente(read));
            assertEquals(name, read.getPac_nome());
            assertNull(read.getPac_dtvacinacao());
            read.setPac_nome(name.toUpperCase());
            read.setPac_idade(76);
            assertTrue(dao.alterarPaciente(read)); // null vaccination date must work
            assertTrue(dao.alterarData(id));
            assertTrue(dao.buscarPaciente(read));
            assertEquals(76, read.getPac_idade());
            assertNotNull(read.getPac_dtvacinacao());
            assertTrue(PacienteDAO.carregarLista().stream().anyMatch(p -> p.getPac_id() == id && p.getPac_dtvacinacao() != null));
            try (ResultSet rows = ColsultaPacDAO.getResultSet("rg", patient.getPac_rg())) {
                assertTrue(rows.next());
                assertEquals(id, rows.getInt("pac_id"));
                assertFalse(rows.next());
            }
            assertTrue(dao.removerPaciente(id));
            assertFalse(dao.buscarPaciente(read));
        } finally {
            dao.removerPaciente(id);
        }
    }

    @Test void invalidInputRemainsDataNotSql() throws Exception {
        String input = "' OR 1=1 --";
        try (ResultSet users = ConsultaUsuDAO.getResultSet("login", input);
             ResultSet patients = ColsultaPacDAO.getResultSet("nome", input)) {
            assertFalse(users.next());
            assertFalse(patients.next());
        }
    }

    @Test void applicationCannotCreateTables() throws Exception {
        try (Connection db = ConexaoDB.obtemConexao(); Statement s = db.createStatement()) {
            SQLException ex = assertThrows(SQLException.class, () -> s.executeUpdate("CREATE TABLE should_be_denied (id INT)"));
            assertTrue(ex.getErrorCode() == 1142 || ex.getErrorCode() == 1044); // access denied
        }
    }
}
