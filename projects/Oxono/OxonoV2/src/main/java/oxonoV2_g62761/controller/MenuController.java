package oxonoV2_g62761.controller;

import oxonoV2_g62761.view.MenuView;

public class MenuController {

    public MenuController(MenuView view) {
        view.startButton.setOnAction(e -> {
            int boardSize = view.sizeBox.getValue();
            String mode = view.modeBox.getValue();

            // Corrigé : récupération via view.iaBox
            String iaLabel = view.iaLevelBox.getValue(); // ex : "Level 1"
            String iaLevel = switch (iaLabel) {
                case "Random" -> "random";
                case "Level 1" -> "level1"; // correspond à StrategyLevel.LEVEL1
                default -> "random";
            };

            // Lancer le jeu avec les bons paramètres
            FXRouter.goToGameView(boardSize, mode, iaLevel);
        });
    }
}
