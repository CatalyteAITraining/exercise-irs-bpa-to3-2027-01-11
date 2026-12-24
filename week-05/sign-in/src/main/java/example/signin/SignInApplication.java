package example.signin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * A practice sign-in server, for this course only. You don't change anything here.
 * It has two made-up people, and it writes each one's roles into the token, under the name "roles".
 */
@SpringBootApplication
public class SignInApplication {

    public static void main(String[] args) {
        SpringApplication.run(SignInApplication.class, args);
    }

    @Bean
    UserDetailsService people() {
        return new InMemoryUserDetailsManager(
                User.withUsername("robin").password("{noop}practice").roles("WORKER").build(),
                User.withUsername("dana").password("{noop}practice").roles("SUPERVISOR").build());
    }

    @Bean
    OAuth2TokenCustomizer<JwtEncodingContext> rolesInTheToken() {
        return context -> context.getClaims().claim("roles", context.getPrincipal().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(name -> name.startsWith("ROLE_"))
                .map(name -> name.substring("ROLE_".length()))
                .toList());
    }
}
