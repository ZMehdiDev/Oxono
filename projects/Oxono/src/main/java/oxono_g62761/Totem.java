package oxono_g62761;

public class Totem extends Pawn{

    //Constructeur
    public Totem(Symbol symbol) {
        super(symbol);
    }

    // Méthode pour savoir si le totem a le symbole X
    public boolean isSymbolX() {
        return getSymbol() == Symbol.X;
    }

    // Méthode pour savoir si le totem a le symbole Y
    public boolean isSymbolY() {
        return getSymbol() == Symbol.O;  // Symbol Y n'existe pas, j'imagine que tu veux dire "O"
    }


}
