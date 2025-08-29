package oxonoV2_g62761.model.facade;

import oxonoV2_g62761.model.api.UndoToken;
import oxonoV2_g62761.model.core.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OxonoGameTest {

    private OxonoGame game;
    private TestPCL listener; // écouteur PropertyChange pour vérifier les évènements

    // Petit écouteur collecteur
    static class TestPCL implements PropertyChangeListener {
        final List<String> events = new ArrayList<>();
        final List<PropertyChangeEvent> raw = new ArrayList<>();
        @Override public void propertyChange(PropertyChangeEvent evt) {
            events.add(evt.getPropertyName());
            raw.add(evt);
        }
        boolean saw(String name){ return events.stream().anyMatch(n -> n.equals(name)); }
        long count(String name){ return events.stream().filter(n -> n.equals(name)).count(); }
    }

    @BeforeEach
    void setUp() {
        // On prend une taille raisonnable (4+), sans IA par défaut
        game = new OxonoGame(6);
        listener = new TestPCL();
        game.addPropertyChangeListener(listener);
    }

    // ---------- Helpers ----------
    private Symbol anyPlayableSymbol() {
        for (Symbol s : Symbol.values()) {
            if (!game.getValidTotemMoves(s).isEmpty()) return s;
        }
        // Sur un plateau neuf, on devrait toujours avoir au moins un symbole jouable
        fail("Aucun totem jouable au démarrage ?");
        return Symbol.X; // unreachable
    }

    private Position anyValidTotemTarget(Symbol s) {
        List<Position> moves = game.getValidTotemMoves(s);
        assertFalse(moves.isEmpty(), "Pas de déplacement possible pour " + s);
        return moves.get(0);
    }

    private Position anyValidTokenPlacementAfterMove() {
        List<Position> placements = game.getValidTokenPlacements();
        assertFalse(placements.isEmpty(), "Aucune position de placement valide après le move");
        return placements.get(0);
    }

    // ========== TESTS ==========

    @Test
    void initialState_isConsistent() {
        assertFalse(game.isGameOver());
        assertFalse(game.isVictory());
        assertNull(game.getLastMovedSymbol());
        assertEquals(Color.PINK, game.getCurrentPlayerColor()); // PINK commence dans ta façade
        assertNotNull(game.getCurrentPlayerTokenCounts());
        assertFalse(game.isVsAI());
    }

    @Test
    void move_place_nextTurn_cycle() {
        Symbol s = anyPlayableSymbol();
        Position to = anyValidTotemTarget(s);

        UndoToken moveTok = game.moveTotem(s, to);
        assertNotNull(moveTok);
        assertEquals(s, game.getLastMovedSymbol());
        assertTrue(listener.saw(OxonoGame.PROP_TOTEM_MOVED));

        Position p = anyValidTokenPlacementAfterMove();
        Token placed = game.placeToken(p);
        assertNotNull(placed);
        assertTrue(listener.saw(OxonoGame.PROP_TOKEN_PLACED));
        assertEquals(p, game.getLastPlacedTokenPos());

        // Après un place, on NE peut pas rejouer un move tant que nextTurn n'est pas appelé
        IllegalStateException ex1 = assertThrows(IllegalStateException.class,
                () -> game.moveTotem(s, to));
        assertTrue(ex1.getMessage().toLowerCase().contains("d’abord placer") // ou "terminer le tour"
                || ex1.getMessage().toLowerCase().contains("terminer"));

        // Le nextTurn doit réussir et flip le joueur
        Color before = game.getCurrentPlayerColor();
        game.nextTurn();
        assertTrue(listener.saw(OxonoGame.PROP_TURN_CHANGED));
        assertNotEquals(before, game.getCurrentPlayerColor());

        // Après nextTurn, on NE peut pas placer tout de suite
        IllegalStateException ex2 = assertThrows(IllegalStateException.class,
                () -> game.placeToken(p));
        assertTrue(ex2.getMessage().toLowerCase().contains("aucun totem"));
    }

    @Test
    void undo_local_removeToken_then_undoMove_before_nextTurn() {
        Symbol s = anyPlayableSymbol();
        Position to = anyValidTotemTarget(s);

        UndoToken moveTok = game.moveTotem(s, to);
        Position placePos = anyValidTokenPlacementAfterMove();
        Token placed = game.placeToken(placePos);

        // On revient en arrière SANS passer par nextTurn :
        game.removeToken(placePos, placed);
        assertTrue(listener.saw(OxonoGame.PROP_TOKEN_REMOVED));
        assertNull(game.getTokenAt(placePos));

        // Après removeToken, on est revenu à l’état "NEED_PLACE" (sans pouvoir vérifier l’enum)
        // On peut donc annuler le move :
        game.undoMoveTotem(moveTok);
        assertTrue(listener.count(OxonoGame.PROP_TOTEM_MOVED) >= 2); // move + undo signalés
        // et on est de nouveau en début de tour (move possible, pas de place possible)
        assertNull(game.getLastMovedSymbol());
    }

    @Test
    void undo_full_turn_previousTurn_then_remove_and_undoMove() {
        // Tour complet joueur A
        Symbol s = anyPlayableSymbol();
        Position to = anyValidTotemTarget(s);

        UndoToken moveTok = game.moveTotem(s, to);
        Position placePos = anyValidTokenPlacementAfterMove();
        Token placed = game.placeToken(placePos);
        Color aColor = game.getCurrentPlayerColor();

        game.nextTurn(); // passe au joueur B
        assertNotEquals(aColor, game.getCurrentPlayerColor());

        // On annule le nextTurn → retour au joueur A
        game.previousTurn();
        assertEquals(aColor, game.getCurrentPlayerColor());
        // L’état devient "avant nextTurn" → on peut retirer le pion puis annuler le move
        game.removeToken(placePos, placed);
        game.undoMoveTotem(moveTok);

        // On devrait pouvoir rejouer un tour complet proprement
        UndoToken mv2 = game.moveTotem(s, anyValidTotemTarget(s));
        Token pl2 = game.placeToken(anyValidTokenPlacementAfterMove());
        assertNotNull(mv2);
        assertNotNull(pl2);
    }

    @Test
    void resign_setsWinner_and_gameOver() {
        Color current = game.getCurrentPlayerColor();
        game.resignCurrentPlayer();
        assertTrue(game.isGameOver());
        assertTrue(game.isVictory());
        assertNotNull(game.getWinnerColor());
        assertNotEquals(current, game.getWinnerColor()); // l’autre gagne
        assertTrue(listener.saw(OxonoGame.PROP_GAME_OVER));
    }

    @Test
    void setBlackAI_before_start_is_allowed_and_isVsAI_true() {
        assertFalse(game.isVsAI());
        game.setBlackAI(oxonoV2_g62761.model.ia.StrategyLevel.RANDOM);
        assertTrue(game.isVsAI());
    }

    @Test
    void setBlackAI_after_start_throws() {
        // démarre la partie par un move
        Symbol s = anyPlayableSymbol();
        game.moveTotem(s, anyValidTotemTarget(s));

        assertThrows(IllegalStateException.class,
                () -> game.setBlackAI(oxonoV2_g62761.model.ia.StrategyLevel.RANDOM));
    }

    @Test
    void tokenCounts_decrease_on_place_and_restore_on_remove() {
        Symbol s = anyPlayableSymbol();
        Map<Symbol, Long> before = game.getCurrentPlayerTokenCounts();

        UndoToken mv = game.moveTotem(s, anyValidTotemTarget(s));
        Position placePos = anyValidTokenPlacementAfterMove();
        Token t = game.placeToken(placePos);

        Map<Symbol, Long> afterPlace = game.getCurrentPlayerTokenCounts();
        long b = before.getOrDefault(s, 0L);
        long a = afterPlace.getOrDefault(s, 0L);
        assertEquals(b - 1, a, "Le compteur du symbole joué doit décrémenter");

        game.removeToken(placePos, t);
        Map<Symbol, Long> afterRemove = game.getCurrentPlayerTokenCounts();
        long r = afterRemove.getOrDefault(s, 0L);
        assertEquals(b, r, "Le compteur doit être restauré après retrait");

        // Nettoyage
        game.undoMoveTotem(mv);
    }
}
