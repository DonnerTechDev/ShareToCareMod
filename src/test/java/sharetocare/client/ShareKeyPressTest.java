package sharetocare.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShareKeyPressTest {
    @Test void acceptsOnlyFreshClicksWhileActive() {
        ShareKeyPress key = new ShareKeyPress();
        assertFalse(key.tick(true, false, false, false));
        assertTrue(key.tick(true, true, true, false));
        assertFalse(key.tick(true, true, true, false));
        assertFalse(key.tick(true, false, false, false));
        assertTrue(key.tick(true, true, true, false));
    }

    @Test void focusAndPlayerChangesDoNotTriggerAnOffer() {
        ShareKeyPress key = new ShareKeyPress();
        assertFalse(key.tick(false, true, true, false));
        assertFalse(key.tick(true, true, true, false));
        assertFalse(key.tick(true, true, true, false));
        assertFalse(key.tick(true, false, false, false));
        assertFalse(key.tick(true, true, true, true));
        assertFalse(key.tick(true, true, true, false));
        assertFalse(key.tick(true, false, false, false));
        assertTrue(key.tick(true, true, true, false));
    }

    @Test void requiresAClickEvenWhenKeyGoesDown() {
        ShareKeyPress key = new ShareKeyPress();
        key.tick(true, false, false, false);
        assertFalse(key.tick(true, true, false, false));
    }
}
