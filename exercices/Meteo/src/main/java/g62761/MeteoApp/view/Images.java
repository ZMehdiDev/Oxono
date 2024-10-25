package g62761.MeteoApp.view;


import java.util.Arrays;
import java.util.List;

public enum Images {
    SUNNY(List.of(0)),
    CLOUDY(Arrays.asList(1, 2, 3, 45)),
    RAINY(Arrays.asList(48, 51, 53, 55, 61, 63, 65)),
    SNOWY(Arrays.asList(80, 81, 82)),
    UNKNOWN(List.of());

    private final List<Integer> codes;

    Images(List<Integer> codes) {
        this.codes = codes;
    }

    public static Images fromCode(int code) {
        return Arrays.stream(values())
                .filter(condition -> condition.codes.contains(code))
                .findFirst()
                .orElse(UNKNOWN);
    }

    public List<Integer> getCodes() {
        return codes;
    }
}
