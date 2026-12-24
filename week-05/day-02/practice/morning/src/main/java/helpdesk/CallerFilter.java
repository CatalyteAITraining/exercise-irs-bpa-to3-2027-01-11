package helpdesk;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Runs before every controller. Whoever asks must say who they are. Nobody checks that it is true. */
@Component
public class CallerFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(CallerFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain next)
            throws ServletException, IOException {
        String caller = request.getHeader("X-Caller");
        if (caller != null && !caller.isBlank()) {
            next.doFilter(request, response);
            return;
        }
        log.warn("Request stopped: no caller");
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().write("Say who you are.\n");
    }
}
