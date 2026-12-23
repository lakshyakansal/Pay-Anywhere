package com.payanywhere.ledger;
import jakarta.persistence.*;
import java.time.Instant; import java.util.UUID;
@Entity @Table(name="accounts",schema="ledger")
public class Account {
 @Id public UUID id=UUID.randomUUID();
 @Column(name="owner_id",nullable=false) public UUID ownerId;
 @Column(nullable=false,length=3) public String currency;
 @Column(nullable=false) public String status="ACTIVE";
 @Column(name="created_at",nullable=false) public Instant createdAt=Instant.now();
 protected Account(){}
 public Account(UUID ownerId,String currency){this.ownerId=ownerId;this.currency=currency;}
}
