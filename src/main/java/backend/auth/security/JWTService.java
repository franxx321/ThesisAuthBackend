package backend.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JWTService {
    private final Key key = Keys.hmacShaKeyFor("CHANGE_THIS_DEMO_SECRET_KEY_256_BITS_MINIMUM_!".getBytes());

    public String generate(String email, Long userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(email)
                .addClaims(Map.of("uid", userId))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(3600)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

    public String getEmail(Jws<Claims> jws) {
        return jws.getBody().getSubject();
    }

    public Long getUserId(Jws<Claims> jws) {
        Object v = jws.getBody().get("uid");
        return v == null ? null : Long.valueOf(v.toString());
    }
}