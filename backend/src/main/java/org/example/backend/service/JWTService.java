package org.example.backend.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.backend.constants.SecurityConstants;
import org.example.backend.model.Role;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JWTService {

    private final SecretKey secretKey;
    private static final long EXPIRATION_TIME = 1000*60*60;

    public JWTService() {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SecurityConstants.JWT_KEY));
    }

    public String generateToken(String mail, Role role){
        return Jwts.builder().subject(mail).claim("role", role.name()).issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)).signWith(secretKey)
                .compact();
    }

    private Claims extractClaims (String token){
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
    }

    public String extractMail(String token){
        return extractClaims(token).getSubject();
    }

    public Role extractRole(String token){
        return Role.valueOf(extractClaims(token).get("role", String.class));
    }

    public boolean validateToken(String token){
        try{
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e){
            return false;
        }
    }
}
