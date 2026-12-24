package casedesk.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/** Used by check.mjs, on a copy of the service: while "now" is set, these rules decide
 * about every penalty request, and nothing in AccessRules does. Other requests, such as /api/last-days, keep your rules. */
@Configuration
class OtherRules {

    static volatile String now;

    @Bean
    @Order(-1000)
    SecurityFilterChain rulesForAWhile(HttpSecurity http) throws Exception {
        return http.securityMatcher(request -> now != null && request.getRequestURI().endsWith("/penalties"))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(requests -> requests.anyRequest().access((person, request) -> {
                    boolean worker = person.get().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_WORKER"));
                    boolean supervisor = person.get().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SUPERVISOR"));
                    return new AuthorizationDecision(switch (now) {
                        // The worker stays out here, so only the test with no sign-in can notice.
                        case "nobody needs a sign-in" -> !worker;
                        case "a worker may do it too" -> worker || supervisor;
                        case "no supervisor may do it" -> false;
                        default -> throw new IllegalStateException(now);
                    });
                }))
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults()))
                .build();
    }
}
