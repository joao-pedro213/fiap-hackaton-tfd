package com.postech.servicosolicitacao.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SecurityService {
    public boolean isCidadao() {
        return !getRolesFromJwtToken(getJwtTokenFromSecurityContext())
                .stream()
                .filter(role -> role.equals("CIDADAO"))
                .toList()
                .isEmpty();
    }

    public boolean isOperador() {
        return !getRolesFromJwtToken(getJwtTokenFromSecurityContext())
                .stream()
                .filter(role -> role.equals("OPERADOR"))
                .toList()
                .isEmpty();
    }

    public String getTokenSub() {
        return getJwtTokenFromSecurityContext().getSubject();
    }

    public String getPreferredUsername() {
        return getJwtTokenFromSecurityContext().getClaimAsString("preferred_username");
    }

    private static List<String> getRolesFromJwtToken(Jwt jwt) {
        return (List<String>) getJwtTokenFromSecurityContext()
                .getClaimAsMap("realm_access")
                .getOrDefault("roles", new ArrayList<>());
    }

    private static Jwt getJwtTokenFromSecurityContext() {
        return ((JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication()).getToken();
    }
}
