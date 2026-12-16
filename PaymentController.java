package com.payanywhere.payments;
import jakarta.servlet.http.HttpServletRequest; import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.*; import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*; import org.springframework.web.reactive.function.client.WebClient;
import java.util.*;
@RestController @RequestMapping("/transfers")
public class PaymentController {
 private final TransferRepository transfers; private final WebClient http; private final KafkaTemplate<String,String> kafka; private final String fraudUrl;
 public PaymentController(TransferRepository t,KafkaTemplate<String,String> k,@Value("${app.fraud-url}") String fraudUrl){transfers=t;kafka=k;this.fraudUrl=fraudUrl;http=WebClient.builder().build();}
 public record TransferRequest(@NotNull UUID sourceAccountId,@NotNull UUID destinationAccountId,@Positive long amountMinor,@Pattern(regexp="[A-Z]{3}") String currency,@Size(max=180) String memo){}
 @PostMapping public ResponseEntity<?> transfer(@RequestHeader("Idempotency-Key") @NotBlank String key,@Valid @RequestBody TransferRequest r,HttpServletRequest req){
  Optional<Transfer> existing=transfers.findByIdempotencyKey(key);if(existing.isPresent())return ResponseEntity.ok(existing.get());
  UUID customer=UUID.fromString((String)req.getAttribute("userId"));
  Map score=http.post().uri(fraudUrl+"/score").bodyValue(Map.of("customerId",customer.toString(),"amountMinor",r.amountMinor(),"currency",r.currency(),"newDevice",false)).retrieve().bodyToMono(Map.class).block();
  int risk=((Number)score.getOrDefault("riskScore",0)).intValue();
  Transfer t=new Transfer(customer,r.sourceAccountId(),r.destinationAccountId(),r.amountMinor(),r.currency(),key,r.memo()==null?"":r.memo());
  if(risk>=85){t.status="REVIEW";return ResponseEntity.status(202).body(transfers.save(t));}
  try {
   Map<String,String> body=Map.of("sourceAccountId",r.sourceAccountId().toString(),"destinationAccountId",r.destinationAccountId().toString(),"transactionId",t.id.toString(),"amountMinor",Long.toString(r.amountMinor()),"currency",r.currency());
   http.post().uri("http://ledger-service:8082/accounts/internal/post-transfer").header("X-Internal-Secret","local-internal-only-change").bodyValue(body).retrieve().bodyToMono(Map.class).block();
   t.status="COMPLETED"; Transfer saved=transfers.save(t); kafka.send("payment.events",saved.id.toString(),"{\"transferId\":\""+saved.id+"\",\"status\":\"COMPLETED\"}");
   return ResponseEntity.ok(saved);
  } catch(Exception e){t.status="FAILED";return ResponseEntity.status(409).body(transfers.save(t));}
 }
 @GetMapping public List<Transfer> list(HttpServletRequest req){String role=(String)req.getAttribute("role");if("OPS".equals(role))return transfers.findAllByOrderByCreatedAtDesc();UUID customer=UUID.fromString((String)req.getAttribute("userId"));return transfers.findByCustomerIdOrderByCreatedAtDesc(customer);}
}
