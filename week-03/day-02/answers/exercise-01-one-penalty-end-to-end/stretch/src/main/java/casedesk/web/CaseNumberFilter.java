package casedesk.web;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Puts the case number from the path on every log line of the request. */
@Component
public class CaseNumberFilter extends OncePerRequestFilter {

    private static final Pattern CASE_PATH = Pattern.compile("/api/cases/(\\d+)(/.*)?");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse answer, FilterChain rest)
            throws ServletException, IOException {
        Matcher path = CASE_PATH.matcher(request.getRequestURI());
        if (!path.matches()) {
            rest.doFilter(request, answer);
            return;
        }
        // Closed at the end, because the next request may use the same thread.
        try (MDC.MDCCloseable caseId = MDC.putCloseable("caseId", path.group(1))) {
            rest.doFilter(request, answer);
        }
    }
}
