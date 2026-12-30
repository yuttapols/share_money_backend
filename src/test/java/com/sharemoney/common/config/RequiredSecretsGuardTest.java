package com.sharemoney.common.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequiredSecretsGuardTest {

    private final MockEnvironment environment = new MockEnvironment()
            .withProperty("JWT_SECRET", "fake-jwt")
            .withProperty("CLOUDINARY_CLOUD_NAME", "fake-cloud")
            .withProperty("CLOUDINARY_API_KEY", "fake-key")
            .withProperty("CLOUDINARY_API_SECRET", "fake-api-secret");

    @Test
    void startsWhenEverySecretIsSet() {
        assertThatCode(this::runGuard).doesNotThrowAnyException();
    }

    @Test
    void namesEveryMissingVariable() {
        environment.setProperty("JWT_SECRET", "");
        environment.setProperty("CLOUDINARY_API_KEY", "  ");

        assertThatThrownBy(this::runGuard)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET, CLOUDINARY_API_KEY")
                .hasMessageNotContaining("CLOUDINARY_CLOUD_NAME")
                .hasMessageNotContaining("fake");
    }

    private void runGuard() {
        RequiredSecretsGuard guard = new RequiredSecretsGuard();
        guard.setEnvironment(environment);
        guard.postProcessBeanFactory(null);
    }
}
