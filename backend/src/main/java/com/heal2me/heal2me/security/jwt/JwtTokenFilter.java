package com.heal2me.heal2me.security.jwt;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.heal2me.heal2me.security.AccountStatus;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtTokenProvider jwtTokenProvider;
    private final AccountStatus accountStatus;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            Optional<Authentication> authentication =
                    jwtTokenProvider.authenticate(header.substring(BEARER_PREFIX.length()));
            if (authentication.isPresent()) {
                if (!isEnabled(authentication.get())) {
                    // Con un 401 el frontend cierra la sesión. El token seguiría siendo válido hasta caducar
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }
                SecurityContextHolder.getContext().setAuthentication(authentication.get());
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isEnabled(Authentication authentication) {
        String authority = authentication.getAuthorities().iterator().next().getAuthority();
        String role = authority.substring(ROLE_PREFIX.length()).toLowerCase(Locale.ROOT);
        return accountStatus.isEnabled(role, authentication.getName());
    }
}
