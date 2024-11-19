package oxono_g62761;

public class Pawn {

    //Attributs
    private Symbol symbol;

    //Constructeur
    public Pawn(Symbol symbol) {
        this.symbol = symbol;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return "Pawn{" +
                "symbol=" + symbol +
                '}';
    }
}
