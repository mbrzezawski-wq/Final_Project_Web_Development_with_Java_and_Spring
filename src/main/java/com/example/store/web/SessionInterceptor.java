package com.example.store.web;

import com.example.store.error.UnauthorizedException;
import com.example.store.model.Session;
import com.example.store.repo.SessionRepository;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.lang.NonNull;

import java.time.Instant;

@Component
public class SessionInterceptor implements HandlerInterceptor {

    public static final String ATTR_SESSION = "auth.session";
    private final SessionRepository sessionRepo;

    private static final long SESSION_SECONDS = 30L * 60;

    public SessionInterceptor(SessionRepository sessionRepo) {
        this.sessionRepo = sessionRepo;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        String path = request.getRequestURI();

        if (path.startsWith("/api/users/register") || path.startsWith("/api/auth/login") || path.startsWith("/api/products") || path.startsWith("/h2")) {
            return true;
        }

        String sessionId = request.getHeader("X-Session-Id");
        if (sessionId == null || sessionId.isBlank()) {
            throw new UnauthorizedException("Missing X-Session-Id");
        }

        Session session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new UnauthorizedException("Invalid session"));

        Instant now = Instant.now();
        if (session.isExpired(now)) {
            sessionRepo.delete(session);
            throw new UnauthorizedException("Session expired");
        }

        session.extendTo(now.plusSeconds(SESSION_SECONDS));
        sessionRepo.save(session);

        request.setAttribute(ATTR_SESSION, session);
        return true;
    }
}
