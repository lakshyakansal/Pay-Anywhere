package com.payanywhere.identity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="users", schema="identity")
public class User {
 @Id public UUID id = UUID.randomUUID();
 @Column(nullable=false, unique=true) public String email;
 @Column(name="full_name", nullable=false) public String fullName;
 @Column(nullable=false) public String passwordHash;
 @Column(nullable=false) public String role = "CUSTOMER";
 @Column(nullable=false) public Instant createdAt = Instant.now();
 protected User(){}
 public User(String email,String fullName,String passwordHash){this.email=email;this.fullName=fullName;this.passwordHash=passwordHash;}
}
