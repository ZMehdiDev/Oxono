package oxono_g62761.Model;

import java.util.ArrayList;
import java.util.List;

public class Player {

    // Attributs
    // ---------
    private final Color color;
    private final List<Token> nbTokens;

    // Constructeur
    // ------------
    public Player(Color color) {
        this.color = color;
        this.nbTokens = new ArrayList<>();

        // Initialisation des jetons en fonction de la couleur du joueur
        if (color == Color.PINK) {
            for (int i = 0; i < 8; i++) {
                nbTokens.add(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK));
                nbTokens.add(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK));
            }
        } else if (color == Color.BLACK) {
            for (int i = 0; i < 8; i++) {
                nbTokens.add(new Token(Symbol.X, ConsoleColors.WHITE, Color.BLACK));
                nbTokens.add(new Token(Symbol.O, ConsoleColors.WHITE, Color.BLACK));
            }
        }
    }

    // Getter pour les jetons du joueur
    public List<Token> getNbTokens() {
        return nbTokens;
    }

    public Color getColor() {
        return color;
    }

    // Méthode pour diminuer le nombre de jetons
    public void decreaseToken(Token token) {
        for (int i = 0; i < nbTokens.size(); i++) {
            if (nbTokens.get(i).getSymbol().equals(token.getSymbol())) {
                nbTokens.remove(i); // Supprime le premier jeton correspondant
                return;
            }
        }
    }
}
