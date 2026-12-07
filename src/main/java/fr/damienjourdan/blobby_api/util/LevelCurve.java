package fr.damienjourdan.blobby_api.util;

public class LevelCurve {
    private static final int MAX_LEVEL = 100;

    private LevelCurve() {}

    /**
     * XP requise pour passer de `level` à `level + 1`.
     */
    public static int xpRequiredForNextLevel(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("Level must be >= 1");
        }
        return (int) Math.round(10.0 * Math.pow(level, 1.5));
    }

    public static int maxLevel() {
        return MAX_LEVEL;
    }
}
