package casedesk.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** Who may send which request. Only a supervisor records a penalty, closes a case or reads the report; the rest needs a sign-in. */
@Configuration
public class AccessRules {

    @Bean
    SecurityFilterChain rules(HttpSecurity http) throws Exception {
        return http
                // Only a token in each request says who somebody is. There is no cookie and no session to protect.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Spring takes the first line that fits a request, so the line for all the others comes last.
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, "/api/cases/*/penalties").hasRole("SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/cases/*/closing").hasRole("SUPERVISOR")
                        .requestMatchers("/api/reports/**").hasRole("SUPERVISOR")
                        // The nightly import has no sign-in. ImportKeyFilter asks it for its key.
                        .requestMatchers("/api/imports/**").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults()))
                .build();
    }
}
