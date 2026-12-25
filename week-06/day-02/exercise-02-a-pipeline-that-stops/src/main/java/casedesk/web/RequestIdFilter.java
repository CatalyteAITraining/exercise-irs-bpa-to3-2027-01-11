package casedesk.web;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Supplied. Runs before every other filter, and gives each request a name.
 * The caller may send one in the header X-Request-Id. Without one, or with one of a strange form, the service makes one.
 * While the request is handled, every line that the service logs carries the name as "requestId".
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain next)
            throws ServletException, IOException {
        String sent = request.getHeader("X-Request-Id");
        String requestId = sent != null && sent.matches("[A-Za-z0-9-]{1,64}") ? sent : UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        response.setHeader("X-Request-Id", requestId);
        try {
            next.doFilter(request, response);
        } finally {
            MDC.remove("requestId");
        }
    }
}
