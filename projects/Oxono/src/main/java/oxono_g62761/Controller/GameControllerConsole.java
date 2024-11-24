package oxono_g62761.Controller;

import oxono_g62761.Model.*;
import oxono_g62761.View.GameViewConsole;

import java.util.List;
import java.util.Scanner;

/**
 * This class manage an echange between the players,
 * It's the logic behind the turn of the players, the placement
 * and the indications of what is accepted and what is not
 */
public class GameControllerConsole {

    private final Game game;
    private final GameViewConsole view;
    private boolean win = false;
    public GameControllerConsole(Game game, GameViewConsole view) {
        this.game = game;
        this.view = view;
    }

    Scanner scan = new Scanner(System.in);


    public static int getValidInteger(Scanner scanner) {
        int validNumber = 0;
        boolean isValid = false;

        while (!isValid) {
            String input = scanner.nextLine(); // Lire toute la ligne
            try {
                validNumber = Integer.parseInt(input); // Tente de convertir en entier
                isValid = true; // Sort de la boucle si la conversion réussit
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid integer.");
            }
        }

        return validNumber;
    }
    public void play() {
        System.out.println("Welcome in Oxono");

        while (!win) {
            Player currentPlayer = game.getCurrentPlayer();
            Color colorCurrentPlayer = currentPlayer.getColor();
            System.out.println("It's the turn of the player: " + colorCurrentPlayer);
            view.displayBoard(game.getBoard());
            System.out.println("The player " + colorCurrentPlayer +
                    " can move the totem of his choice");
            Totem totem = null;
            while (totem == null) {
                System.out.println("Enter X if you want to move the totem X");
                System.out.println("And O if you want to move the other one");
                char charOfTheTotemToMove = scan.nextLine().toUpperCase().charAt(0);

                if (charOfTheTotemToMove == 'X') {
                    totem = game.getTotemX();
                } else if (charOfTheTotemToMove == 'O') {
                    totem = game.getTotemO();
                } else {
                    System.out.println("Invalid input. Please enter X or O.");
                }
            }
            boolean ok = false;
            while (!ok) {
                System.out.println("Perfect, now choose your X position");
                int x = getValidInteger(scan) -1;
                System.out.println("Nice, to finish, choose your Y position");
                int y = getValidInteger(scan) -1;

                Position pos = new Position(x, y);

                try {
                    // Vérification de la validité de la position
                    if (!game.getBoard().isPosOut(pos)) {
                        // Si la position est valide, on vérifie si le mouvement est valide
                        if (game.getBoard().isValidMove(pos, totem)) {
                            game.moveTotem(pos, totem);
                            ok = true; // Sort de la boucle si tout est ok
                        } else {
                            System.out.println("The position is invalid for the totem. Please choose a valid position.");
                        }
                    } else {
                        System.out.println("The position is out of bounds. Please choose a valid position between 0 and 5 for both X and Y.");
                    }
                } catch (IllegalArgumentException e) {
                    // Si une exception se produit (par exemple, si moveTotem échoue), on redemande les coordonnées
                    System.out.println("Error: " + e.getMessage());
                }
            }

            // Afficher l'état du jeu après avoir déplacé le totem
            view.displayBoard(game.getBoard());


            System.out.println("Perfect, the totem moved");
            System.out.println("Now insert a token around the totem you just moved.");

            boolean okToken = false;
            while (!okToken) {
                System.out.println("Choose your X position for the token");
                int xToken = getValidInteger(scan) -1;
                System.out.println("Perfect, now the Y position for the token");
                int yToken = getValidInteger(scan) -1;

                Position posToken = new Position(xToken, yToken);

                // Vérifie si la position est dans les limites du plateau
                if (xToken >= 0 && xToken < game.getBoard().getGrid().length && yToken >= 0 && yToken < game.getBoard().getGrid()[0].length) {
                    // Vérifie qu'il y a un totem autour
                    if (!game.getBoard().isTotemAround(posToken)) {
                        System.out.println("Error: There's no totem around this position.");
                        continue; // Redemander la position
                    }

                    // Cherche le jeton disponible pour le joueur
                    List<Token> tokens;
                    if (colorCurrentPlayer == Color.PINK) {
                        tokens = currentPlayer.getNbTokenPink();
                    } else {
                        tokens = currentPlayer.getNbTokenBlack();
                    }

                    // Trouve le jeton correspondant au symbole du totem
                    Token token = null;
                    for (Token t : tokens) {
                        if (t.getSymbol().equals(totem.getSymbol())) {
                            token = t;
                            break; // Arrête la boucle une fois le jeton trouvé
                        }
                    }

                    // Si aucun jeton n'est trouvé, on redemande
                    if (token == null) {
                        System.out.println("No tokens available for the symbol " + totem.getSymbol());
                        continue; // Redemander les coordonnées
                    }

                    // Essaie d'insérer le jeton
                    try {
                        game.insertToken(posToken, token);
                        int nbTokenX = 0;
                        int nbTokenO = 0;
                        for (Token t : currentPlayer.getNbTokenPink()){
                            if (t.getSymbol() == Symbol.X){
                                nbTokenX++;
                            }else {
                                nbTokenO++;
                            }
                        }
                        System.out.println("Player " + colorCurrentPlayer +" you have " + nbTokenX + " tokens X ");
                        System.out.println("And "+ nbTokenO+" token O left");

                        Thread.sleep(1000);

                        // Si le jeton a été inséré, on vérifie si le joueur a gagné
                        // Sort de la boucle pour continuer le jeu si tout est ok
                        if (game.won(posToken)) {
                            view.displayBoard(game.getBoard());
                            System.out.println("The player " + colorCurrentPlayer + " wins!");
                            win = true;
                        } else {
                            System.out.println("Your turn is over, now it's the next player's turn.");
                        }
                        okToken = true; // Sort de la boucle après la victoire
                    } catch (Exception e) {
                        System.out.println("An error occurred while inserting the token: " + e.getMessage());
                    }

                } else {
                    System.out.println("Error: The position is out of bounds. Please choose valid coordinates between 0 and 5 for both X and Y.");
                }
            }

        }
    }
}
