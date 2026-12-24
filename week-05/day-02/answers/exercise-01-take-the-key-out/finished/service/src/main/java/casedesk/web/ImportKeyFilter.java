package casedesk.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UrlPathHelper;

/** Runs before every controller. The nightly import is a program and can't sign in, so it sends a key instead. */
@Component
public class ImportKeyFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ImportKeyFilter.class);

    private final byte[] importKey;

    public ImportKeyFilter(@Value("${casedesk.import-key}") String importKey) {
        if (importKey.isBlank()) {
            throw new IllegalStateException("The setting casedesk.import-key is empty");
        }
        this.importKey = importKey.getBytes(StandardCharsets.UTF_8);
    }

    /** True for every request that is not an import. Those need a sign-in: see AccessRules. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !UrlPathHelper.defaultInstance.getPathWithinApplication(request).startsWith("/api/imports/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain next)
            throws ServletException, IOException {
        String sent = request.getHeader("X-Import-Key");
        if (sent != null && isTheKey(sent)) {
            next.doFilter(request, response);
            return;
        }
        log.warn("Import refused: no key, or a wrong one");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/problem+json");
        response.getWriter().write("{\"status\":401,\"code\":\"IMPORT_KEY_REFUSED\",\"detail\":\"Send the import key.\"}");
    }

    /** Takes the same time for every wrong key, so that nobody can guess it letter by letter. */
    private boolean isTheKey(String sent) {
        return MessageDigest.isEqual(importKey, sent.getBytes(StandardCharsets.UTF_8));
    }
}
