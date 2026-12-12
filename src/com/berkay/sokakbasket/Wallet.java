package com.berkay.sokakbasket;

/** All mutations are committed by the Android owner as a single preferences transaction. */
public final class Wallet {
    public static final String[][] NAMES=Catalog.NAMES;
    public static final int[][] PRICES=Catalog.PRICES;
    public int coins, best;
    public final int[] owned = {1, 1, 1}, selected = {0, 0, 0};
    public boolean has(int category, int item) { return Catalog.valid(category,item)&&(owned[category] & (1 << item)) != 0; }
    public boolean buyOrEquip(int category, int item) {
        if (!Catalog.valid(category,item)) return false;
        if (!has(category, item)) {
            int price = PRICES[category][item];
            if (coins < price) return false;
            coins -= price; owned[category] |= 1 << item;
        }
        selected[category] = item; return true;
    }
    public void basket(boolean clean, int score) { if (clean) coins++; if (score > best) best = score; }
}
