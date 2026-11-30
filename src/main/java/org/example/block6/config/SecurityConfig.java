package org.example.block6.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.csrf.ServerCsrfTokenRequestAttributeHandler;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http
                .authorizeExchange(exchange -> exchange

                        .pathMatchers(
                                "/oauth2/**",
                                "/login/**",
                                "/actuator/health"
                        ).permitAll()

                        .pathMatchers(
                                "/profile",
                                "/csrf",
                                "/api/**"
                        ).authenticated()

                        .pathMatchers("/actuator/**").denyAll()

                        .anyExchange().permitAll()
                )

                .oauth2Login(oauth2 -> oauth2
                        .authenticationSuccessHandler(
                                new RedirectServerAuthenticationSuccessHandler(
                                        "/purchase-records"
                                )
                        )
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new HttpStatusServerEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                )

                .csrf(csrf -> csrf
                        .csrfTokenRepository(
                                CookieServerCsrfTokenRepository
                                        .withHttpOnlyFalse()
                        )
                        .csrfTokenRequestHandler(
                                new ServerCsrfTokenRequestAttributeHandler()
                        )
                )
                .logout(logout -> logout
                        .logoutSuccessHandler(
                                (webFilterExchange, authentication) ->
                                        webFilterExchange
                                                .getExchange()
                                                .getSession()
                                                .flatMap(session ->
                                                        session.invalidate()
                                                )
                                                .then(Mono.fromRunnable(() ->
                                                        webFilterExchange
                                                                .getExchange()
                                                                .getResponse()
                                                                .setStatusCode(
                                                                        HttpStatus.NO_CONTENT
                                                                )
                                                ))
                        )
                )

                .build();
    }
}