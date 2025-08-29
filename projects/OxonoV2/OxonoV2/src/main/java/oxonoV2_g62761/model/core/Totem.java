package oxonoV2_g62761.model.core;

public class Totem extends Pawn {
    private Position position;

    public Totem(Symbol symbol, String color, Position position) {
        super(symbol, color);
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }
}
