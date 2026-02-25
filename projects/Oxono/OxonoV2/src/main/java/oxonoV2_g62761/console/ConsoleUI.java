package oxonoV2_g62761.console;

import oxonoV2_g62761.model.api.UndoToken;
import oxonoV2_g62761.model.core.*;
import oxonoV2_g62761.model.facade.OxonoGame;
import oxonoV2_g62761.model.ia.StrategyLevel;

import java.util.*;
import java.util.stream.Collectors;

public class ConsoleUI {
    private final OxonoGame game;
    private final Scanner scanner = new Scanner(System.in);
    /** Niveau IA côté UI (null = 1v1 ou défaut RANDOM si IA joue) */
    private final StrategyLevel aiModeOrNull;
    private final Random rng = new Random();

    /** Compatible avec ton ConsoleMain actuel (ne passe pas le niveau) */
    public ConsoleUI(OxonoGame game) {
        this(game, null);
    }

    /** Version conseillée si tu passes le niveau depuis ConsoleMain */
    public ConsoleUI(OxonoGame game, StrategyLevel aiMode) {
        this.game = Objects.requireNonNull(game);
        this.aiModeOrNull = aiMode; // peut être null
    }

    public void run() {
        System.out.println("Bienvenue dans OXONO !");
        while (!game.isGameOver()) {
            printBoard();
            System.out.println("\nJoueur: " + game.getCurrentPlayerColor());
            System.out.println("Jetons restants :");
            for (Symbol symbol : Symbol.values()) {
                long count = game.getCurrentPlayerTokenCounts().getOrDefault(symbol, 0L);
                System.out.println("  " + symbol + " : " + count);
            }

            if (game.isCurrentPlayerAI()) {
                playAITurn(); // choisit LEVEL1 ou RANDOM selon aiModeOrNull
            } else {
                playHumanTurn();
            }

            // === Fin de tour / fin de partie
            if (game.isVictory()) {
                printBoard();
                System.out.println("🎉 Victoire du joueur " + game.getCurrentPlayerColor() + " !");
                return;
            }
            if (game.isDraw()) {
                printBoard();
                System.out.println("🤝 Match nul !");
                return;
            }
            game.nextTurn();
        }
    }

    /* ===================== IA ===================== */

    private void playAITurn() {
        StrategyLevel mode = (aiModeOrNull != null) ? aiModeOrNull : StrategyLevel.RANDOM;

        switch (mode) {
            case LEVEL1 -> aiPlayWinningElseRandom();
            case RANDOM -> aiPlayRandom();
        }
    }

    /**
     * Mode IA "coup gagnant" : tente d'abord de trouver (X OU O) un move+place gagnant
     * via simulation (moveTotem → getValidTokenPlacements → placeToken → test isVictory → rollback si pas gagnant).
     * Sinon, tombe en RANDOM simple.
     */
    private void aiPlayWinningElseRandom() {
        // Essaye les deux symboles dans un ordre aléatoire pour varier
        Symbol first  = (rng.nextBoolean() ? Symbol.X : Symbol.O);
        Symbol second = (first == Symbol.X) ? Symbol.O : Symbol.X;
        Symbol[] order = { first, second };

        for (Symbol sym : order) {
            if (!game.currentPlayerHasToken(sym)) continue;

            List<Position> moves = game.getValidTotemMoves(sym);
            for (Position to : moves) {
                UndoToken moveTok;
                try {
                    moveTok = game.moveTotem(sym, to); // passe en NEED_PLACE
                } catch (RuntimeException ex) {
                    continue; // move invalide finalement
                }

                boolean foundWin = false;
                List<Position> places = game.getValidTokenPlacements();
                for (Position p : places) {
                    Token placed = null;
                    try {
                        placed = game.placeToken(p);
                        if (game.isVictory()) {
                            // On garde l’état gagnant; on ne rollback pas
                            System.out.println("(IA " + game.getCurrentPlayerColor() + ") joue " + sym + " -> " + to + " puis place en " + p + " (coup gagnant)");
                            return;
                        }
                    } catch (RuntimeException ex) {
                        // placement invalide → ignore
                    } finally {
                        // Si pas gagnant, rollback du placement pour continuer la recherche
                        if (!game.isVictory() && placed != null) {
                            try { game.removeToken(p, placed); } catch (Exception ignore) {}
                        }
                    }
                }

                // Pas de coup gagnant avec ce move → rollback du move d’essai
                try { game.undoMoveTotem(moveTok); } catch (Exception ignore) {}
            }
        }

        // Aucun coup gagnant trouvé → random
        aiPlayRandom();
    }

    /**
     * Mode IA Random : choisit (X ou O) valide, un déplacement valide, puis un placement valide
     * en se basant sur getFreeAdjacent() (si vide ⇒ enclavé ⇒ anywhere libre).
     * Ne simule pas, joue directement.
     */
    private void aiPlayRandom() {
        // Symbols jouables (au moins un token restant et au moins un move possible)
        List<Symbol> symbols = Arrays.stream(Symbol.values())
                .filter(game::currentPlayerHasToken)
                .filter(sym -> !game.getValidTotemMoves(sym).isEmpty())
                .toList();

        if (symbols.isEmpty()) {
            System.out.println("⚠️ IA " + game.getCurrentPlayerColor() + " n'a aucun déplacement possible.");
            return;
        }

        Symbol sym = symbols.get(rng.nextInt(symbols.size()));
        List<Position> moves = game.getValidTotemMoves(sym);
        Position to = moves.get(rng.nextInt(moves.size()));

        // Déterminer les placements potentiels SANS déplacer préalablement :
        List<Position> placements = game.getFreeAdjacent(to);
        if (placements.isEmpty()) {
            placements = listAllFreePositions();
        }
        if (placements.isEmpty()) {
            // Rare : move-only si plateau plein autour et partout
            try {
                game.moveTotem(sym, to);
                System.out.println("(IA " + game.getCurrentPlayerColor() + ") déplace seulement " + sym + " -> " + to);
            } catch (RuntimeException ex) {
                System.out.println("⚠️ IA: move-only impossible in fine: " + ex.getMessage());
            }
            return;
        }

        Position p = placements.get(rng.nextInt(placements.size()));

        try {
            game.moveTotem(sym, to);
            game.placeToken(p);
            System.out.println("(IA " + game.getCurrentPlayerColor() + ") joue " + sym + " -> " + to + " puis place en " + p);
        } catch (RuntimeException ex) {
            System.out.println("⚠️ IA: coup random devenu invalide: " + ex.getMessage());
        }
    }

    private List<Position> listAllFreePositions() {
        int n = game.getBoardSize();
        List<Position> all = new ArrayList<>(n * n);
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            Position p = new Position(r, c);
            if (game.isFree(p)) all.add(p);
        }
        return all;
    }

    /* ===================== Humain ===================== */

    private void playHumanTurn() {
        // === Choix du totem
        Symbol symbol = null;
        while (symbol == null) {
            System.out.print("Choisir le totem à déplacer (X ou O): ");
            Symbol s = readSymbol();
            if (!game.currentPlayerHasToken(s)) {
                System.out.println("❌ Vous n'avez plus de jeton " + s + ".");
                continue;
            }
            if (game.getValidTotemMoves(s).isEmpty()) {
                System.out.println("❌ Aucun déplacement possible pour le totem " + s + ".");
                continue;
            }
            symbol = s;
        }

        // === Déplacement
        boolean moved = false;
        while (!moved) {
            System.out.print("Déplacer le totem " + symbol + " vers (x y) : ");
            Position target = readPosition();
            try {
                game.moveTotem(symbol, target);
                moved = true;
            } catch (Exception e) {
                System.out.println("❌ " + e.getMessage());
            }
        }

        // === Placement
        boolean placed = false;
        while (!placed) {
            System.out.print("Placer un jeton (" + symbol + ") à (x y) : ");
            Position pos = readPosition();
            try {
                game.placeToken(pos);
                placed = true;
            } catch (Exception e) {
                System.out.println("❌ " + e.getMessage());
            }
        }
    }

    /* ===================== Affichage / Entrées ===================== */

    private void printBoard() {
        int size = game.getBoardSize();

        // En-tête colonnes
        System.out.print("    ");
        for (int col = 1; col <= size; col++) {
            System.out.printf(" %2d ", col);
        }
        System.out.println();

        // Ligne top
        System.out.print("   +");
        for (int col = 0; col < size; col++) {
            System.out.print("---");
            if (col < size - 1) System.out.print("+");
        }
        System.out.println("+");

        for (int row = 0; row < size; row++) {
            System.out.printf(" %2d|", row + 1);

            for (int col = 0; col < size; col++) {
                Position pos = new Position(row, col);
                String cell = " ";

                if (game.getTotemPosition(Symbol.X).equals(pos)) {
                    cell = ConsoleColors.CYAN + "X" + ConsoleColors.RESET;
                } else if (game.getTotemPosition(Symbol.O).equals(pos)) {
                    cell = ConsoleColors.CYAN + "O" + ConsoleColors.RESET;
                } else {
                    Token token = game.getTokenAt(pos);
                    if (token != null) {
                        String color = token.getColorPawn() == Color.PINK ? ConsoleColors.PURPLE : ConsoleColors.WHITE;
                        cell = color + token.getSymbol() + ConsoleColors.RESET;
                    }
                }

                System.out.printf(" %s ", cell);
                System.out.print("|");
            }
            System.out.println();

            if (row < size - 1) {
                System.out.print("   +");
                for (int col = 0; col < size; col++) {
                    System.out.print("---");
                    if (col < size - 1) System.out.print("+");
                }
                System.out.println("+");
            }
        }

        // Ligne bottom
        System.out.print("   +");
        for (int col = 0; col < size; col++) {
            System.out.print("---");
            if (col < size - 1) System.out.print("+");
        }
        System.out.println("+");
    }

    private Position readPosition() {
        int x = scanner.nextInt();
        int y = scanner.nextInt();
        scanner.nextLine(); // flush newline
        return new Position(x - 1, y - 1); // utilisateur saisit 1..N
    }

    private Symbol readSymbol() {
        while (true) {
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("X")) return Symbol.X;
            if (input.equals("O")) return Symbol.O;
            System.out.print("Entrée invalide. Choisir X ou O : ");
        }
    }
}
