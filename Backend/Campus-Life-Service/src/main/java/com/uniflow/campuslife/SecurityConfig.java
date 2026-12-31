package com.uniflow.campuslife;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**", "/swagger-ui.html",
                                "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        // Événements
                        .requestMatchers(HttpMethod.GET, "/events/student/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/events/**").authenticated()
                        .requestMatchers("/events/**").hasRole("ADMIN")
                        // Inscriptions
                        .requestMatchers(HttpMethod.POST, "/registrations/add/*").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.DELETE, "/registrations/*").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.PUT, "/registrations/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(keycloakConverter())));
        return http.build();
    }

    // Keycloak range les rôles dans realm_access.roles
    private JwtAuthenticationConverter keycloakConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return List.<GrantedAuthority>of();
            }
            return roles.stream()
                    .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
        });
        return converter;
    }
}