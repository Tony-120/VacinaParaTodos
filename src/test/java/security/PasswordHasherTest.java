package security;

import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordHasherTest {
    @Test
    public void hashesAndVerifiesPassword() {
        String password = "Correct-Horse-Battery-42";
        String hash = PasswordHasher.hash(password);
        assertNotEquals(password, hash);
        assertTrue(PasswordHasher.verify(password, hash));
        assertFalse(PasswordHasher.verify("wrong-password", hash));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsShortPasswords() {
        PasswordHasher.hash("short");
    }
}