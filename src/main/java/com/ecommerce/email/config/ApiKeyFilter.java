package com.ecommerce.email.config;

import com.ecommerce.email.exception.AppException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class ApiKeyFilter extends OncePerRequestFilter {

    private final SecurityProperties securityProperties;
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !PATH_MATCHER.match("/api/**", path) || PATH_MATCHER.match("/api/v1/emails/logs/**", path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String headerValue = request.getHeader(securityProperties.getHeaderName());
        if (!StringUtils.hasText(headerValue) || !headerValue.equals(securityProperties.getKey())) {
            throw new AppException("Invalid API key", "UNAUTHORIZED", HttpStatus.UNAUTHORIZED);
        }
        filterChain.doFilter(request, response);
    }
}
