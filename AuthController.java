package com.payanywhere.identity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 public record Register(@Email @NotBlank String email,@NotBlank @Size(min=10,max=100) String password,@NotBlank @Size(max=120) String fullName){}
 public record Login(@Email @NotBlank String email,@NotBlank String password){}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody Register r){
  if(users.findByEmailIgnoreCase(r.email()).isPresent()) return ResponseEntity.status(409).body(Map.of("error","Email already registered"));
  User u=users.save(new User(r.email().toLowerCase(),r.fullName(),encoder.encode(r.password())));
  return ResponseEntity.status(201).body(Map.of("token",jwt.issue(u),"userId",u.id,"email",u.email,"role",u.role));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody Login r){
  User u=users.findByEmailIgnoreCase(r.email()).orElse(null);
  if(u==null || !encoder.matches(r.password(),u.passwordHash)) return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
  return ResponseEntity.ok(Map.of("token",jwt.issue(u),"userId",u.id,"email",u.email,"role",u.role));
 }
}
