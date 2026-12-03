package com.example.torneosdeportivosuniversitarios.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Endpoints públicos (Registro y Login según especificación 5.1; Swagger/OpenAPI)
                        .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // 5.1 /api/auth/me requiere autenticación con JWT
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()

                        // 5.2 Roles y Usuarios
                        .requestMatchers("/api/roles/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/usuarios/**").hasAuthority("ROLE_ADMIN")

                        // Automatizaciones (Cron Jobs y Caché)
                        .requestMatchers("/api/automatizaciones/**").hasAuthority("ROLE_ADMIN")

                        // Notificaciones
                        .requestMatchers(HttpMethod.POST, "/api/notificaciones/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/notificaciones/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/notificaciones/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/notificaciones/**").authenticated()

                        // 5.3 Torneos
                        .requestMatchers(HttpMethod.POST, "/api/torneos").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/torneos/{id}").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/torneos/{id}/iniciar").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/torneos/{id}/cerrar").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/torneos/**").authenticated()

                        // 5.4 Equipos
                        .requestMatchers(HttpMethod.POST, "/api/equipos/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/equipos/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/equipos/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/equipos/**").authenticated()

                        // 5.5 Jugadores
                        .requestMatchers(HttpMethod.POST, "/api/jugadores").hasAnyAuthority("ROLE_ADMIN", "ROLE_ESTUDIANTE")
                        .requestMatchers(HttpMethod.PUT, "/api/jugadores/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/jugadores/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/jugadores/**").authenticated()

                        // 5.6 Inscripciones
                        .requestMatchers(HttpMethod.POST, "/api/inscripciones").hasAnyAuthority("ROLE_ADMIN", "ROLE_ESTUDIANTE")
                        .requestMatchers(HttpMethod.PUT, "/api/inscripciones/{id}/retirar").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/inscripciones/**").authenticated()

                        // 5.7 Partidos
                        .requestMatchers(HttpMethod.POST, "/api/partidos").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/partidos/{id}/aplazar").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/partidos/{id}/registrar-resultado").hasAnyAuthority("ROLE_ADMIN", "ROLE_ARBITRO")
                        .requestMatchers(HttpMethod.GET, "/api/partidos/**").authenticated()

                        // Todo lo demás requiere autenticación
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
