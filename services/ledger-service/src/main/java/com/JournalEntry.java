package com.payanywhere.ledger;
import jakarta.persistence.*;
import java.time.Instant; import java.util.UUID;
@Entity @Table(name="journal_entries",schema="ledger")
public class JournalEntry {
 @Id public UUID id=UUID.randomUUID();
 @Column(name="transaction_id",nullable=false) public UUID transactionId;
 @Column(name="account_id",nullable=false) public UUID accountId;
 @Column(nullable=false) public String direction;
 @Column(name="amount_minor",nullable=false) public long amountMinor;
 @Column(nullable=false,length=3) public String currency;
 @Column(name="created_at",nullable=false) public Instant createdAt=Instant.now();
 protected JournalEntry(){}
 public JournalEntry(UUID tx,UUID account,String direction,long amount,String currency){this.transactionId=tx;this.accountId=account;this.direction=direction;this.amountMinor=amount;this.currency=currency;}
}
