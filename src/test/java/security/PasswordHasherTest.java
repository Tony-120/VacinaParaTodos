package security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    @Test void correctPassword() {
        assertTrue(PasswordHasher.verify("synthetic-test-password", PasswordHasher.hash("synthetic-test-password")));
    }
    @Test void wrongPassword() {
        assertFalse(PasswordHasher.verify("incorrect", PasswordHasher.hash("synthetic-test-password")));
    }
    @Test void distinctSalts() {
        assertNotEquals(PasswordHasher.hash("synthetic-test-password"), PasswordHasher.hash("synthetic-test-password"));
    }
    @Test void rejectsLegacyAndCorruptRecords() {
        assertFalse(PasswordHasher.verify("test", "test"));
        assertFalse(PasswordHasher.verify("test", "pbkdf2-sha256$600000$%%%$%%%"));
        assertFalse(PasswordHasher.verify("test", "pbkdf2-sha256$999999999$a$b"));
        assertFalse(PasswordHasher.verify("test", null));
    }
    @Test void rejectsEmptyOrOversizedPasswords() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("x".repeat(1025)));
    }
}
