
package ui;

import java.awt.Color;

public final class Theme {

    private Theme() {
        // Prevent object creation
    }

    // Main garden background
    public static final Color BACKGROUND =
            new Color(34, 55, 42);

    // Maze colours
    public static final Color WALL =
            new Color(91, 120, 82);

    public static final Color PATH =
            new Color(231, 219, 188);

    // Start and destination colours
    public static final Color START =
            new Color(148, 190, 125);

    public static final Color END =
            new Color(203, 130, 139);

    // Text and borders
    public static final Color TEXT =
            new Color(247, 241, 222);

    public static final Color BORDER =
            new Color(30, 48, 36);

    public static final Color STONE =
            new Color(171, 164, 137);

    // Additional interface colours
    public static final Color PANEL =
            new Color(47, 72, 53);

    public static final Color ACCENT =
            new Color(218, 177, 104);

    public static final Color MUTED_TEXT =
            new Color(195, 202, 177);

    public static final Color SUCCESS =
            new Color(145, 190, 125);

    public static final Color ERROR =
            new Color(210, 115, 112);
}
