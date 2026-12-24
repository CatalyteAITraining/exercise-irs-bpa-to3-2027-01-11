package example.signin;

import java.io.IOException;
import java.net.URI;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * A browser never sees this server's own address, only the screen's, whose server passes requests on to here.
 * So every address that this server writes, in a redirect or in a token, must start with the screen's address.
 * The request says which of the two known addresses it came by. Any other name in it is not used.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class ScreenAddress extends OncePerRequestFilter {

    private final List<URI> known;

    ScreenAddress(@Value("${desk.screen-addresses[0]}") URI local, @Value("${desk.screen-addresses[1]}") URI workstation) {
        this.known = List.of(local, workstation);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String forwarded = request.getHeader("X-Forwarded-Host");
        String host = forwarded != null ? forwarded.split(",")[0].trim() : request.getHeader("Host");
        URI address = known.stream().filter(one -> one.getAuthority().equalsIgnoreCase(host)).findFirst().orElse(known.getFirst());
        chain.doFilter(new SeenFrom(address, request), response);
    }

    /** The same request, as if it had been sent straight to the screen's address. */
    private static class SeenFrom extends HttpServletRequestWrapper {

        private final URI address;

        SeenFrom(URI address, HttpServletRequest request) {
            super(request);
            this.address = address;
        }

        @Override
        public String getScheme() {
            return address.getScheme();
        }

        @Override
        public String getServerName() {
            return address.getHost();
        }

        @Override
        public int getServerPort() {
            return address.getPort() != -1 ? address.getPort() : isSecure() ? 443 : 80;
        }

        @Override
        public boolean isSecure() {
            return getScheme().equals("https");
        }

        @Override
        public StringBuffer getRequestURL() {
            return new StringBuffer(address.toString()).append(getRequestURI());
        }
    }
}
