package com.example.core_ledger.auth.services;


import com.example.core_ledger.auth.models.UserPrincipal;
import com.example.core_ledger.config.exceptions.AuthEntryPoint;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Service
public class JwtFilter extends OncePerRequestFilter {

    public JwtFilter(JwtService jwtService, AuthEntryPoint authEntryPoint, CustomUserDetailsService customUserDetailsService) {
        this.jwtService = jwtService;
        this.authEntryPoint = authEntryPoint;
        this.customUserDetailsService = customUserDetailsService;
    }

    private  final JwtService  jwtService;
    private final AuthEntryPoint authEntryPoint;
    private final CustomUserDetailsService customUserDetailsService;


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");


        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        Claims claims;
        try {
            claims = jwtService.getClaims(header.substring(7));   // parse + verify once
        } catch (ExpiredJwtException e) {
            authEntryPoint.commence(request, response, new BadCredentialsException("JWT expired"));
            return;
        } catch (JwtException | IllegalArgumentException e) {
            authEntryPoint.commence(request, response, new BadCredentialsException("Invalid JWT"));
            return;
        }catch (Exception e){
            authEntryPoint.commence(request, response, new BadCredentialsException("Error with jwt"));
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails user;
            try {
                user = customUserDetailsService.loadUserByUsername(claims.getSubject());
            } catch (UsernameNotFoundException e) {
                authEntryPoint.commence(request, response, new BadCredentialsException("Invalid JWT"));
                return;
            }

            if (!user.isEnabled() || !user.isAccountNonLocked()) {
                authEntryPoint.commence(request, response,
                        new LockedException("Account locked, contact customer support"));
                return;
            }

            var authentication = new UsernamePasswordAuthenticationToken(
                    user, null, user.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
