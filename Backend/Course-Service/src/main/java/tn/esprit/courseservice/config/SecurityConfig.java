package tn.esprit.courseservice.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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

                        // Appels Feign de Timetable et Attendance (sans token) :
                        // lecture d'un cours et des affectations d'un enseignant
                        .requestMatchers(HttpMethod.GET, "/api/courses/{id}")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/assignments/teacher/**")
                        .permitAll()

                        // Consultation des cours et des matières : tous les rôles
                        .requestMatchers(HttpMethod.GET, "/api/courses/**", "/api/subjects/**")
                        .hasAnyRole("STUDENT", "STAFF", "ADMIN")

                        // Consultation des affectations : STAFF et ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/assignments/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        // Suppression : ADMIN uniquement
                        .requestMatchers(HttpMethod.DELETE, "/api/**")
                        .hasRole("ADMIN")

                        // Création, modification, ouverture/fermeture, affectations : STAFF et ADMIN
                        .requestMatchers("/api/courses/**", "/api/subjects/**", "/api/assignments/**")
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