package casedesk.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** Who may send which request. Today, everybody may send every request. */
@Configuration
public class AccessRules {

    @Bean
    SecurityFilterChain rules(HttpSecurity http) throws Exception {
        return http
                // Only a token in each request says who somebody is. There is no cookie and no session to protect.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Yours: the desk's rules, in place of the one line that lets everybody in.
                .authorizeHttpRequests(requests -> requests
                        .anyRequest().permitAll())
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults()))
                .build();
    }
}
