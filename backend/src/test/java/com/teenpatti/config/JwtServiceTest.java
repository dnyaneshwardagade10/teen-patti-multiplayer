
package com.teenpatti.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
    }

    @Test
    void shouldRejectMissingSecret() {

        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                null
        );

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.validateSecret()
        );
    }

    @Test
    void shouldRejectEmptySecret() {

        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                " "
        );

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.validateSecret()
        );
    }

    @Test
    void shouldRejectInvalidBase64Secret() {

        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                "not-valid-base64!"
        );

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.validateSecret()
        );
    }

    @Test
    void shouldRejectSecretShorterThan256Bits() {

        String weakSecret = Base64.getEncoder()
                .encodeToString(new byte[16]);

        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                weakSecret
        );

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.validateSecret()
        );
    }

    @Test
    void shouldAcceptSecretWithAtLeast256Bits() {

        String validSecret = Base64.getEncoder()
                .encodeToString(new byte[32]);

        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                validSecret
        );

        assertDoesNotThrow(
                () -> jwtService.validateSecret()
        );
    }
}
