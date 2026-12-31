package tn.esprit.student_service.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/info",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Annonces : tous les rôles authentifiés
                        .requestMatchers(HttpMethod.GET, "/api/announcements")
                        .hasAnyRole("STUDENT", "STAFF", "ADMIN")

                        // Détail d'un étudiant (nécessaire à l'inscription)
                        .requestMatchers(HttpMethod.GET, "/api/students/{id}")
                        .hasAnyRole("STUDENT", "STAFF", "ADMIN")

                        // Consultation des étudiants : STAFF et ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/students/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        // Gestion des étudiants : ADMIN uniquement
                        .requestMatchers("/api/students/**")
                        .hasRole("ADMIN")

                        // Consultation des années académiques : tous les rôles
                        .requestMatchers(HttpMethod.GET, "/api/academic-years/**")
                        .hasAnyRole("STUDENT", "STAFF", "ADMIN")

                        // Gestion des années académiques : ADMIN uniquement
                        .requestMatchers("/api/academic-years/**")
                        .hasRole("ADMIN")

                        // Consultation des inscriptions : STAFF et ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/enrollments/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        // Gestion des inscriptions : STAFF et ADMIN
                        .requestMatchers("/api/enrollments/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                jwtAuthenticationConverter()
                        ))
                )
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            Map<String, Object> realmAccess =
                    jwt.getClaim("realm_access");

            if (realmAccess == null) {
                return List.<GrantedAuthority>of();
            }

            Object rolesObject = realmAccess.get("roles");

            if (!(rolesObject instanceof Collection<?> roles)) {
                return List.<GrantedAuthority>of();
            }

            return roles.stream()
                    .filter(String.class::isInstance)
                    .map(role -> (GrantedAuthority)
                            new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
        });

        return converter;
    }
}
