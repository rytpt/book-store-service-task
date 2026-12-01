package com.epam.rd.autocode.spring.project.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.Duration;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    private final JwtService service = new JwtService(SECRET, 30, false);

    @Test
    void generateAndParse_roundTrip() {
        String token = service.generateToken("c@c.com", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        Claims claims = service.parse(token);

        assertEquals("c@c.com", claims.getSubject());
        assertEquals(List.of("ROLE_CUSTOMER"), claims.get("roles", List.class));
    }

    @Test
    void parse_expiredToken_throws() {
        JwtService expired = new JwtService(SECRET, -1, false);
        String token = expired.generateToken("c@c.com", List.of());

        assertThrows(ExpiredJwtException.class, () -> service.parse(token));
    }

    @Test
    void parse_tokenSignedWithOtherKey_throws() {
        String otherSecret = Base64.getEncoder().encodeToString("ffffffffffffffffffffffffffffffff".getBytes());
        String token = new JwtService(otherSecret, 30, false).generateToken("c@c.com", List.of());

        assertThrows(JwtException.class, () -> service.parse(token));
    }

    @Test
    void parse_garbage_throws() {
        assertThrows(JwtException.class, () -> service.parse("not.a.token"));
    }

    @Test
    void createCookie_hasSecurityAttributes() {
        ResponseCookie cookie = new JwtService(SECRET, 30, true).createCookie("abc");

        assertEquals("JWT", cookie.getName());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
        assertEquals("Lax", cookie.getSameSite());
        assertEquals("/", cookie.getPath());
        assertEquals(Duration.ofMinutes(30), cookie.getMaxAge());
    }

    @Test
    void createCookie_notSecureLocally() {
        assertFalse(service.createCookie("abc").isSecure());
    }
}