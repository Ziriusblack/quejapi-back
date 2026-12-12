package com.quejapp.quejapi.service;

import com.quejapp.quejapi.model.Role;
import com.quejapp.quejapi.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("JwtService - Pruebas Unitarias")
class JwtServiceUnitTest {

    private static final String SECRET = "test-only-secret-test-only-secret-test-only-secret-0123456789";

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder().email("juan@test.com").role(Role.USER).build();
        UserDetailsService userDetailsService = mock(UserDetailsService.class);
        when(userDetailsService.loadUserByUsername("juan@test.com")).thenReturn(user);

        jwtService = new JwtService(userDetailsService);
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
    }

    @Test
    @DisplayName("El refresh token se identifica como refresh y el de acceso no")
    void tipoDeToken() {
        String refresh = jwtService.generateRefresh(new HashMap<>(), user);
        String access = jwtService.generateToken(user);

        assertTrue(jwtService.isRefreshToken(refresh));
        assertFalse(jwtService.isRefreshToken(access));
    }

    @Test
    @DisplayName("validateToken: un token de acceso válido es aceptado")
    void validateToken_accesoValido() {
        assertTrue(jwtService.validateToken(jwtService.generateToken(user)));
    }

    @Test
    @DisplayName("validateToken: un refresh token no sirve como token de acceso")
    void validateToken_refreshRechazado() {
        assertFalse(jwtService.validateToken(jwtService.generateRefresh(new HashMap<>(), user)));
    }

    @Test
    @DisplayName("validateToken: texto que no es un JWT devuelve false en vez de lanzar excepción")
    void validateToken_basura() {
        assertFalse(jwtService.validateToken("esto-no-es-un-jwt"));
    }

    @Test
    @DisplayName("validateToken: un token firmado con otra clave es rechazado")
    void validateToken_otraClave() {
        JwtService otro = new JwtService(mock(UserDetailsService.class));
        ReflectionTestUtils.setField(otro, "secretKey", "otra-clave-otra-clave-otra-clave-otra-clave-0123456789");

        assertFalse(jwtService.validateToken(otro.generateToken(user)));
    }
}
