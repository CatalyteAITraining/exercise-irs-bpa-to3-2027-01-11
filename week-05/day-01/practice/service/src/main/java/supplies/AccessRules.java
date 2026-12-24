package supplies;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** A supervisor signs an order. Every other request needs a sign-in. */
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
                        .requestMatchers(HttpMethod.POST, "/api/orders/*/signature").hasRole("SUPERVISOR")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults()))
                .build();
    }
}
