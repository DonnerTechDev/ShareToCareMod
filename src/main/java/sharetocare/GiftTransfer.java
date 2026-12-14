package sharetocare;

/** Computes what remains with the giver from the actual inventory count change. */
final class GiftTransfer {
    private GiftTransfer() {}

    static int remaining(int offered, int before, int after) {
        int moved = after - before;
        return moved <= 0 ? offered : Math.max(0, offered - moved);
    }
}
