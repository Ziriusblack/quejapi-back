package com.quejapp.quejapi.configuration;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfiguration;
import com.quejapp.quejapi.model.Role;
import lombok.RequiredArgsConstructor;

/** SecurityConfiguration Clase principal donde se define la seguridad de la aplicación.

 Aquí se configuran:
 Qué rutas requieren autenticación
 Qué roles pueden acceder
 El uso de JWT
 La política de sesiones
 La configuración CORS */

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    // Filtro que valida el token JWT en cada petición
    private final JwtAuthenticationFilter jwtAuthFilter;

    // Componente que valida las credenciales del usuario
    private final AuthenticationProvider authenticationProvider;

    // Inyecta la variable CORS_ALLOWED_ORIGINS definida en Render / application.properties
    @Value("${CORS_ALLOWED_ORIGINS:http://localhost:4200}")
    private String allowedOrigins;

    /** SecurityFilterChain Define cómo Spring Security debe proteger la aplicación. */

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http

                // Se desactiva CSRF porque la API usa JWT y no sesiones
                .csrf(AbstractHttpConfigurer::disable)

                // Habilita CORS para permitir comunicación con el frontend
                .cors(Customizer.withDefaults())

                // Configuración de permisos para los endpoints
                .authorizeHttpRequests(request -> request

                        // Permite solicitudes OPTIONS (usadas por CORS)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Health check (Render / monitoreo)
                        .requestMatchers("/actuator/health/**").permitAll()

                        .requestMatchers("/error").permitAll()

                        // Login, registro, refresh y recuperación de contraseña
                        .requestMatchers("/api/auth/**").permitAll()

                        // Datos agregados y sin información personal (home pública)
                        .requestMatchers("/api/public/**").permitAll()

                        // TRANSICIÓN (Paso 2B): borrar esta línea cuando la web y Flutter
                        // ya usen /api/public/stats. Mientras exista, el overview sigue público.
                        .requestMatchers(HttpMethod.GET, "/api/stats/overview").permitAll()

                        // Solo administradores
                        .requestMatchers(
                                "/api/admin/**",
                                "/api/stats/**",
                                "/api/weka/**",
                                "/api/neural-priority/**",
                                "/api/chat", "/api/chat/**",
                                "/api/tools/**",
                                "/api/reportes/**")
                        .hasAuthority(Role.ADMINISTRATOR.name())

                        // Acceso para usuarios y administradores
                        .requestMatchers("/api/user/**")
                        .hasAnyAuthority(Role.USER.name(), Role.ADMINISTRATOR.name())

                        // Todo lo demás requiere sesión: lo no listado queda cerrado por defecto
                        .anyRequest().authenticated())

                // Sin credenciales válidas responde 401 (antes respondía 403)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                /** La aplicación usa JWT, por lo que no se guardan sesiones.
                 Cada petición debe enviar su token. */
                .sessionManagement(manager ->
                        manager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Proveedor que valida las credenciales del usuario
                .authenticationProvider(authenticationProvider)

                /** Se agrega el filtro JWT antes del filtro de autenticación
                 de Spring para validar el token en cada petición. */

                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** Configuración CORS: Permite que el frontend pueda hacer peticiones a la API. */

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Orígenes permitidos (frontend local, vercel y variable de entorno)
        configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:4200",
                "https://quejapi-front-lww2.vercel.app",
                "http://localhost:56898",
                allowedOrigins));

        // Métodos HTTP permitidos
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Headers permitidos en las solicitudes
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With"));

        // Permite enviar credenciales
        configuration.setAllowCredentials(true);

        // Tiempo de caché de la configuración CORS
        configuration.setMaxAge(3600L);

        // Aplica esta configuración a todas las rutas
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}