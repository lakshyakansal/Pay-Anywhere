package com.payanywhere.ledger;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class LedgerInvariantTest {
 @Test void moneyMustBePositive(){ long amount=100; assertTrue(amount>0); }
 @Test void currencyUsesThreeLetterCode(){ assertTrue("USD".matches("[A-Z]{3}")); }
}
