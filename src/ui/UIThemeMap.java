package ui;

/** Map id -> biome theme. Keeps interior and boss maps on the right palette. */
public final class UIThemeMap {
    private UIThemeMap() {
    }

    public static final UITheme TOWN = new UITheme(
            "town", "Stone Town", "scroll",
            "#3a2718", "#4e3724", "#9a6c3c", "#e0aa4e", "#f6d58a", "#fbefd9", "#c8b18a");
    public static final UITheme TIMBER = new UITheme(
            "timber", "Timber Interior", "scroll",
            "#2f1d10", "#4a2f1a", "#8a5a2e", "#d99a45", "#f0c078", "#f8e9cf", "#c0a078");
    public static final UITheme FOREST = new UITheme(
            "forest", "Deep Forest", "leaf",
            "#1d2a14", "#2f4220", "#6f8c42", "#b6d06a", "#e0f0a0", "#f0f6dc", "#b4c890");
    public static final UITheme WINTER = new UITheme(
            "winter", "Frostpeak", "snow",
            "#223142", "#365066", "#8fb4d0", "#d6ecff", "#ffffff", "#f4fbff", "#b4c8dc");
    public static final UITheme CAVE = new UITheme(
            "cave", "Ember Cavern", "flame",
            "#1a1411", "#2c2420", "#6b513c", "#e0893f", "#ffc070", "#f3e4d0", "#b8a088");
    public static final UITheme CLIFF = new UITheme(
            "cliff", "Windward Cliff", "mountain",
            "#2a2118", "#473724", "#9a7a4a", "#d8b05e", "#f4d894", "#f7edd8", "#c8b490");
    public static final UITheme DESERT = new UITheme(
            "desert", "Sunscorch Desert", "sun",
            "#3a2614", "#5c4024", "#b98a4c", "#f0c468", "#ffe0a0", "#fff4dc", "#d8c098");
    public static final UITheme VOID = new UITheme(
            "void", "Boss Sanctum", "skull",
            "#24111d", "#3a1c2b", "#8a3a4a", "#e05a6a", "#ff9aa6", "#ffe9ee", "#c8a0a8");

    /**
     * 0 town road, 1 general interior, 2 high road, 3 big-house interior,
     * 4 merchant interior, 5 character tent, 6 forest, 7 winter field,
     * 8 cave, 9 cliff, 10 desert, 11 forest interior, 12 winter interior,
     * 13 winter boss interior, 14 boss sanctum, 15 cliff interior,
     * 16 cave interior, 17 desert boss interior, 18 forest boss interior,
     * 19 desert interior.
     */
    public static UITheme forMap(int mapId) {
        switch (mapId) {
            case 0:
            case 2:
                return TOWN;
            case 1:
            case 3:
            case 4:
            case 5:
                return TIMBER;
            case 6:
            case 11:
            case 18:
                return FOREST;
            case 7:
            case 12:
            case 13:
                return WINTER;
            case 8:
            case 16:
                return CAVE;
            case 9:
            case 15:
                return CLIFF;
            case 10:
            case 17:
            case 19:
                return DESERT;
            case 14:
                return VOID;
            default:
                return TOWN;
        }
    }
}
