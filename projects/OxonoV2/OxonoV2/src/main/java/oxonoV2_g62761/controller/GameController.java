package oxonoV2_g62761.controller;

import javafx.scene.layout.StackPane;
import oxonoV2_g62761.command.CommandManager;
import oxonoV2_g62761.command.MoveTotemCommand;
import oxonoV2_g62761.command.PlaceTokenCommand;
import oxonoV2_g62761.model.core.*;
import oxonoV2_g62761.model.facade.OxonoGame;
import oxonoV2_g62761.model.ia.StrategyLevel;
import oxonoV2_g62761.view.*;
import oxonoV2_g62761.command.TurnCommand;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Map;

/**
 * Main JavaFX controller for an Oxono match.
 *
 * What it does (high-level):
 * - Listens to the model (OxonoGame) via PropertyChangeListener and refreshes the UI accordingly.
 * - Drives the turn flow with a simple state machine: SELECT_TOTEM → MOVE_TOTEM → PLACE_TOKEN.
 * - Wires board clicks to game actions and shows highlights for valid moves/placements.
 * - Orchestrates Undo/Redo using the Command pattern
 *   (MoveTotemCommand, PlaceTokenCommand, TurnCommand, CommandManager).
 * - Handles AI turns (random or level1 “don’t miss a winning move”) and keeps the UI responsive.
 * - Manages end-of-game, resign, and small UX niceties (logs, popups, disabled buttons, etc.).
 *
 * Key ideas:
 * - The controller never bypasses the facade rules: it asks the game what’s valid, then executes commands.
 * - One full turn (move + place) is committed as a single TurnCommand to keep history clean.
 * - AI tries a quick win first (LEVEL1), otherwise plays a legal random turn; simulations are rolled back safely.
 * - View updates are centralized (redrawBoard, updateInfoView) and triggered by model notifications.
 *
 * Construction:
 * - Instantiated with the view and initial settings (board size, mode, AI level).
 * - Subscribes to model events, prepares controls, hooks cell listeners, draws initial totems,
 *   and immediately plays if the AI starts.
 *
 * Lifecycle:
 * - Call {@code dispose()} when leaving the scene to detach listeners and clear command history.
 */
public class GameController implements PropertyChangeListener {


    //============ ATTRIBUTES ============
    private final GameView view;
    private final OxonoGame game;
    private Symbol   selectedSymbol   = null;
    private Position selectedTotemPos = null;
    private final StrategyLevel aiLevel;
    private boolean aborted = false;     // ← nouveau
    private final CommandManager commandManager = new CommandManager();
    private MoveTotemCommand pendingMoveCmd;   // stocke le move jusqu’à la fin du tour

    //============ UI PHASES ============
    private enum Phase { SELECT_TOTEM, MOVE_TOTEM, PLACE_TOKEN }
    private Phase phase = Phase.SELECT_TOTEM;



    //============ CONSTRUCTOR ============
    public GameController(GameView view, int boardSize, String mode, String iaLevel) {
        this.view = view;
        this.game = new OxonoGame(boardSize, mode, iaLevel);
        this.aiLevel = "level1".equalsIgnoreCase(iaLevel) ? StrategyLevel.LEVEL1 : StrategyLevel.RANDOM;

        game.addPropertyChangeListener(this);

        updateInfoView();
        log("=== Début : " + game.getCurrentPlayerColor());

        setupControls();
        addCellClickListeners();
        drawInitialTotems();

        maybePlayAITurn();   // si l’IA commence
    }

    //============ OBSERVER ============

    /**
     * Reacts to changes notified by the game model (observer pattern).
     *
     * Depending on the type of event received:
     * - TOTEM_MOVED, TOKEN_PLACED, TOKEN_REMOVED → refreshes the board display.
     * - TURN_CHANGED → updates the info panel (player, tokens left, etc.).
     * - GAME_OVER → refreshes the board and updates the info panel to show the result.
     *
     * Also logs the event name to the console for debugging.
     *
     * @param evt the property change event triggered by the model
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        System.out.println("[CTRL] reçu " + evt.getPropertyName());

        switch (evt.getPropertyName()) {
            case OxonoGame.PROP_TOTEM_MOVED,
                    OxonoGame.PROP_TOKEN_PLACED,
                    OxonoGame.PROP_TOKEN_REMOVED -> redrawBoard();

            case OxonoGame.PROP_TURN_CHANGED -> updateInfoView();

            case OxonoGame.PROP_GAME_OVER -> {
                redrawBoard();
                updateInfoView();
            }
        }
    }
    public void dispose() {
        game.removePropertyChangeListener(this);   // stoppe les notifications
        // vide la pile de commandes au cas où
        commandManager.clear();
    }

    //============ INIT ============
    private void drawInitialTotems(){
        Position px=game.getTotemPosition(Symbol.X);
        Position po=game.getTotemPosition(Symbol.O);
        view.boardView.updateCell(px.x(),px.y(),"X",null,true);
        view.boardView.updateCell(po.x(),po.y(),"O",null,true);
    }

    //============ BUTTONS ============
    private void setupControls() {
        view.controlView.undoButton.setOnAction(e -> undoAction());
        view.controlView.redoButton.setOnAction(e -> redoAction());

        /* retour menu */
        view.controlView.menuButton.setOnAction(e -> {
            dispose();
            FXRouter.goToMenuView();
        });

        /* abandon – fige la partie mais ne change pas de scène */
        view.controlView.abandonButton.setOnAction(e -> {
            game.resignCurrentPlayer();
            aborted = true;
            String msg = "Le joueur " + game.getCurrentPlayerColor() + " a abandonné.";
            log("❌ " + msg);
            showPopup("Abandon", msg);
        });
    }

    //============ LOGS/POP UPS ============
    private void log(String s) { view.logView.addLine(s); System.out.println(s); }
    private void showPopup(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(title);
        alert.initOwner(view.getScene().getWindow());
        alert.showAndWait();
    }


    //============ CELL MANAGEMENT ============
    /**
     * Attaches mouse click listeners to every cell of the board.
     *
     * For each cell (row, col):
     * - grabs the corresponding StackPane from the board view,
     * - binds a click handler that calls {@code onCellClicked(row, col)}.
     *
     * This way, any click on a cell is forwarded to the controller
     * with the correct coordinates.
     */
    private void addCellClickListeners() {
        int n = game.getBoardSize();
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                StackPane cell = view.boardView.getCellAt(r, c);
                int rr=r, cc=c;
                cell.setOnMouseClicked(e -> onCellClicked(rr,cc));
            }
    }
    private void onCellClicked(int row,int col) {
        if (game.isGameOver() || aborted){ log("❌ Partie terminée");return; }
        if (game.isCurrentPlayerAI()){ log("⛔ Attendez l’IA");return; }

        Position p = new Position(row,col);
        switch(phase){
            case SELECT_TOTEM -> handleSelectTotem(p);
            case MOVE_TOTEM   -> handleMoveTotem(p);
            case PLACE_TOKEN  -> handlePlaceToken(p);
        }
    }

    //============ TOTEM MANAGE ============
    private void handleSelectTotem(Position p){
        for(Symbol s:Symbol.values()){
            if(game.getTotemPosition(s).equals(p)){
                selectedSymbol=s; selectedTotemPos=p;
                view.boardView.clearHighlights();
                log("Totem "+s+" sélectionné");
                view.boardView.highlightCells(game.getValidTotemMoves(s));
                phase=Phase.MOVE_TOTEM; return;}

        }
        log("❌ Pas un totem");
    }

    private void handleMoveTotem(Position t){
        if (!game.canMoveTotem(selectedSymbol, t)) {  // ← inversion fixée
            log("❌ Déplacement invalide");
            return;
        }

        // Prépare la commande (sans l’exécuter)
        pendingMoveCmd = new MoveTotemCommand(game, selectedSymbol, t);
        pendingMoveCmd.execute();
        view.boardView.clearHighlights();
        view.boardView.highlightCells(game.getValidTokenPlacements());


        // Aperçu des placements SANS déplacer le modèle :
        var adj = game.getFreeAdjacent(t); // si vide ⇒ enclavé ⇒ anywhere libre
        if (adj.isEmpty()) {
            int n = game.getBoardSize();
            java.util.List<Position> libres = new java.util.ArrayList<>();
            for (int r=0;r<n;r++) for (int c=0;c<n;c++){
                Position p = new Position(r,c);
                if (game.isFree(p)) libres.add(p);
            }
            view.boardView.highlightCells(libres);
        } else {
            view.boardView.highlightCells(adj);
        }

        phase = Phase.PLACE_TOKEN;
        log("Totem " + selectedSymbol + " -> " + t + " (préparé)");
    }


    //============ TOKEN MANAGE ============
    private void handlePlaceToken(Position pos){
        if (!game.canPlaceToken(pos)) {                 // ✅ recheck
            log("❌ Placement invalide – cliquez une case surlignée");
            // On conserve ou rétablit les surbrillances :
            view.boardView.highlightCells(game.getValidTokenPlacements());
            return;
        }

        PlaceTokenCommand placeCmd = new PlaceTokenCommand(game, pos);
        TurnCommand turn = new TurnCommand(game, pendingMoveCmd, placeCmd);
        commandManager.executeCommand(turn);

        phase = Phase.SELECT_TOTEM;
        selectedSymbol = null; selectedTotemPos = null; pendingMoveCmd = null;
        finishTurn();
    }



    //============ TURN MANAGEMENT ============
    private void finishTurn(){
        if (game.isVictory()) {
            String msg = "🏆 Victoire du joueur " + game.getCurrentPlayerColor() + " !";
            log(msg);
            showPopup("Victoire", msg);
            view.controlView.abandonButton.setDisable(true);
            return;
        }
        if (game.isDraw()) {
            String msg = "🤝 Match nul.";
            log(msg);
            showPopup("Match nul", msg);
            return;
        }

        // Le tour est déjà passé par TurnCommand → on peut enchaîner IA si besoin
        maybePlayAITurn();
    }


    //============ IA PLAYS ============
    private void maybePlayAITurn() {
        if (aborted || !game.isCurrentPlayerAI() || game.isGameOver()) return;

        view.boardView.clearHighlights();
        log("🤖 IA " + game.getCurrentPlayerColor() + " réfléchit…");

        // ordre aléatoire des symboles pour varier
        Symbol s1 = (Math.random() < 0.5) ? Symbol.X : Symbol.O;
        Symbol s2 = (s1 == Symbol.X) ? Symbol.O : Symbol.X;
        Symbol[] order = { s1, s2 };

        // ============= IA LEVEL1 : chercher un coup gagnant d'abord ============
        if (aiLevel == StrategyLevel.LEVEL1) {
            for (Symbol sym : order) {
                var moves = game.getValidTotemMoves(sym);
                for (Position to : moves) {
                    // Essai : appliquer move, tester chaque placement, puis rollback
                    MoveTotemCommand tryMove = new MoveTotemCommand(game, sym, to);
                    try {
                        tryMove.execute(); // phase -> NEED_PLACE
                        var places = game.getValidTokenPlacements();
                        for (Position p : places) {
                            PlaceTokenCommand tryPlace = new PlaceTokenCommand(game, p);
                            tryPlace.execute();                 // place
                            boolean win = game.isVictory();
                            tryPlace.undo();                    // rollback place
                            tryMove.undo();                     // rollback move

                            if (win) {
                                // on rejoue vraiment le tour (une seule commande dans l'historique)
                                commandManager.executeCommand(
                                        new TurnCommand(game,
                                                new MoveTotemCommand(game, sym, to),
                                                new PlaceTokenCommand(game, p))
                                );
                                finishTurn();
                                return;
                            }
                        }
                        // Aucun placement gagnant avec ce move -> rollback si pas déjà fait
                        // (si places vide, on n'a pas encore annulé)
                        if (places.isEmpty()) tryMove.undo();
                    } catch (RuntimeException ex) {
                        // move d'essai impossible -> rien à annuler potentiellement
                        try { tryMove.undo(); } catch (Exception ignore) {}
                    }
                }
            }
            // Pas de coup gagnant trouvé -> on tombera sur le fallback "coup légal simple" ci-dessous
        }

        // ============= Fallback (RANDOM pur, ou LEVEL1 sans win) =============
        // On cherche le premier coup légal "move + place" sans aucune recherche de victoire.
        for (Symbol sym : order) {
            var moves = game.getValidTotemMoves(sym);
            if (moves.isEmpty()) continue;

            // mélange léger des moves pour éviter un comportement trop déterministe
            java.util.List<Position> shuffled = new java.util.ArrayList<>(moves);
            java.util.Collections.shuffle(shuffled);

            for (Position to : shuffled) {
                // On calcule des placements possibles SANS modifier le modèle :
                var adj = game.getFreeAdjacent(to);
                java.util.List<Position> places;
                if (adj.isEmpty()) {
                    // enclavé ==> n'importe quelle case libre
                    places = new java.util.ArrayList<>();
                    int n = game.getBoardSize();
                    for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
                        Position p = new Position(r, c);
                        if (game.isFree(p)) places.add(p);
                    }
                } else {
                    places = new java.util.ArrayList<>(adj);
                }
                if (places.isEmpty()) continue;

                java.util.Collections.shuffle(places); // random pur
                Position p = places.get(0);

                // Exécute VRAIMENT le tour (historisé)
                commandManager.executeCommand(
                        new TurnCommand(game,
                                new MoveTotemCommand(game, sym, to),
                                new PlaceTokenCommand(game, p))
                );
                finishTurn();
                return;
            }
        }

        // ============= Aucun coup jouable (X et O bloqués) =============
        log("🤝 Match nul – aucun totem ne peut se déplacer");
        showPopup("Match nul", "Plus aucun déplacement possible, partie nulle.");
    }



    //============ VIEW MANAGE ============
    private void updateInfoView(){
        view.infoView.setCurrentPlayer(game.getCurrentPlayerColor().toString());
        Symbol s=game.getLastMovedSymbol();
        view.infoView.setCurrentSymbol(s==null?"—":s.toString());
        Map<Symbol,Long> m=game.getCurrentPlayerTokenCounts();
        view.infoView.setTokensRemaining("X:"+m.getOrDefault(Symbol.X,0L)+", O:"+m.getOrDefault(Symbol.O,0L));
    }
    private void redrawBoard() {
        int n = game.getBoardSize();

        // 1) fond vide
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++)
                view.boardView.updateCell(r, c, null, null, false);

        // 2) tous les jetons
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                Token t = game.getTokenAt(new Position(r, c));
                if (t != null) {
                    view.boardView.updateCell(
                            r, c,
                            t.getSymbol().toString(),
                            t.getColorPawn().name().toLowerCase(),
                            false);
                }
            }

        // 3) totems
        for (Symbol s : Symbol.values()) {
            Position p = game.getTotemPosition(s);
            view.boardView.updateCell(p.x(), p.y(), s.toString(), null, true);
        }
    }

    //============ UNDO/REDO MANAGE ============
    private void undoAction() {
        int steps = isVsAI() ? 2 : 1;
        while (steps-- > 0 && commandManager.canUndo()) {
            commandManager.undo();
        }
    }

    private void redoAction() {
        int steps = isVsAI() ? 2 : 1;
        while (steps-- > 0 && commandManager.canRedo()) {
            commandManager.redo();
        }
    }

    private boolean isVsAI() {
        return game.isVsAI();
        }


}
