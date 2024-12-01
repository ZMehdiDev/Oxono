package oxono_g62761.model.entities;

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

    // Méthode pour l'affichage
    public String getDisplayValue() {
        return color + symbol + ConsoleColors.RESET; // Formate avec couleur et symbole
    }


    @Override
    public String toString() {
        return color + symbol + ConsoleColors.RESET;
    }

}
