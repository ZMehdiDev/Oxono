package oxono_g62761;

public class Token extends Pawn{

    //Attributs
    private Color color;


    //Constructeur
    public Token(Symbol symbol, Color color) {
        super(symbol);
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
