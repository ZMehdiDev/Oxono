package oxonoV2_g62761.model.core;

public class Token extends Pawn {
    private final Color colorPawn;

    public Token(Symbol symbol, String displayColor, Color colorPawn) {
        super(symbol, displayColor);
        this.colorPawn = colorPawn;
    }

    public Color getColorPawn() {
        return colorPawn;
    }
}
