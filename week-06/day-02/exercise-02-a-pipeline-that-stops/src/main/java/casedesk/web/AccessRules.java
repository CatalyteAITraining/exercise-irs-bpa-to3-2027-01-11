package casedesk.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** Who may send which request. Only a supervisor closes a case. The rest needs a sign-in, except what the lines below name. */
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
                        .requestMatchers(HttpMethod.POST, "/api/cases/*/closing").hasRole("SUPERVISOR")
                        // The nightly import has no sign-in. ImportKeyFilter asks it for its key.
                        .requestMatchers("/api/imports/**").permitAll()
                        // The platform asks these, and it can't sign in. They say how the service is, and nothing about a case.
                        .requestMatchers("/actuator/health/**", "/actuator/prometheus").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults()))
                .build();
    }
}
