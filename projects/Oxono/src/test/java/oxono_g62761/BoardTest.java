package oxono_g62761;

import org.junit.jupiter.api.Test;
import oxono_g62761.Model.*;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {


    private final Totem totX = new Totem(Symbol.X, ConsoleColors.CYAN);
    private final Totem totO = new Totem(Symbol.O, ConsoleColors.CYAN);
    private final Board board = new Board(totX, totO);


    @Test
    public void caseIsEmpty(){
        assertTrue(board.isEmpty(new Position(0,0)));
    }
    @Test
    public void caseWithTotemIsNotEmpty(){
        assertFalse(board.isEmpty(new Position(2,2)));
    }
    @Test
    public void caseWithATokenIsNotEmpty(){
        board.moveTotem(totX, new Position(2,0));
        board.insertToken(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK),new Position(1,0));
        assertFalse(board.isEmpty(new Position(1,0)));
    }
    @Test
    public void totemMovedIsMove(){
        board.moveTotem(totX, new Position(2,3));
        assertEquals(board.whereIsTotem(totX),  new Position(2, 3));
    }

    @Test
    public void testMoveUp() {
        Position startPos = board.whereIsTotem(totX); // Position de départ du Totem
        board.moveTotem(totX, new Position(startPos.x() - 1, startPos.y())); // Déplacer vers le haut
        Position newPos = board.whereIsTotem(totX); // Nouvelle position du Totem
        assertEquals(new Position(startPos.x() - 1, startPos.y()), newPos); // Vérifie que la nouvelle position est correcte
    }

    @Test
    public void testMoveDown() {
        Position startPos = board.whereIsTotem(totX); // Position de départ du Totem
        board.moveTotem(totX, new Position(startPos.x() + 1, startPos.y())); // Déplacer vers le bas
        Position newPos = board.whereIsTotem(totX); // Nouvelle position du Totem
        assertEquals(new Position(startPos.x() + 1, startPos.y()), newPos); // Vérifie que la nouvelle position est correcte
    }

    @Test
    public void testMoveLeft() {
        Position startPos = board.whereIsTotem(totX); // Position de départ du Totem
        board.moveTotem(totX, new Position(startPos.x(), startPos.y() - 1)); // Déplacer vers la gauche
        Position newPos = board.whereIsTotem(totX); // Nouvelle position du Totem
        assertEquals(new Position(startPos.x(), startPos.y() - 1), newPos); // Vérifie que la nouvelle position est correcte
    }

    @Test
    public void testMoveRight() {
        Position startPos = board.whereIsTotem(totX); // Position de départ du Totem
        board.moveTotem(totX, new Position(startPos.x(), startPos.y() + 1)); // Déplacer vers la droite
        Position newPos = board.whereIsTotem(totX); // Nouvelle position du Totem
        assertEquals(new Position(startPos.x(), startPos.y() + 1), newPos); // Vérifie que la nouvelle position est correcte
    }

    @Test
    public void testMultipleMoves() {
        Position startPos = board.whereIsTotem(totX);

        // Déplacer vers le bas
        board.moveTotem(totX, new Position(startPos.x() + 1, startPos.y()));
        Position newPos = board.whereIsTotem(totX);

        // Déplacer vers la gauche
        board.moveTotem(totX, new Position(newPos.x(), newPos.y() - 1));
        newPos = board.whereIsTotem(totX);

        // Déplacer vers le haut
        board.moveTotem(totX, new Position(newPos.x() - 1, newPos.y()));
        newPos = board.whereIsTotem(totX);
        assertEquals(new Position(newPos.x() , newPos.y()), newPos);
    }

        @Test
    public void totemIsNotEnclaved() {
        // Placer un totem dans une position avec au moins une case vide autour
        assertFalse(board.isEnclaved(new Position(3, 3))); // Le totem n'est pas enclavé
    }

    @Test
    public void totemIsEnclaved() {
        // Enclaver le totem
        board.moveTotem(totO, new Position(3,2));
        board.moveTotem(totO, new Position(3,3));//Déplaçement du totem pour le remettre en 3,3
        // et autorisé le placement d'un token
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(2, 3)); // Haut
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(4, 3)); // Bas
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(3, 2)); // Gauche
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(3, 4)); // Droite
        assertTrue(board.isEnclaved(new Position(3, 3))); // Le totem est enclavé
    }

    @Test
    public void totemAtEdgeNotEnclaved() {
        // Mettre le totem sur un bord avec des cases vides adjacentes
        assertFalse(board.isEnclaved(new Position(0, 0))); // Le totem n'est pas enclavé
    }

    @Test
    public void totemAtEdgeEnclaved() {
        // Enclaver le totem sur un bord
        board.moveTotem(totX, new Position(2,0));
        board.moveTotem(totX, new Position(0,0));
        board.insertToken(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK), new Position(1, 0)); // Bas
        board.insertToken(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK), new Position(0, 1)); // Droite
        assertTrue(board.isEnclaved(new Position(0, 0))); // Le totem est enclavé
    }

    @Test
    public void pathIsClearHorizontally() {
        // Vérifie que le chemin horizontal jusqu'à la position cible est libre
        assertTrue(board.isPathClear(new Position(2, 5), totX)); // Chemin horizontal libre
    }

    @Test
    public void pathIsBlockedHorizontally() {
        board.moveTotem(totX, new Position(2,3));
        board.insertToken(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK), new Position(2,4));
        board.moveTotem(totX, new Position(2,2));
        // Vérifie que le chemin horizontal jusqu'à la position cible est libre
        assertFalse(board.isPathClear(new Position(2, 5), totX)); // Chemin horizontal libre
    }


    @Test
    public void pathIsClearVertically() {
        // Vérifie que le chemin vertical jusqu'à la position cible est libre
        assertTrue(board.isPathClear(new Position(5, 2), totX)); // Chemin vertical libre
    }

    @Test
    public void pathIsBlockedVertically() {
        board.moveTotem(totX, new Position(3,2));
        board.insertToken(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK), new Position(4, 2)); // Bloque le chemin
        board.moveTotem(totX, new Position(2,2));

        // Vérifie que le chemin vertical est bloqué par un autre pion
        assertFalse(board.isPathClear(new Position(5, 2), totX)); // Chemin vertical bloqué
    }

    @Test
    public void pathIsClearWhenEnclaved() {
        // Bloque toutes les directions autour du totem (enclavé)
        board.moveTotem(totO, new Position(3,0));
        board.moveTotem(totO, new Position(3,3));
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(3, 2)); // Bloque à gauche
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(3, 4)); // Bloque à droite
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(2, 3)); // Bloque en haut
        board.insertToken(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK), new Position(4, 3)); // Bloque en bas

        // Vérifie qu'un totem enclavé peut passer au-dessus d'un obstacle
        assertTrue(board.isPathClear(new Position(4, 4), totO)); // Totem enclavé, saut autorisé
    }

    @Test
    public void pathIsDiagonalInvalid() {
        // Vérifie que le déplacement en diagonale est interdit
        assertThrows(IllegalArgumentException.class,()->{
            board.moveTotem(totX, new Position(1,1));
        });
    }


}