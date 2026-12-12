package com.quejapp.quejapi.service;

import com.quejapp.quejapi.dto.AuthenticationRequest;
import com.quejapp.quejapi.dto.AuthenticationResponse;
import com.quejapp.quejapi.dto.RegisterRequest;
import com.quejapp.quejapi.exception.EmailAlreadyRegisteredException;
import com.quejapp.quejapi.model.Role;
import com.quejapp.quejapi.model.User;
import com.quejapp.quejapi.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("AuthenticationService - Pruebas Unitarias")
class AuthenticationServiceUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    private RegisterRequest registerRequest(String email) {
        return RegisterRequest.builder()
                .firstname("Juan")
                .lastname("Perez")
                .email(email)
                .password("clave12345")
                .birthdate(new Date())
                .gender(0)
                .build();
    }

    @Test
    @DisplayName("register: normaliza el correo y guarda siempre el rol indicado por el servidor")
    void register_normalizaCorreo() {
        when(userRepository.existsByEmailIgnoreCase("juan@test.com")).thenReturn(false);
        when(passwordEncoder.encode("clave12345")).thenReturn("hash");
        when(jwtService.generateToken(any(User.class))).thenReturn("access");
        when(jwtService.generateRefresh(any(), any(User.class))).thenReturn("refresh");

        AuthenticationResponse res = authenticationService.register(registerRequest("  Juan@Test.COM "), Role.USER);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("juan@test.com", saved.getValue().getEmail());
        assertEquals(Role.USER, saved.getValue().getRole());
        assertEquals("access", res.getAuthenticationToken());
    }

    @Test
    @DisplayName("register: un correo ya registrado (aunque cambie la capitalización) lanza conflicto")
    void register_correoDuplicado() {
        when(userRepository.existsByEmailIgnoreCase("juan@test.com")).thenReturn(true);

        assertThrows(EmailAlreadyRegisteredException.class,
                () -> authenticationService.register(registerRequest("JUAN@test.com"), Role.USER));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register: un correo vacío responde 400")
    void register_correoVacio() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authenticationService.register(registerRequest("   "), Role.USER));
        assertEquals(400, ex.getStatusCode().value());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("authenticate: busca al usuario sin distinguir mayúsculas")
    void authenticate_correoSinDistinguirMayusculas() {
        User user = User.builder().email("juan@test.com").firstname("Juan").lastname("Perez")
                .role(Role.USER).build();
        when(userRepository.findByEmailIgnoreCase("juan@test.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(User.class))).thenReturn("access");
        when(jwtService.generateRefresh(any(), any(User.class))).thenReturn("refresh");
        when(jwtService.getExpirationDateFromToken("access")).thenReturn(new Date());

        AuthenticationRequest req = new AuthenticationRequest();
        req.setEmail("JUAN@Test.com");
        req.setPassword("clave12345");

        AuthenticationResponse res = authenticationService.authenticate(req);

        verify(authenticationManager).authenticate(any());
        verify(userRepository).findByEmailIgnoreCase("juan@test.com");
        assertEquals("access", res.getAuthenticationToken());
        assertEquals("refresh", res.getRefreshToken());
    }

    @Test
    @DisplayName("refreshToken: un token de acceso no sirve para renovar la sesión")
    void refreshToken_conTokenDeAcceso() {
        when(jwtService.isRefreshToken("token-de-acceso")).thenReturn(false);

        assertThrows(BadCredentialsException.class,
                () -> authenticationService.refreshToken("token-de-acceso"));
        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    @DisplayName("refreshToken: un refresh token válido entrega tokens nuevos")
    void refreshToken_valido() {
        User user = User.builder().email("juan@test.com").role(Role.USER).build();
        when(jwtService.isRefreshToken("refresh-viejo")).thenReturn(true);
        when(jwtService.getEmailFromToken("refresh-viejo")).thenReturn("juan@test.com");
        when(userRepository.findByEmailIgnoreCase("juan@test.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(User.class))).thenReturn("access-nuevo");
        when(jwtService.generateRefresh(any(), any(User.class))).thenReturn("refresh-nuevo");

        AuthenticationResponse res = authenticationService.refreshToken("refresh-viejo");

        assertEquals("access-nuevo", res.getAuthenticationToken());
        assertEquals("refresh-nuevo", res.getRefreshToken());
    }
}
