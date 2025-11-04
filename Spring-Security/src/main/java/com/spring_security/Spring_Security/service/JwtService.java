package com.spring_security.Spring_Security.service;

import com.spring_security.Spring_Security.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {
    private String secretKey = null;

    public String getSecretKey() {
        return secretKey = "xJm3x9b4NqRfb8dsHkZQfBtPm5nV8l9r8mSWl98qZCs="; //generated from web for jwt secret key
    }


    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
               return Jwts
                .builder()
                .claims()
                .add(claims)
                .subject(user.getUserName())
                .issuer("Suryoday")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 60 * 10 * 1000))
                .and()
                .signWith(genrateKey())
                .compact();
    };

    private SecretKey genrateKey() {
        byte[] decode = Decoders.BASE64.decode(getSecretKey());
        return Keys.hmacShaKeyFor(decode);
    }

    public String extractUserName(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    private <T> T extractClaims(String token, Function<Claims, T> claimResolver) {
        Claims claims = extractClaims(token);
        return claimResolver.apply(claims);

    }

    private Claims extractClaims(String token) {
        return Jwts.parser().verifyWith(genrateKey()).build().parseSignedClaims(token).getPayload();
    }

    ;

    public boolean isTokenValid(String token, UserDetails userDetail) {
        final String userName = extractUserName(token);

        return (userName.equals(userDetail.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaims(token, Claims:: getExpiration);
    }
}
