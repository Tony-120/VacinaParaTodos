package security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import usuario.DAO.ConsultaUsuDAO;
import pacienteDAO.ColsultaPacDAO;

class QueryValidationTest {
    @Test void rejectsInvalidUserColumnBeforeConnecting() {
        assertThrows(IllegalArgumentException.class, () -> ConsultaUsuDAO.getResultSet("invalid", "test"));
    }
    @Test void rejectsInvalidPatientColumnBeforeConnecting() {
        assertThrows(IllegalArgumentException.class, () -> ColsultaPacDAO.getResultSet("invalid", "test"));
    }
}
