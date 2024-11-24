package oxono_g62761.Model;

public class Pawn {

    //Attributes
    private Symbol symbol;
    private final String color;

    //Constructor
    public Pawn(Symbol symbol, String color) {
        this.symbol = symbol;
        this.color = color;
    }

    //Methods
    public Symbol getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return color + symbol + ConsoleColors.RESET;
    }

}
