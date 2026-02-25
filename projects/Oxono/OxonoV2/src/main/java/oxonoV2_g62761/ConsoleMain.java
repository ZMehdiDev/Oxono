package oxonoV2_g62761;

import oxonoV2_g62761.console.ConsoleUI;
import oxonoV2_g62761.model.facade.OxonoGame;
import oxonoV2_g62761.model.ia.StrategyFactory;
import oxonoV2_g62761.model.ia.StrategyLevel;

import java.util.Scanner;

public class ConsoleMain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== OXONO ===");
        System.out.print("Taille du plateau (min 4, max 10) : ");
        int size = sc.nextInt();
        sc.nextLine();

        System.out.println("Mode de jeu :");
        System.out.println("1. Humain vs Humain");
        System.out.println("2. Humain vs IA");
        System.out.print("Votre choix : ");
        int mode = sc.nextInt();
        sc.nextLine();

        OxonoGame game = new OxonoGame(size);

        StrategyLevel level = null;
        if (mode == 2) {
            System.out.println("Niveau de l'IA :");
            System.out.println("0. IA Random");
            System.out.println("1. IA Coup gagnant");
            System.out.print("Choix du niveau : ");
            int lvl = sc.nextInt();
            sc.nextLine();
            level = StrategyLevel.values()[lvl];
            game.setBlackAI(level);
            System.out.println("🤖 Joueur NOIR contrôlé par l'IA (" + level + ")");
        }

        ConsoleUI ui = new ConsoleUI(game, level); // <- passe le niveau (null si 1v1)
        ui.run();

    }
}
