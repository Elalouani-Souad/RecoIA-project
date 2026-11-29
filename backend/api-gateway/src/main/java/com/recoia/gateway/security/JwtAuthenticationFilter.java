package com.recoia.gateway.security;


import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.http.HttpMethod;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // Autoriser les requêtes OPTIONS (Preflight CORS)
        if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        // Autoriser les endpoints publics
        if (path.equals("/api/users/auth/register")
                || path.equals("/api/users/auth/login")
                || (path.startsWith("/uploads/")
                        && exchange.getRequest().getMethod() == HttpMethod.GET)) {
            return chain.filter(exchange);
        }

        // Récupérer le header Authorization
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        // Vérifier la présence du Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        try {
            // Vérifier le token
            if (!jwtService.isTokenValid(token)) {
                return unauthorized(exchange);
            }

            // Extraire les informations du token
            String email = jwtService.extractEmail(token);
            String role = jwtService.extractRole(token);

            if (email == null || role == null) {
                return unauthorized(exchange);
            }

            if (isAdminRequest(path, exchange.getRequest().getMethod().name())
                    && !role.equals("ADMIN")) {

                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            // Ajouter les informations utilisateur aux headers
            ServerHttpRequest request = exchange.getRequest()
                  .mutate()
                  .headers(headers -> {
                      headers.remove("X-User-Email");
                      headers.remove("X-User-Role");

                      headers.set("X-User-Email", email);
                      headers.set("X-User-Role", role);
                  })
                  .build();

            ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(request)
                    .build();

            return chain.filter(modifiedExchange);

        } catch (Exception e) {
            return unauthorized(exchange);
        }
    }

    private boolean isAdminRequest(String path, String method) {

        // Gestion des formations
        if (path.contains("/api/catalog/formations")) {
            return method.equals("POST")
                    || method.equals("PUT")
                    || method.equals("DELETE");
        }

        // Gestion des catégories
        if (path.contains("/api/catalog/categories")) {
            return method.equals("POST")
                    || method.equals("PUT")
                    || method.equals("DELETE");
        }

        // Téléchargement des images
        if (path.contains("/api/catalog/images")) {
            return method.equals("POST");
        }

        // Importation CSV et historique
        if (path.contains("/api/catalog/import")) {
            return true;
        }

        // Statistiques des utilisateurs (ADMIN uniquement)
        if (path.equals("/api/users/me/admin/count")) {
            return true;
        }

        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse()
                .setStatusCode(HttpStatus.UNAUTHORIZED);

        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
// ce fichier pour intercepte les requêtes et refuse celles qui ne possèdent pas un token valide, sauf les routes publiques.
