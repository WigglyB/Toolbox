package toolbox;

public final class ANSI {

    // Reset
    public static final String RESET = "\u001B[0m";

    // Foreground colors
    public static final String BLACK   = "\u001B[30m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";

    // Background colors
    public static final String BG_BLACK   = "\u001B[40m";
    public static final String BG_RED     = "\u001B[41m";
    public static final String BG_GREEN   = "\u001B[42m";
    public static final String BG_YELLOW  = "\u001B[43m";
    public static final String BG_BLUE    = "\u001B[44m";
    public static final String BG_MAGENTA = "\u001B[45m";
    public static final String BG_CYAN    = "\u001B[46m";
    public static final String BG_WHITE   = "\u001B[47m";

    // Text styles
    public static final String BOLD      = "\u001B[1m";
    public static final String DIM       = "\u001B[2m";
    public static final String ITALIC    = "\u001B[3m";
    public static final String UNDERLINE = "\u001B[4m";
    public static final String BLINK     = "\u001B[5m";
    public static final String REVERSE   = "\u001B[7m";
    public static final String HIDDEN    = "\u001B[8m";
    public static final String STRIKE    = "\u001B[9m";

    // 256-color foreground
    public static String color(int color) {
        return "\u001B[38;5;" + color + "m";
    }

    // 256-color background
    public static String background(int color) {
        return "\u001B[48;5;" + color + "m";
    }

    // RGB foreground
    public static String rgb(int r, int g, int b) {
        return "\u001B[38;2;" + r + ";" + g + ";" + b + "m";
    }

    // RGB background
    public static String backgroundRGB(int r, int g, int b) {
        return "\u001B[48;2;" + r + ";" + g + ";" + b + "m";
    }

    // Combine multiple ANSI codes
    public static String generate(int... codes) {
        if (codes.length == 0) return RESET;

        StringBuilder sb = new StringBuilder("\u001B[");
        for (int i = 0; i < codes.length; i++) {
            if (i > 0) sb.append(';');
            sb.append(codes[i]);
        }
        return sb.append('m').toString();
    }

    private ANSI(){}//no ANSI objects
}