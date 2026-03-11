package ehacks._6.server.lib;

public class ColorPair {
    public String foreground;
    public String background;
    public String foregroundHexCode;
    public String backgroundHexCode;

    public ColorPair(String foreground, String background, String foregroundHexCode, String backgroundHexCode) {
        this.foreground = foreground;
        this.background = background;
        this.foregroundHexCode = foregroundHexCode;
        this.backgroundHexCode = backgroundHexCode;
    }
}
