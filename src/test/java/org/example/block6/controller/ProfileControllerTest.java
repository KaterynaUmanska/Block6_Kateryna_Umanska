package org.example.block6.controller;

import org.example.block6.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.security.test.web.reactive.server
        .SecurityMockServerConfigurers.mockOidcLogin;

@WebFluxTest(
        controllers = ProfileController.class,
        properties = {
                "spring.security.oauth2.client.registration.google.client-id=test-client",
                "spring.security.oauth2.client.registration.google.client-secret=test-secret",
                "spring.security.oauth2.client.registration.google.scope=openid,profile,email"
        }
)
@Import(SecurityConfig.class)
class ProfileControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void shouldReturnUnauthorizedWithoutAuthentication() {

        webTestClient.get()
                .uri("/profile")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldReturnAuthenticatedUserProfile() {

        webTestClient
                .mutateWith(mockOidcLogin()
                        .idToken(token -> token
                                .claim("name", "Test User")
                                .claim("email", "test@example.com")
                        )
                )
                .get()
                .uri("/profile")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Test User")
                .jsonPath("$.email").isEqualTo("test@example.com");
    }

    @Test
    void shouldRejectUnauthenticatedApiRequest() {

        webTestClient.get()
                .uri("/api/materials")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
