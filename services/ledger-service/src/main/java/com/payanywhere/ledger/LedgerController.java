package com.payanywhere.ledger;
import jakarta.servlet.http.HttpServletRequest; import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.http.*; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/accounts")
public class LedgerController {
 private final AccountRepository accounts; private final JournalRepository journal;
 public LedgerController(AccountRepository a,JournalRepository j){accounts=a;journal=j;}
 public record CreateAccount(@Pattern(regexp="[A-Z]{3}") String currency){}
 @PostMapping public ResponseEntity<?> create(@Valid @RequestBody CreateAccount r,HttpServletRequest req){
  UUID owner=UUID.fromString((String)req.getAttribute("userId")); Account a=accounts.save(new Account(owner,r.currency()));
  return ResponseEntity.status(201).body(Map.of("id",a.id,"currency",a.currency,"status",a.status));
 }
 @GetMapping public List<?> list(HttpServletRequest req){UUID owner=UUID.fromString((String)req.getAttribute("userId"));return accounts.findByOwnerId(owner).stream().map(a->Map.of("id",a.id,"currency",a.currency,"status",a.status,"balanceMinor",journal.balance(a.id,a.currency))).toList();}
 @GetMapping("/{id}/balance") public ResponseEntity<?> balance(@PathVariable UUID id,HttpServletRequest req){
  Account a=accounts.findById(id).orElse(null); if(a==null)return ResponseEntity.notFound().build();
  if(!a.ownerId.equals(UUID.fromString((String)req.getAttribute("userId"))) && !"OPS".equals(req.getAttribute("role")))return ResponseEntity.status(403).build();
  return ResponseEntity.ok(Map.of("accountId",id,"currency",a.currency,"balanceMinor",journal.balance(id,a.currency)));
 }
 @PostMapping("/internal/post-transfer") @Transactional public ResponseEntity<?> post(@RequestHeader("X-Internal-Secret") String secret,@RequestBody Map<String,String> body){
  if(!"local-internal-only-change".equals(secret))return ResponseEntity.status(403).build();
  UUID source=UUID.fromString(body.get("sourceAccountId")),dest=UUID.fromString(body.get("destinationAccountId")),tx=UUID.fromString(body.get("transactionId"));
  long amount=Long.parseLong(body.get("amountMinor"));String currency=body.get("currency");
  if(amount<=0 || source.equals(dest))return ResponseEntity.badRequest().body(Map.of("error","Invalid transfer"));
  Account s=accounts.findById(source).orElse(null),d=accounts.findById(dest).orElse(null);
  if(s==null||d==null||!s.currency.equals(currency)||!d.currency.equals(currency))return ResponseEntity.badRequest().body(Map.of("error","Accounts or currency invalid"));
  if(journal.balance(source,currency)<amount)return ResponseEntity.status(409).body(Map.of("error","Insufficient funds"));
  journal.save(new JournalEntry(tx,source,"DEBIT",amount,currency));journal.save(new JournalEntry(tx,dest,"CREDIT",amount,currency));
  return ResponseEntity.ok(Map.of("transactionId",tx,"status","POSTED","debitMinor",amount,"creditMinor",amount));
 }
}
