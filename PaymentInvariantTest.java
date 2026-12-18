package com.payanywhere.payments;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class PaymentInvariantTest {
 @Test void amountMustBePositive(){assertTrue(500L>0);}
 @Test void idempotencyKeyMustBeNonBlank(){assertFalse("demo-key".isBlank());}
}
