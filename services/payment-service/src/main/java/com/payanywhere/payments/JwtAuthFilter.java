package com.payanywhere.payments;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
 private final javax.crypto.SecretKey key;
 public JwtAuthFilter(@Value("${app.jwt.secret}") String secret){key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String h=req.getHeader("Authorization");
  if(h!=null && h.startsWith("Bearer ")) try {
   Claims c=Jwts.parser().verifyWith(key).build().parseSignedClaims(h.substring(7)).getPayload();
   req.setAttribute("userId",c.getSubject()); req.setAttribute("role",c.get("role",String.class));
  } catch(JwtException ex){res.sendError(401,"Invalid token");return;}
  chain.doFilter(req,res);
 }
}
