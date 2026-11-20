package org.example.uno.Controller;

public class GameSetting {
    private static boolean roundMode;
    private static int limit;

    public static void setSettings(boolean isRoundMode, int limit) {
        roundMode = isRoundMode;
        GameSetting.limit = limit;
    }
    public static boolean isRoundMode() {
        return roundMode;
    }
    public static int getLimit() {
        return limit;
    }
}
