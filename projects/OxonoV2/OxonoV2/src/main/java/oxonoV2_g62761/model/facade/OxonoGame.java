package oxonoV2_g62761.model.facade;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.UUID;
import oxonoV2_g62761.model.api.GamePort;
import oxonoV2_g62761.model.api.UndoToken;
import oxonoV2_g62761.model.core.*;
import oxonoV2_g62761.model.ia.StrategyFactory;
import oxonoV2_g62761.model.ia.StrategyLevel;
import java.beans.PropertyChangeSupport;
import java.beans.PropertyChangeListener;

import java.util.List;

/**
 * Facade between controller and game model.
 * Encapsulates Board + current Player.
 */
public class OxonoGame implements GamePort{

    //============ ATTRIBUTES ============
    private final Board board;
    private final Player playerPink;
    private final Player playerBlack;
    private Player currentPlayer;
    private boolean gameOver = false;
    private boolean victory = false;
    private Symbol lastTotemMovedSymbol = null;
    private Position lastPlacedTokenPos;
    private boolean gameStarted = false;
    private Color winner = null;
    private final UUID gameId = UUID.randomUUID();
    private long seqCounter = 0L;

    //============ PROPS (OBSERVER)============

    public static final String PROP_TOTEM_MOVED   = "totemMoved";
    public static final String PROP_TOKEN_PLACED  = "tokenPlaced";
    public static final String PROP_TOKEN_REMOVED = "tokenRemoved";
    public static final String PROP_TURN_CHANGED  = "turnChanged";
    public static final String PROP_GAME_OVER     = "gameOver";
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    public void addPropertyChangeListener(PropertyChangeListener l){ pcs.addPropertyChangeListener(l); }
    public void removePropertyChangeListener(PropertyChangeListener l){ pcs.removePropertyChangeListener(l); }

    //============ GAME PHASE ============
    private enum Phase { NEED_MOVE, NEED_PLACE, NEED_NEXT_TURN, GAME_OVER }
    private Phase phase = Phase.NEED_MOVE;

    //============ PIECES MANAGEMENT ============
    private final ArrayDeque<MoveTotemToken> moveStack = new ArrayDeque<>();
    private final ArrayDeque<PlaceTokenToken> placeStack = new ArrayDeque<>();
    private final ArrayDeque<TurnToken> turnStack = new ArrayDeque<>();
    private record MoveTotemToken(UUID gameId, Symbol symbol, Position previousPos, long seq) implements UndoToken {}
    private record PlaceTokenToken(UUID gameId, Position pos, Token token, long seq) implements UndoToken {}
    private record TurnToken(UUID gameId, Player from, Player to, long seq) implements UndoToken {}

    //Helper
    private long lastSeq() {
        long m = -1;
        if (!moveStack.isEmpty())  m = Math.max(m, moveStack.peek().seq());
        if (!placeStack.isEmpty()) m = Math.max(m, placeStack.peek().seq());
        if (!turnStack.isEmpty())  m = Math.max(m, turnStack.peek().seq());
        return m;
    }


    //============ Constructors ============
    public OxonoGame(int boardSize, String mode, String iaLevel) {
        this.board = new Board(boardSize);
        this.playerPink = new Player(Color.PINK, "purple");
        this.playerBlack = new Player(Color.BLACK, "black");
        this.currentPlayer = playerPink;

        if (mode != null && mode.toLowerCase().contains("ia")) {
            StrategyLevel level = switch (iaLevel.toLowerCase()) {
                case "random" -> StrategyLevel.RANDOM;
                case "level1" -> StrategyLevel.LEVEL1;
                default -> throw new IllegalArgumentException("Niveau IA inconnu: " + iaLevel);
            };
            playerBlack.setStrategy(StrategyFactory.createStrategy(level));
        }
    }

    //Surcharge
    public OxonoGame(int boardSize) {
        this(boardSize, "1v1", null); // appelle le constructeur principal
    }

    //============ BOARD INFORMATION/ACCESS ============
    public int getBoardSize() {
        return board.getSize();
    }
    public Token getTokenAt(Position pos) {
        return board.getTokenAt(pos);
    }
    public boolean isBoardFull() {
        return board.isBoardFull();
    }
    public boolean isFree(Position pos) {
        return board.isFree(pos);
    }
    public boolean isInside(Position pos) {
        return board.isInside(pos);
    }
    public Position getLastPlacedTokenPos() {
        return lastPlacedTokenPos;
    }
    public Position getTotemPosition(Symbol symbol) {
        return board.getTotem(symbol).getPosition();
    }
    public List<Position> getFreeAdjacent(Position from) {
        return board.getFreeAdjacent(from);
    }
    public Symbol getLastMovedSymbol() {
        return lastTotemMovedSymbol;
    }
    public boolean isVictory() {
        return victory;
    }
    public boolean isDraw() {
        return !victory && gameOver;
    }
    public boolean isGameOver() {
        return gameOver;
    }
    public Color getWinnerColor() { return winner; }
    public boolean checkVictory(Position pos) {
        return board.checkVictory(pos);
    }
    public boolean isVsAI() {
        return playerPink.isAI() || playerBlack.isAI();
    }

    //============ PLAYER INFORMATION ============
    public Map<Symbol, Long> getCurrentPlayerTokenCounts() {
        return Map.copyOf(currentPlayer.getTokenCounts());
    }
    public Color getCurrentPlayerColor() {
        return currentPlayer.getColor();
    }
    public boolean isCurrentPlayerAI() {
        return currentPlayer.isAI();
    }
    public boolean currentPlayerHasToken() {
        return lastTotemMovedSymbol != null && currentPlayer.hasToken(lastTotemMovedSymbol);
    }
    public boolean currentPlayerHasToken(Symbol symbol) {
        return currentPlayer.hasToken(symbol);
    }
    public void setBlackAI(StrategyLevel level) {
        if (gameStarted) {
            throw new IllegalStateException("Strategy cannot be changed after the game has started.");
        }else {

            playerBlack.setStrategy(StrategyFactory.createStrategy(level));
        }
    }
    @Override
    public void resignCurrentPlayer() {
        if (gameOver) return;
        winner = (currentPlayer == playerPink ? Color.BLACK : Color.PINK);
        victory = true;
        gameOver = true;
        pcs.firePropertyChange(PROP_GAME_OVER, false, true);
        System.out.println("[OBSERVER] gameOver (resign)");
    }

    //============ TOTEM MANAGE ============
    public List<Position> getValidTotemMoves(Symbol symbol) {
        if (!currentPlayer.hasToken(symbol)) return List.of();
        return board.getValidMovesForTotem(symbol);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean canMoveTotem(Symbol symbol, Position target) {
        return currentPlayer.hasToken(symbol) && board.canMoveTotem(symbol, target);
    }
    @Override
    public UndoToken moveTotem(Symbol symbol, Position target) {
        if (phase != Phase.NEED_MOVE)
            throw new IllegalStateException("Vous devez d’abord terminer le tour en cours.");
        if (!canMoveTotem(symbol, target))
            throw new IllegalArgumentException("Déplacement de totem invalide : " + symbol + " -> " + target);

        Position from = board.getTotem(symbol).getPosition();
        board.moveTotem(symbol, target);
        pcs.firePropertyChange(PROP_TOTEM_MOVED, from, target);

        lastTotemMovedSymbol = symbol;
        moveStack.push(new MoveTotemToken(gameId, symbol, from, ++seqCounter));
        phase = Phase.NEED_PLACE;
        gameStarted = true;
        return moveStack.peek();
    }

    /**
     * Forcefully sets a totem’s position on the board (bypassing normal rules).
     *
     * This is mainly used for undo/redo logic or internal adjustments.
     * After moving, it resets the "last totem moved" flag so no token
     * can be placed right away. It also notifies observers that a totem
     * has been moved, and logs the action to the console.
     *
     * @param s the symbol of the totem (X or O)
     * @param p the new position to set
     */
    private void forceSetTotemPosition(Symbol s, Position p) {
        board.getTotem(s).setPosition(p);
        lastTotemMovedSymbol = null;            // 🔒 après un undo de move, on ne peut PAS placer
        pcs.firePropertyChange(PROP_TOTEM_MOVED, null, p);
        System.out.println("[OBSERVER] totemMoved -> " + p);
    }

    /**
     * Undoes the last totem move, restoring the totem to its previous position.
     *
     * Safety checks:
     * - The undo token must be a MoveTotemToken.
     * - It must match the last action in the move stack.
     * - It must correspond to the most recent sequence number.
     *
     * If all checks pass:
     * - the totem is forcefully moved back to its previous position,
     * - the move is removed from the stack,
     * - the "last totem moved" flag is reset,
     * - and the game phase is set to NEED_MOVE (waiting for a new totem move).
     *
     * @param t the undo token representing the move to revert
     * @throws SecurityException if the undo request is invalid or not the latest action
     */
    @Override
    public void undoMoveTotem(UndoToken t) {
        if (!(t instanceof MoveTotemToken tok) || moveStack.isEmpty() || t != moveStack.peek())
            throw new SecurityException("Invalid undo token");
        if (tok.seq() != lastSeq()) throw new SecurityException("Move undo is not the most recent action");

        forceSetTotemPosition(tok.symbol(), tok.previousPos()); // ← réutilise
        moveStack.pop();
        lastTotemMovedSymbol = null;
        phase = Phase.NEED_MOVE;
    }

    //============ TOKEN MANAGE ============
    public List<Position> getValidTokenPlacements() {
        return board.getValidTokenPlacements().stream()
                .filter(this::canPlaceToken)
                .toList();
    }

    public boolean canPlaceToken(Position pos) {
        if (phase != Phase.NEED_PLACE) return false;
        if (!board.isFree(pos)) return false;
        if (lastTotemMovedSymbol == null) return false;

        Position totemPos = board.getTotem(lastTotemMovedSymbol).getPosition();
        boolean enclaved = board.isEnclave(totemPos);
        return enclaved || board.getFreeAdjacent(totemPos).contains(pos);
    }

    @Override
    public Token placeToken(Position pos) {
        if (phase != Phase.NEED_PLACE)
            throw new IllegalStateException("Aucun totem n’a été déplacé.");
        if (!canPlaceToken(pos))
            throw new IllegalArgumentException("Impossible de placer un jeton à cette position.");

        Token token = currentPlayer.getNextToken(lastTotemMovedSymbol);
        board.placeToken(pos, token);
        pcs.firePropertyChange(PROP_TOKEN_PLACED, null, pos);

        lastPlacedTokenPos = pos;
         placeStack.push(new PlaceTokenToken(gameId, pos, token, ++seqCounter));

        // Victoire / nuls
        if (board.checkVictory(pos)) {
            winner = currentPlayer.getColor();
            victory = true; gameOver = true; phase = Phase.GAME_OVER;
            pcs.firePropertyChange(PROP_GAME_OVER, false, true);
        } else if (playerPink.getTotalTokens() == 0 && playerBlack.getTotalTokens() == 0) {
            gameOver = true; phase = Phase.GAME_OVER;
            pcs.firePropertyChange(PROP_GAME_OVER, false, true);
        } else {
            // tour non terminé : on doit appeler nextTurn()
            phase = Phase.NEED_NEXT_TURN;
        }

        // anti double placement dans le même tour
        lastTotemMovedSymbol = null;
        return token;
    }

    /**
     * Reverts a previously placed token at a given position.
     *
     * Safety rules:
     * - There must be a placement to undo (top of the placement stack).
     * - The undo token must match this game, the exact position, and the exact token.
     * - It must also be the most recent action (sequence check).
     *
     * On success:
     * - removes the token from the board and notifies observers,
     * - returns the token to its owner’s reserve,
     * - updates the phase (back to NEED_PLACE if a move still exists, otherwise NEED_MOVE),
     * - clears lastPlacedTokenPos,
     * - and, if the game was marked over, it reopens the game and notifies observers.
     *
     * @param pos   board position of the token to remove
     * @param token the exact token instance that was placed there
     * @throws SecurityException if the undo token is invalid or not the latest action
     */
    @Override
    public void removeToken(Position pos, Token token) {
        if (placeStack.isEmpty()) throw new SecurityException("No placement to undo");
        PlaceTokenToken top = placeStack.peek();
        if (!top.gameId().equals(gameId) || !top.pos().equals(pos) || top.token() != token)
            throw new SecurityException("Invalid undo token for removeToken");
        if (top.seq() != lastSeq())
            throw new SecurityException("Placement undo is not the most recent action");

        board.removeToken(pos);
        pcs.firePropertyChange(PROP_TOKEN_REMOVED, pos, null);
        (token.getColorPawn()==Color.PINK ? playerPink : playerBlack).addToken(token);

        lastPlacedTokenPos = null;
        placeStack.pop();

        // on revient “après move” si un move est encore sur la pile
        if (!moveStack.isEmpty()) {
            lastTotemMovedSymbol = moveStack.peek().symbol();
            phase = Phase.NEED_PLACE;
        } else {
            phase = Phase.NEED_MOVE;
        }
        if (gameOver) {
            gameOver = false; victory = false; winner = null;
            pcs.firePropertyChange(PROP_GAME_OVER, true, false);
        }

    }

    //============ TURN MANAGE ============
    @Override
    public void nextTurn() {
        if (phase != Phase.NEED_NEXT_TURN)
            throw new IllegalStateException("Vous devez d’abord placer un jeton.");
        if (gameOver) throw new IllegalStateException("La partie est terminée.");

        Player old = currentPlayer;
        currentPlayer = (currentPlayer == playerPink) ? playerBlack : playerPink;

// PUSH
        turnStack.push(new TurnToken(gameId, old, currentPlayer, ++seqCounter));

        pcs.firePropertyChange(PROP_TURN_CHANGED, old, currentPlayer);
        phase = Phase.NEED_MOVE;

    }
    @Override
    public void previousTurn() {
        if (turnStack.isEmpty()) throw new SecurityException("No end-of-turn to undo");
        TurnToken top = turnStack.peek();
        if (!top.gameId().equals(gameId) || top.to() != currentPlayer)
            throw new SecurityException("Invalid turn undo token");
        if (top.seq() != lastSeq())
            throw new SecurityException("Turn undo is not the most recent action");

        Player old = currentPlayer;
        currentPlayer = top.from();
        turnStack.pop();

        pcs.firePropertyChange(PROP_TURN_CHANGED, old, currentPlayer);
// état d’avant nextTurn → NEED_NEXT_TURN
        phase = Phase.NEED_NEXT_TURN;

    }
}
