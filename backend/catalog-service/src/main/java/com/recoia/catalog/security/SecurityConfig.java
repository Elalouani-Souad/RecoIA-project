
package com.recoia.catalog.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            // Désactiver CSRF : notre API utilise des JWT sans session
            .csrf(csrf -> csrf.disable())

            // Aucune session HTTP côté serveur
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Définir les autorisations
            .authorizeHttpRequests(auth -> auth

                // Consultation des formations : STUDENT et ADMIN
                .requestMatchers(HttpMethod.GET, "/api/catalog/formations/**")
                .hasAnyRole("STUDENT", "ADMIN")

                // Consultation des catégories : STUDENT et ADMIN
                .requestMatchers(HttpMethod.GET, "/api/catalog/categories/**")
                .hasAnyRole("STUDENT", "ADMIN")

                // Gestion des formations : ADMIN uniquement
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/catalog/formations"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/catalog/formations/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/catalog/formations/**"
                ).hasRole("ADMIN")

                // Gestion des catégories : ADMIN uniquement
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/catalog/categories"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/catalog/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/catalog/categories/**"
                ).hasRole("ADMIN")

                // Images : ADMIN uniquement
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/catalog/images/**"
                ).hasRole("ADMIN")

                // Import CSV et historique : ADMIN uniquement
                .requestMatchers("/api/catalog/import/**")
                .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/uploads/**")
                .permitAll()

                        .requestMatchers("/graphql").authenticated()
                        .requestMatchers("/error").permitAll()

                // Toute autre requête nécessite une authentification
                .anyRequest().authenticated()
            )

            // Désactiver les mécanismes d'authentification classiques
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            // Ajouter notre filtre JWT avant le filtre standard
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
// son role : définira les règles d'accès de Catalog Service.