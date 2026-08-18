package Shopping;

public final class StyleUtil {

    // ── PALETTE (Colors) ──
    public static final String TEAL_800  = "#085041"; // Your Brand Green
    public static final String DARK      = "#1C1A16"; // Your Brand Black
    public static final String BG        = "#FAF8F4"; // Creamy Background
    public static final String SURFACE   = "#FFFFFF"; // Pure White

    public static final String GRAY_100  = "#D3D1C7";

    // Main Card Style (Used in Product/Cart)
    public static final String CARD =
            "-fx-background-color:" + SURFACE + ";" +
                    "-fx-background-radius:12;" +
                    "-fx-border-color:" + GRAY_100 + ";" +
                    "-fx-border-radius:12;" +
                    "-fx-border-width:1;" +
                    "-fx-effect:dropshadow(gaussian,rgba(60,40,20,0.08),8,0,0,2);";

    // Standard Input Field
    public static final String INPUT =
            "-fx-background-color:" + SURFACE + ";" +
                    "-fx-border-color:" + GRAY_100 + ";" +
                    "-fx-border-radius:8;" +
                    "-fx-background-radius:8;" +
                    "-fx-border-width:1;" +
                    "-fx-padding:8 12 8 12;" +
                    "-fx-font-size:14;";

    // Primary Button Style (Black)
    public static final String BTN_PRIMARY =
            "-fx-background-color:" + DARK + ";" +
                    "-fx-text-fill:white;" +
                    "-fx-font-size:14;" +
                    "-fx-font-weight:bold;" +
                    "-fx-background-radius:8;" +
                    "-fx-cursor:hand;" +
                    "-fx-padding:10 24 10 24;";
}