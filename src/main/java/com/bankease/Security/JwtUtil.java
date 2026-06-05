package com.bankease.Security;

import java.security.Key;
import java.util.Date;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

public class JwtUtil {
    private static final String SECRET = "YmFua3Byb2plY3QtYmlsbHgtc2VjdXJlLWp3dC1rZXktMjAyNi1kZW1vLXVzZS1vbmx5";
    private static final Key secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
    public static String generateToken(String email,String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role",role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+86400000))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }
}

