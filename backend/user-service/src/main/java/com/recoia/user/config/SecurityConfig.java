package com.recoia.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // Hacher les mots de passe avant leur stockage
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Configurer les règles de sécurité de l'application
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Désactiver CSRF car notre API utilise des tokens JWT
            .csrf(csrf -> csrf.disable())

            // Ne pas créer de session côté serveur
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Définir les routes publiques et protégées
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/users/auth/register",
                    "/api/users/auth/login"
                ).permitAll()
                .anyRequest().authenticated()
            )

            // Désactiver le formulaire de connexion et HTTP Basic
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            // Exécuter notre filtre JWT avant le filtre d'authentification standard
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
