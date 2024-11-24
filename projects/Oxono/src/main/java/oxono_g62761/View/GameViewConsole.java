package oxono_g62761.View;

import oxono_g62761.Model.*;

/**
 * This class is what the players are going to see
 */

public class GameViewConsole {

    public void displayBoard(Board board) {
        Pawn[][] grid = board.getGrid(); // Récupère la grille du plateau
        int size = grid.length; // Taille de la grille

        // Afficher les numéros de colonnes en haut
        System.out.print("   "); // Espacement initial pour l'en-tête
        for (int col = 0; col < size; col++) {
            System.out.printf(" %d  ", col + 1); // Numéros des colonnes (1 à size)
        }
        System.out.println(); // Nouvelle ligne

        // Ligne de séparation initiale
        System.out.print("  ");
        for (int col = 0; col < size; col++) {
            System.out.print("----");
        }
        System.out.println("-");

        // Afficher chaque ligne du plateau
        for (int i = 0; i < size; i++) {
            System.out.printf("%d ", i + 1); // Numéro de ligne à gauche
            for (int j = 0; j < size; j++) {
                if (grid[i][j] == null) {
                    System.out.print("|   "); // Case vide
                } else {
                    // Utilise toString() pour afficher avec les couleurs
                    System.out.print("| " + grid[i][j].toString() + " ");
                }
            }
            System.out.println("|"); // Fermer la ligne

            // Ajouter une ligne de séparation entre les lignes
            System.out.print("  ");
            for (int col = 0; col < size; col++) {
                System.out.print("----");
            }
            System.out.println("-");
        }
    }
}
