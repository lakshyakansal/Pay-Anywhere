package com.payanywhere.ledger;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface AccountRepository extends JpaRepository<Account,UUID>{ List<Account> findByOwnerId(UUID ownerId); }
