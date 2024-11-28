package oxono_g62761.Model;

import oxono_g62761.Model.Command.Command;
import oxono_g62761.Model.Command.CommandMgr;
import oxono_g62761.Model.Command.MoveCmd;

import java.util.List;
import java.util.Scanner;

public class GamePlaying {

    //Attributes====================================================
    private final Board board;
    private final Scanner scan = new Scanner(System.in);
    private final CommandMgr commandMgr;
    //==============================================================
    //Constructor===================================================
    public GamePlaying(Board board, CommandMgr commandMgr) {
        this.board = board;
        this.commandMgr = commandMgr;
    }
    //==============================================================
    //Methods=======================================================
    /**
     * Manages the main logic of the Oxono game.
     * This method handles a player's turn, allowing them to:
     * Select a totem (X or O) to move.
     * Move the chosen totem to a valid position on the board.
     * Place a token around the moved totem.
     * Check for win conditions after each action.
     * The method handles user input, validates the actions, and ensures the game progresses correctly.
     * It alternates between two players, prompting for their moves until a player wins or the game ends.
     *
     */
    public boolean play(Player player){

        Color colorCurrentPlayer = player.getColor();
        System.out.println("It's the turn of the player: " + colorCurrentPlayer);
        System.out.println("The player " + colorCurrentPlayer +
                " can move the totem of his choice");
        Totem totem = null;
        while (totem == null) {
            System.out.println("Enter X if you want to move the totem X");
            System.out.println("And O if you want to move the other one");
            char charOfTheTotemToMove = scan.nextLine().toUpperCase().charAt(0);

            try {
                totem = board.getTotemBySymbol(charOfTheTotemToMove); // Récupère directement le totem
                Position pos = board.whereIsTotem(totem); // Optionnel : pour afficher la position
                System.out.println("Totem " + charOfTheTotemToMove + " is currently at: " + pos);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        Position oldPos = board.whereIsTotem(totem);
        int x = 0;
        int y = 0;
        boolean ok = false;
        while (!ok) {
            System.out.println("Perfect, now choose your X position");
            x = Board.getValidInteger(scan) - 1;
            System.out.println("Nice, to finish, choose your Y position");
            y = Board.getValidInteger(scan) - 1;

            Position pos = new Position(x, y);

            try {
                // Vérification de la validité de la position
                if (!board.isPosOut(pos)) {
                    // Si la position est valide, on vérifie si le mouvement est valide
                    if (board.isValidMove(pos, totem)) {
                        board.moveTotem(totem, pos);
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

    
        System.out.println("If you want to undo your previous move enter undo");
        System.out.println("And if you want to redo the old one enter redo");
        System.out.println("Else if just press enter");
        
        String choice = scan.nextLine();
        if (choice.equals("undo")){
            Command command = new MoveCmd(board,new Position(x, y), board.whereIsTotem(totem),totem );
        }


        System.out.println("Perfect, the totem moved");
        System.out.println("Now insert a token around the totem you just moved.");

        boolean okToken = false;
        while (!okToken) {
            try {
                System.out.println("Choose your X position for the token");
                int xToken = Board.getValidInteger(scan) - 1;
                System.out.println("Perfect, now the Y position for the token");
                int yToken = Board.getValidInteger(scan) - 1;

                Position posToken = new Position(xToken, yToken);

                // Vérifie si la position est hors des limites du plateau
                if (board.isPosOut(posToken)) {
                    System.out.println("Error: The position is out of bounds. Please choose valid coordinates between 0 and 5 for both X and Y.");
                    continue; // Revenir au début de la boucle pour redemander la position
                }

                // Vérifie s'il y a un totem autour
                if (board.isTotemAround(posToken)) {
                    System.out.println("Error: There's no totem around this position. Please choose a valid position near a totem.");
                    continue; // Revenir au début de la boucle pour redemander la position
                }

              List<Token> tokens = board.getCurrentPlayer().getNbTokens();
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
                    continue; // Revenir au début de la boucle pour redemander les coordonnées
                }

                // Essaie d'insérer le jeton
                board.insertToken(token, posToken);

                // Compte les jetons restants
                int nbTokenX = 0;
                int nbTokenO = 0;
                for (Token t : tokens) {
                    if (t.getSymbol() == Symbol.X) {
                        nbTokenX++;
                    } else if (t.getSymbol() == Symbol.O){
                        nbTokenO++;
                    }
                }
                System.out.println("Player " + colorCurrentPlayer + " you have " + nbTokenX + " tokens X ");
                System.out.println("And " + nbTokenO + " token O left");

                // Vérifie si le joueur a gagné
                if (board.won(posToken)) {
                    System.out.println("The player " + colorCurrentPlayer + " wins!");
                    return true;
                } else {
                    System.out.println("Your turn is over, now it's the next player's turn.");
                }
                okToken = true; // Sort de la boucle après une insertion réussie
            } catch (IllegalArgumentException e) {
                System.out.println("An error occurred while inserting the token: " + e.getMessage());
                // Revenir au début de la boucle pour permettre à l'utilisateur de ressaisir une position
            }
        }
        return false;
    }


    public void undo(){
        commandMgr.undo();
    }

    public void redo(){
        commandMgr.redo();
    }

}
