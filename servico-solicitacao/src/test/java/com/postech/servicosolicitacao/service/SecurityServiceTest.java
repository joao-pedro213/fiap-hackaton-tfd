package com.postech.servicosolicitacao.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecurityServiceTest {
    private SecurityService securityService;
    private SecurityContext securityContext;

    @BeforeEach
    void setUp() {
        this.securityService = new SecurityService();
        this.securityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(this.securityContext);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void isCidadao_shouldReturnTrue_whenUserHasCidadaoRole() {
        Jwt jwt = createJwtWithRoles(List.of("CIDADAO"));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
        when(this.securityContext.getAuthentication()).thenReturn(authentication);

        boolean result = this.securityService.isCidadao();

        assertTrue(result);
    }

    @Test
    void isCidadao_shouldReturnFalse_whenUserDoesNotHaveCidadaoRole() {
        Jwt jwt = createJwtWithRoles(List.of("OPERADOR"));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
        when(this.securityContext.getAuthentication()).thenReturn(authentication);

        boolean result = this.securityService.isCidadao();

        assertFalse(result);
    }

    @Test
    void isCidadao_shouldReturnFalse_whenRolesIsEmpty() {
        Jwt jwt = createJwtWithRoles(List.of());
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
        when(this.securityContext.getAuthentication()).thenReturn(authentication);

        boolean result = this.securityService.isCidadao();

        assertFalse(result);
    }

    @Test
    void isOperador_shouldReturnTrue_whenUserHasOperadorRole() {
        Jwt jwt = createJwtWithRoles(List.of("OPERADOR"));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
        when(this.securityContext.getAuthentication()).thenReturn(authentication);

        boolean result = this.securityService.isOperador();

        assertTrue(result);
    }

    @Test
    void isOperador_shouldReturnFalse_whenUserDoesNotHaveOperadorRole() {
        Jwt jwt = createJwtWithRoles(List.of("CIDADAO"));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
        when(this.securityContext.getAuthentication()).thenReturn(authentication);

        boolean result = this.securityService.isOperador();

        assertFalse(result);
    }

    @Test
    void isOperador_shouldReturnFalse_whenRolesIsEmpty() {
        Jwt jwt = createJwtWithRoles(List.of());
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
        when(this.securityContext.getAuthentication()).thenReturn(authentication);

        boolean result = this.securityService.isOperador();

        assertFalse(result);
    }

    @Test
    void getTokenSub_shouldReturnSubjectFromJwt() {
        Jwt jwt = createJwtWithSubjectAndRoles("user-sub-esperado", List.of("CIDADAO"));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
        when(this.securityContext.getAuthentication()).thenReturn(authentication);

        String sub = this.securityService.getTokenSub();

        assertThat(sub).isEqualTo("user-sub-esperado");
    }

    private static Jwt createJwtWithSubjectAndRoles(String subject, List<String> roles) {
        Map<String, Object> realmAccess = Map.of("roles", roles);
        return Jwt.withTokenValue("token-value")
                .header("alg", "RS256")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("realm_access", realmAccess)
                .build();
    }

    private static Jwt createJwtWithRoles(List<String> roles) {
        Map<String, Object> realmAccess = Map.of("roles", roles);
        return new Jwt(
                "token-value",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "RS256"),
                Map.of("realm_access", realmAccess)
        );
    }
}