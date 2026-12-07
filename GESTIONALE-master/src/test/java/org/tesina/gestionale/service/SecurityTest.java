package org.tesina.gestionale.service;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SecurityTest {

    // ---- Password hashing ----

    @Test
    void correctPasswordVerifies() {
        assertTrue(PasswordHasher.verify("secret123", PasswordHasher.hash("secret123")));
    }

    @Test
    void wrongPasswordFails() {
        assertFalse(PasswordHasher.verify("other", PasswordHasher.hash("secret123")));
    }

    @Test
    void hashIsSaltedAndNotPlain() {
        String a = PasswordHasher.hash("secret123");
        String b = PasswordHasher.hash("secret123");
        assertNotEquals(a, b);
        assertFalse(a.contains("secret123"));
    }

    @Test
    void hashHasExpectedFormat() {
        assertTrue(PasswordHasher.hash("secret123").startsWith("pbkdf2$"));
    }

    @Test
    void malformedHashIsRejected() {
        assertFalse(PasswordHasher.verify("x", "garbage"));
        assertFalse(PasswordHasher.verify("x", "pbkdf2$abc$def$ghi"));
        assertFalse(PasswordHasher.verify("x", null));
        assertFalse(PasswordHasher.verify(null, PasswordHasher.hash("x")));
    }

    // ---- Username generation: name + first two letters of the surname ----

    @Test
    void usernameIsNameAndFirstTwoLettersOfSurname() {
        assertEquals("aliceam", UserService.generateUsername("Alice", "Amoroso", Set.of()));
    }

    @Test
    void usernameClashGetsNumber() {
        assertEquals("aliceam2", UserService.generateUsername("Alice", "Amoroso", Set.of("aliceam")));
        assertEquals("aliceam3", UserService.generateUsername("Alice", "Amoroso", Set.of("aliceam", "aliceam2")));
    }

    @Test
    void usernameIgnoresAccentsAndSpaces() {
        assertEquals("zoemu", UserService.generateUsername("Zoë", "Müller", Set.of()));
        assertEquals("annade", UserService.generateUsername("Anna", "De Luca", Set.of()));
    }

    @Test
    void usernameWorksWithShortSurname() {
        assertEquals("marioli", UserService.generateUsername("Mario", "Li", Set.of()));
        assertEquals("marioo", UserService.generateUsername("Mario", "O", Set.of()));
    }

    @Test
    void usernameRequiresLettersInName() {
        assertThrows(IllegalArgumentException.class,
                () -> UserService.generateUsername("123", "Rossi", Set.of()));
    }

    // ---- Temporary passwords ----

    @Test
    void randomPasswordIsLongEnoughAndDifferentEachTime() {
        String a = UserService.randomPassword();
        String b = UserService.randomPassword();
        assertEquals(10, a.length());
        assertNotEquals(a, b);
    }

    @Test
    void randomPasswordHasNoLookAlikeCharacters() {
        for (int i = 0; i < 50; i++) {
            assertFalse(UserService.randomPassword().matches(".*[0O1lI].*"));
        }
    }
}
