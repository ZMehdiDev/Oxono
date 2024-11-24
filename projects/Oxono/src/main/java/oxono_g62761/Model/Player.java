package oxono_g62761.Model;

import java.util.ArrayList;
import java.util.List;

public class Player {

    //Attributs
    //---------

    private final Color color;
    private final List<Token> nbTokenPink;
    private final List<Token> nbTokenBlack;

    //Constructeur
    //------------
    public Player(Color color) {
        this.color = color;
        this.nbTokenPink = new ArrayList<>();
        this.nbTokenBlack = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            nbTokenPink.add(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK));
            nbTokenPink.add(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK));
            nbTokenBlack.add(new Token(Symbol.X, ConsoleColors.WHITE, Color.BLACK));
            nbTokenBlack.add(new Token(Symbol.O, ConsoleColors.WHITE, Color.BLACK));
        }
    }

    public List<Token> getNbTokenPink() {
        return nbTokenPink;
    }

    public List<Token> getNbTokenBlack() {
        return nbTokenBlack;
    }

    public Color getColor() {
        return color;
    }

    //Méthodes
    //--------
    public void decreasePink(Token token) {
        for (int i = 0; i < nbTokenPink.size(); i++) {
            if (nbTokenPink.get(i).getSymbol() == token.getSymbol()) {
                nbTokenPink.remove(i); // Supprime le premier jeton correspondant
                return;
            }
        }
    }

    public void decreaseBlack(Token token) {
        for (int i = 0; i < nbTokenBlack.size(); i++) {
            if (nbTokenBlack.get(i).getSymbol() == token.getSymbol()) {
                nbTokenBlack.remove(i); // Supprime le premier jeton correspondant
                return;
            }
        }
    }

}