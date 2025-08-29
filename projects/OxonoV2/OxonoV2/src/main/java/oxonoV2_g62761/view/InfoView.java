package oxonoV2_g62761.view;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class InfoView extends VBox {

    /* libellés publics accessibles au contrôleur */
    public final Label currentPlayerLabel   = new Label();
    public final Label currentSymbolLabel   = new Label();
    public final Label tokensRemainingLabel = new Label();

    public InfoView() {

        /* style & espacement */
        setPadding(new Insets(10));
        setSpacing(10);
        getStyleClass().add("card");             // fond blanc + ombre

        /* titre */
        Label title = new Label("🔎 Infos partie");
        title.getStyleClass().add("info-item");  // gras

        /* classes CSS sur les valeurs */
        currentPlayerLabel  .getStyleClass().addAll("info-item", "info-value");
        currentSymbolLabel  .getStyleClass().addAll("info-item", "info-value");
        tokensRemainingLabel.getStyleClass().addAll("info-item", "info-value");

        /* ordre d’affichage */
        getChildren().addAll(
                title,
                currentPlayerLabel,
                currentSymbolLabel,
                tokensRemainingLabel
        );
    }

    /* ------------------ setters utilitaires appelés par GameController ------------------ */
    public void setCurrentPlayer(String player) {
        currentPlayerLabel.setText("Joueur courant : " + player);
    }
    public void setCurrentSymbol(String symbol) {
        currentSymbolLabel.setText("Symbole actif : " + symbol);
    }
    public void setTokensRemaining(String info) {
        tokensRemainingLabel.setText("Jetons restants : " + info);
    }
}
