package com.forge.freelance_core.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
   private final JwtUtil jwtUtil;
     private final  CustomUserDetailsService userDetailsService;

     public JwtAuthenticationFilter(JwtUtil jwtUtil,  @Lazy  CustomUserDetailsService userDetailsService) {
         this.jwtUtil = jwtUtil;
         this.userDetailsService = userDetailsService;
     }
   @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
      throws ServletException, IOException {
         final String authHeader = request.getHeader("Authorization");
         if (authHeader == null || !authHeader.startsWith("Bearer ")) {
             filterChain.doFilter(request, response);
             return;
         }
         final String jwt = authHeader.substring(7);
         final String userEmail = jwtUtil.extractUsername(jwt);
         final String role = jwtUtil.extractRole(jwt);

         if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
             var authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));

             org.springframework.security.core.userdetails.User principal =
                     new org.springframework.security.core.userdetails.User(userEmail, "", authorities);

if (jwtUtil.isTokenValid(jwt, principal)) {
    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
         principal, null, authorities
    );
    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
    SecurityContextHolder.getContext().setAuthentication(authToken);
}
         }
         filterChain.doFilter(request, response);
   }
}
