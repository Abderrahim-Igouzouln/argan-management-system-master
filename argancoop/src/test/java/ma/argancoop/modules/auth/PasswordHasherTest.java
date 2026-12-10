package ma.argancoop.modules.auth;

import ma.argancoop.core.security.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordHasherTest {

    private final PasswordHasher passwordHasher = new PasswordHasher();

    @Test
    void hashAndVerify_shouldSucceed() {
        String hash = passwordHasher.hash("myPassword".toCharArray());

        boolean result = passwordHasher.verify("myPassword".toCharArray(), hash);

        assertThat(result).isTrue();
    }

    @Test
    void verify_shouldFailForWrongPassword() {
        String hash = passwordHasher.hash("correctPass".toCharArray());

        boolean result = passwordHasher.verify("wrongPass".toCharArray(), hash);

        assertThat(result).isFalse();
    }

    @Test
    void verify_withDifferentHash_shouldFail() {
        boolean result = passwordHasher.verify("password".toCharArray(), "someOtherHash:someOtherValue");

        assertThat(result).isFalse();
    }
}
