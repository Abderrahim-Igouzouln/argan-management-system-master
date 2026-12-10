package ma.argancoop.core.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashAndVerify_shouldSucceedForCorrectPassword() {
        String hash = hasher.hash("MySecurePass123!".toCharArray());

        boolean result = hasher.verify("MySecurePass123!".toCharArray(), hash);

        assertThat(result).isTrue();
    }

    @Test
    void verify_shouldFailForWrongPassword() {
        String hash = hasher.hash("CorrectPassword".toCharArray());

        boolean result = hasher.verify("WrongPassword".toCharArray(), hash);

        assertThat(result).isFalse();
    }

    @Test
    void verify_shouldFailForEmptyPassword() {
        String hash = hasher.hash("SomePassword".toCharArray());

        boolean result = hasher.verify("".toCharArray(), hash);

        assertThat(result).isFalse();
    }

    @Test
    void verify_shouldReturnFalseForNullStoredHash() {
        boolean result = hasher.verify("password".toCharArray(), null);

        assertThat(result).isFalse();
    }

    @Test
    void verify_shouldReturnFalseForMalformedStoredHash() {
        boolean result = hasher.verify("password".toCharArray(), "not-a-valid-hash");

        assertThat(result).isFalse();
    }
}
