package com.example.core_ledger.auth.services;


import com.example.core_ledger.auth.entities.Users;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.Column;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {


    @Value(value = "${spring.jwt.private.key}")
    private String privateKey;

    @Value(value = "${spring.jwt.public.key}")
    private String publicKey;

    //Generate token
    public String generateAccessToken(Users users) throws Exception {
        return Jwts.builder().subject(users.getUserId()).issuedAt(Date.from(Instant.now())).expiration(new Date(System.currentTimeMillis() + 900000))
                .claim("roles", users.getRole())
                .signWith(getPrivateKey(decodeKey(privateKey)), Jwts.SIG.RS256).compact();
    }

    //Get claims
    public Claims getClaims(String jwtToken) throws  Exception{
       return Jwts.parser().verifyWith(getPublicKey(decodeKey(publicKey))).build().parseSignedClaims(jwtToken).getPayload();
    }

    //generate refresh Token
    public  String generateRefreshToken(){
        return UUID.randomUUID().toString();
    }



    //decode key
    public byte[] decodeKey(String encodedKey) {
        return Base64.getDecoder().decode(encodedKey);
    }

    //Read private key
    public PrivateKey getPrivateKey(byte[] privateKeyStream) throws Exception {
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(privateKeyStream));
    }

    //Read public key
    public PublicKey getPublicKey(byte[] publicKeyStream) throws Exception {
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(publicKeyStream));


    }

    public String extractJwtToken(HttpServletRequest httpServletRequest) {
        return  httpServletRequest.getHeader("Authorization").substring(7);
    }

    public String extractUserId(HttpServletRequest httpServletRequest) throws Exception{
        String jwtToken= extractJwtToken(httpServletRequest);
        return Jwts.parser().verifyWith(getPublicKey(decodeKey(publicKey))).build().parseSignedClaims(jwtToken).getPayload().getSubject();
    }

}
