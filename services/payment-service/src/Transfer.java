package com.payanywhere.payments;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="transfers",schema="payments")
public class Transfer {
 @Id public UUID id=UUID.randomUUID();
 @Column(name="customer_id",nullable=false) public UUID customerId;
 @Column(name="source_account_id",nullable=false) public UUID sourceAccountId;
 @Column(name="destination_account_id",nullable=false) public UUID destinationAccountId;
 @Column(name="amount_minor",nullable=false) public long amountMinor;
 @Column(nullable=false,length=3) public String currency;
 @Column(nullable=false) public String status;
 @Column(name="idempotency_key",nullable=false,unique=true) public String idempotencyKey;
 @Column(nullable=false) public String memo="";
 @Column(name="created_at",nullable=false) public Instant createdAt=Instant.now();
 protected Transfer(){}
 public Transfer(UUID customer,UUID source,UUID dest,long amount,String currency,String key,String memo){customerId=customer;sourceAccountId=source;destinationAccountId=dest;amountMinor=amount;this.currency=currency;idempotencyKey=key;this.memo=memo;status="PENDING";}
}
