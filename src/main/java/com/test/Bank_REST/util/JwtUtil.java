package com.test.Bank_REST.util;

import com.test.Bank_REST.config.jwt.UserPrincipal;
import com.test.Bank_REST.dto.ExceptionDto;
import com.test.Bank_REST.exception.NoProgramParameter;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    @Value("${jwt.secret.key}")
    private String jwtSecretKey;

    @Value("${jwt.expiration.time}")
    private Long jwtExpirationTime;

    private SecretKey getJwtSecretKey() {
        if (jwtSecretKey.isEmpty() || jwtSecretKey.length() < 32) {
            throw new NoProgramParameter(new ExceptionDto(20, "The encryption key is not specified."));
        }
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(UserPrincipal userPrincipal) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", userPrincipal.getUsername());
        claims.put("authorities", userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList());

        return createToken(claims, userPrincipal.getUsername());
    }

    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationTime))
                .signWith(getJwtSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getJwtSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            throw new RuntimeException("The token was not disassembled." + e);
        }
    }

    public <T> T getClaimsFromToken(String token, Function<Claims, T> resultClaims) {
        final Claims claims = getClaimsFromToken(token);
        return resultClaims.apply(claims);
    }

    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token, Claims::getSubject);
    }

    public boolean isExpiredToken(String token) {
        return getExpiredDateFromToken(token).before(new Date());
    }

    public Date getExpiredDateFromToken(String token) {
        return getClaimsFromToken(token, Claims::getExpiration);
    }

    public boolean validateToken(String token, UserPrincipal userPrincipal) {
        try {
            return userPrincipal.getUsername().equals(getUsernameFromToken(token)) && !isExpiredToken(token);
        } catch (Exception e) {
           return false;
        }
    }
}
