package com.payanywhere.payments;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface TransferRepository extends JpaRepository<Transfer,UUID>{ Optional<Transfer> findByIdempotencyKey(String key); List<Transfer> findByCustomerIdOrderByCreatedAtDesc(UUID customerId); List<Transfer> findAllByOrderByCreatedAtDesc(); }
