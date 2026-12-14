package sharetocare;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GiftExchangeTest {
    @Test void fullTransferLeavesNothing() {
        assertEquals(0, GiftTransfer.remaining(8, 12, 20));
        assertEquals(0, GiftTransfer.remaining(8, 12, 25));
    }

    @Test void partialTransferLeavesOnlyWhatDidNotFit() {
        assertEquals(5, GiftTransfer.remaining(8, 12, 15));
    }

    @Test void noInventoryIncreaseLeavesTheWholeOffer() {
        assertEquals(8, GiftTransfer.remaining(8, 12, 12));
        assertEquals(8, GiftTransfer.remaining(8, 12, 11));
    }

    @Test void creativeDiscardedCopyCannotBeCountedAsGiven() {
        // Creative may consume the entire moving copy regardless of actual insertion.
        assertEquals(5, GiftTransfer.remaining(8, 12, 15));
        assertEquals(8, GiftTransfer.remaining(8, 12, 12));
    }
}
