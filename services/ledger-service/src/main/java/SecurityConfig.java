package com.payanywhere.ledger;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
public class SecurityConfig {
 @Bean SecurityFilterChain chain(HttpSecurity h,JwtAuthFilter f)throws Exception{
  return h.csrf(c->c.disable()).addFilterBefore(f,UsernamePasswordAuthenticationFilter.class)
   .authorizeHttpRequests(a->a.requestMatchers("/actuator/health").permitAll().anyRequest().authenticated()).build();
 }
}
