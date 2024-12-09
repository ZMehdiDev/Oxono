//package oxono_g62761.model.facade;
//
//import oxono_g62761.model.command.MoveCmd;
//import oxono_g62761.model.entities.*;
//import oxono_g62761.model.observer.Observer;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class ModelFacadeTest {
//
//    private ModelFacade modelFacade;
//
//    @BeforeEach
//    void setUp() {
//        modelFacade = new ModelFacade();
//    }
//
//    @Test
//    void testAddAndNotifyObserver() {
//        // Création d'un observateur de test
//        TestObserver observer = new TestObserver();
//        modelFacade.addObserver(observer);
//
//        // Action pour déclencher une notification
//        modelFacade.notifyObservers();
//
//        // Vérification que l'observateur a été notifié
//        assertTrue(observer.isNotified(), "Observer should be notified");
//    }
//
//    @Test
//    void testRemoveObserver() {
//        // Création d'un observateur de test
//        TestObserver observer = new TestObserver();
//        modelFacade.addObserver(observer);
//
//        // Suppression de l'observateur
//        modelFacade.removeObserver(observer);
//
//        // Action pour vérifier l'absence de notification
//        modelFacade.notifyObservers();
//        assertFalse(observer.isNotified(), "Observer should not be notified after removal");
//    }
//
//    @Test
//    void testMoveTotem() {
//        Totem totem = modelFacade.getTotemBySymbol(Symbol.X);
//        Position newPos = new Position(3, 2);
//
//        assertDoesNotThrow(() -> modelFacade.moveTotem(totem, newPos), "Move totem should not throw an exception");
//        assertEquals(newPos, modelFacade.getTotemPosition(totem), "Totem should be at the new position");
//    }
//
//    @Test
//    void testUndoAndRedoAction() {
//        Totem totem = modelFacade.getTotemBySymbol(Symbol.X);
//        Position initialPos = modelFacade.getTotemPosition(totem);
//        Position newPos = new Position(3, 2);
//
//        MoveCmd moveCmd = new MoveCmd(modelFacade, initialPos, newPos, totem);
//        modelFacade.doAction(moveCmd);
//
//        modelFacade.undoAction();
//        assertEquals(initialPos, modelFacade.getTotemPosition(totem), "Undo should revert the totem's position");
//
//        modelFacade.redoAction();
//        assertEquals(newPos, modelFacade.getTotemPosition(totem), "Redo should reapply the totem's position");
//    }
//
//    @Test
//    void testCheckWin() {
//        Totem totem = modelFacade.getTotemBySymbol(Symbol.X);
//        modelFacade.moveTotem(totem, new Position(2, 1));
//        modelFacade.insertToken(new Position(2, 2));
//        modelFacade.moveTotem(totem, new Position(3,1));
//        modelFacade.insertToken(new Position(3, 2));
//        modelFacade.moveTotem(totem, new Position(4,1));
//        modelFacade.insertToken(new Position(4, 2));
//        modelFacade.moveTotem(totem, new Position(5,1));
//        modelFacade.insertToken(new Position(5, 2));
//
//        assertTrue(modelFacade.checkWin(new Position(5, 2)), "Should detect a winning condition");
//    }
//
//    @Test
//    void testValidTotemPositions() {
//        Totem totem = modelFacade.getTotemBySymbol(Symbol.X);
//        assertDoesNotThrow(() -> {
//            modelFacade.getValidTotemPos(totem);
//        });
//    }
//
//    @Test
//    void testValidTokenPositions() {
//        Totem totem = modelFacade.getTotemBySymbol(Symbol.X);
//        modelFacade.moveTotem(totem, new Position(3, 2));
//
//        assertDoesNotThrow(() -> {
//            modelFacade.getValidInsertPos();
//        });
//    }
//
//    // Test class Observateur
//    private static class TestObserver implements Observer {
//        private boolean notified = false;
//
//        @Override
//        public void update(Object data) {
//            notified = true;
//        }
//
//        public boolean isNotified() {
//            return notified;
//        }
//    }
//}
