//package oxono_g62761.model;
//
//import oxono_g62761.model.command.CommandMgr;
//import oxono_g62761.model.command.MoveCmd;
//import oxono_g62761.model.entities.*;
//
//import java.util.List;
//import java.util.Scanner;
//import java.util.Stack;
//
//public class GamePlaying {
//
//    //Attributes====================================================
//    private final Board board;
//    private final Scanner scan = new Scanner(System.in);
//    private final CommandMgr commandMgr = new CommandMgr(new Stack<>(), new Stack<>());
//    private boolean lastActionWasUndo = false;
//
//    //==============================================================
//    //Constructor===================================================
//    public GamePlaying(Board board) {
//        this.board = board;
//    }
//    //==============================================================
//    //Methods=======================================================
//    /**
//     * Manages the main logic of the Oxono game.
//     * This method handles a player's turn, allowing them to:
//     * Select a totem (X or O) to move.
//     * Move the chosen totem to a valid position on the board.
//     * Place a token around the moved totem.
//     * Check for win conditions after each action.
//     * The method handles user input, validates the actions, and ensures the game progresses correctly.
//     * It alternates between two players, prompting for their moves until a player wins or the game ends.
//     *
//     */
//    public boolean play(Player player) {
//
//        Color colorCurrentPlayer = player.getColor();
//        System.out.println("It's the turn of the player: " + colorCurrentPlayer);
//        boolean turnCompleted = false;
//
//        Totem totem = null;
//        char charOfTheTotemToMove = ' ';
//        MoveCmd lastMoveCmd = null;
//        boolean redoIsOk = false;
//
//        while (!turnCompleted) {
//            while (totem == null && !redoIsOk) {
//                System.out.println("Enter X if you want to move the totem X");
//                System.out.println("And O if you want to move the totem O");
//                if (lastActionWasUndo) {
//                    System.out.println("If you want to redo the last undone move, enter 'redo'");
//                }
//                String userInput = scan.nextLine().toUpperCase();
//
//                if (userInput.equals("REDO") && lastActionWasUndo) {
//                    try {
//                        commandMgr.redo();
//                        redoIsOk = true;
//                        turnCompleted = true;
//                    } catch (Exception e) {
//                        System.out.println("The redo stack is empty");
//                    }
//                } else if (userInput.equals("X") || userInput.equals("O")) {
//                    charOfTheTotemToMove = userInput.charAt(0);
//                    try {
//                        totem = board.getTotemBySymbol(charOfTheTotemToMove);
//                        Position currentPos = board.whereIsTotem(totem);
//                        System.out.println("Totem " + charOfTheTotemToMove + " is currently at: " + currentPos);
//                        lastActionWasUndo = false;
//                    } catch (IllegalArgumentException e) {
//                        System.out.println(e.getMessage());
//                    }
//                } else {
//                    System.out.println("Invalid input. Please enter 'X', 'O', or 'redo'");
//                }
//            }
//
//            // Choix de la position cible
//            Position targetPos = getUserPosition();
//            try {
//                if (board.isValidMove(targetPos, totem)) {
//                    lastMoveCmd = new MoveCmd(board, board.whereIsTotem(totem), targetPos, charOfTheTotemToMove);
//                    commandMgr.Do(lastMoveCmd);
//                    System.out.println("If you want to undo your previous move, enter 'undo'. Else, press enter to continue.");
//                    String choice = scan.nextLine().toLowerCase();
//                    if (choice.equals("undo")) {
//                        commandMgr.undo();
//                        System.out.println("Move undone. Please choose which totem you want to move again.");
//                        lastActionWasUndo = true;
//                        return false;
//                    } else {
//                        turnCompleted = true;
//                    }
//                } else {
//                    System.out.println("The position is invalid for the totem. Please choose a valid position.");
//                }
//            } catch (IllegalArgumentException e) {
//                System.out.println("Error: " + e.getMessage());
//            }
//        }
//
//        System.out.println("Perfect, the totem moved");
//        System.out.println("Now insert a token around the totem you just moved.");
//        boolean tokenInserted = false;
//
//        while (!tokenInserted) {
//            try {
//                System.out.println("Choose your X position for the token");
//                int xToken = Board.getValidInteger(scan) - 1;
//                System.out.println("Perfect, now the Y position for the token");
//                int yToken = Board.getValidInteger(scan) - 1;
//
//                Position posToken = new Position(xToken, yToken);
//
//                // Vérifie si la position est hors des limites du plateau
//                if (board.isPosOut(posToken)) {
//                    System.out.println("Error: The position is out of bounds. Please choose valid coordinates between 0 and 5 for both X and Y.");
//                    continue; // Revenir au début de la boucle pour redemander la position
//                }
//
//                // Vérifie s'il y a un totem autour
//                if (board.isTotemAround(posToken)) {
//                    System.out.println("Error: There's no totem around this position. Please choose a valid position near a totem.");
//                    continue; // Revenir au début de la boucle pour redemander la position
//                }
//
//                List<Token> tokens = board.getCurrentPlayer().getNbTokens();
//                // Trouve le jeton correspondant au symbole du totem
//                Token token = null;
//                for (Token t : tokens) {
//                    if (t.getSymbol().equals(totem.getSymbol())) {
//                        token = t;
//                        break; // Arrête la boucle une fois le jeton trouvé
//                    }
//                }
//
//                // Si aucun jeton n'est trouvé, on redemande
//                if (token == null) {
//                    System.out.println("No tokens available for the symbol " + totem.getSymbol());
//                    continue; // Revenir au début de la boucle pour redemander les coordonnées
//                }
//
//                // Essaie d'insérer le jeton
//                board.insertToken(token, posToken);
//
//                // Compte les jetons restants
//                int nbTokenX = 0;
//                int nbTokenO = 0;
//                for (Token t : tokens) {
//                    if (t.getSymbol() == Symbol.X) {
//                        nbTokenX++;
//                    } else if (t.getSymbol() == Symbol.O){
//                        nbTokenO++;
//                    }
//                }
//                System.out.println("Player " + colorCurrentPlayer + " you have " + nbTokenX + " tokens X ");
//                System.out.println("And " + nbTokenO + " token O left");
//
//                // Vérifie si le joueur a gagné
//                if (board.won(posToken)) {
//                    System.out.println("The player " + colorCurrentPlayer + " wins!");
//                    return true;
//                } else {
//                    System.out.println("Your turn is over, now it's the next player's turn.");
//                }
//                tokenInserted = true; // Sort de la boucle après une insertion réussie
//            } catch (IllegalArgumentException e) {
//                System.out.println("An error occurred while inserting the token: " + e.getMessage());
//                // Revenir au début de la boucle pour permettre à l'utilisateur de ressaisir une position
//            }
//        }
//        return false;
//    }
//
//    private Position getUserPosition() {
//        System.out.println("Perfect, now choose your target position for the totem");
//        System.out.println("Enter X:");
//        int x = Board.getValidInteger(scan) - 1;
//        System.out.println("Enter Y:");
//        int y = Board.getValidInteger(scan) - 1;
//        return new Position(x, y);
//    }
//
//}
