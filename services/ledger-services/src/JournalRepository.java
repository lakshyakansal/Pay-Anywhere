package com.payanywhere.ledger;
import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.util.*;
public interface JournalRepository extends JpaRepository<JournalEntry,UUID>{
 @Query("select coalesce(sum(case when j.direction='CREDIT' then j.amountMinor else -j.amountMinor end),0) from JournalEntry j where j.accountId=:id and j.currency=:currency")
 long balance(@Param("id") UUID id,@Param("currency") String currency);
}
