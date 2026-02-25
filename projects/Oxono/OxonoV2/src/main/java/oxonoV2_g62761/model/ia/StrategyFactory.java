package oxonoV2_g62761.model.ia;

public class StrategyFactory {
    public static MoveStrategy createStrategy(StrategyLevel level) {
        return switch (level) {
            case RANDOM -> new RandomStrategy();
            case LEVEL1 -> new Level1Strategy();
        };
    }
}
