package com.airline.reservation.security;

import com.airline.reservation.constant.SecurityConstants;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private Claims claims;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        filter = new JwtAuthenticationFilter(jwtService);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should authenticate and populate SecurityContext when valid Bearer JWT is provided")
    void shouldAuthenticateValidBearerToken() throws ServletException, IOException {
        String token = "valid.jwt.token";
        String authUserId = UUID.randomUUID().toString();
        String email = "passenger@airline.com";
        String role = "USER";

        when(request.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Bearer " + token);
        when(jwtService.isTokenValid(token)).thenReturn(true);
        when(jwtService.extractAllClaims(token)).thenReturn(claims);
        when(claims.getSubject()).thenReturn(email);
        when(claims.get(SecurityConstants.CLAIM_USER_ID, String.class)).thenReturn(authUserId);
        when(claims.get(SecurityConstants.CLAIM_ROLE, String.class)).thenReturn(role);

        filter.doFilter(request, response, filterChain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth, "Authentication should be present in SecurityContext");
        assertTrue(auth.getPrincipal() instanceof JwtUserPrincipal);

        JwtUserPrincipal principal = (JwtUserPrincipal) auth.getPrincipal();
        assertEquals(authUserId, principal.getAuthUserId());
        assertEquals(email, principal.getEmail());
        assertEquals(role, principal.getRole());
        assertTrue(principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not authenticate when Authorization header is missing")
    void shouldNotAuthenticateWhenHeaderMissing() throws ServletException, IOException {
        when(request.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn(null);

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    @DisplayName("Should not authenticate when Bearer prefix is missing")
    void shouldNotAuthenticateWhenNotBearerToken() throws ServletException, IOException {
        when(request.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Basic dXNlcjpwYXNz");

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    @DisplayName("Should not authenticate when token is invalid or expired")
    void shouldNotAuthenticateWhenTokenInvalid() throws ServletException, IOException {
        String token = "invalid.token";
        when(request.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Bearer " + token);
        when(jwtService.isTokenValid(token)).thenReturn(false);

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
