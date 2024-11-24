package oxono_g62761.Model;


public class Token extends Pawn {

    //Attributs
    private final Color color;

    //Constructeur
    public Token(Symbol symbol, String color, Color colorPawn) {
        super(symbol, color);
        this.color = colorPawn;
    }
}
