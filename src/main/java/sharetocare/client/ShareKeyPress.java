package sharetocare.client;

/** Tracks key presses without treating keyboard repeat or restored focus as a new press. */
final class ShareKeyPress {
    private boolean wasDown;
    private boolean wasActive;

    boolean tick(boolean active, boolean down, boolean hadClick, boolean playerChanged) {
        boolean pressed = active && wasActive && !playerChanged && !wasDown && hadClick;
        wasActive = active;
        wasDown = active && down;
        return pressed;
    }
}
