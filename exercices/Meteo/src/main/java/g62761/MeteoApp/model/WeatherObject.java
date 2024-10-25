package g62761.MeteoApp.model;

import java.time.LocalDate;

public record WeatherObject(String locality,
                            LocalDate date,
                            int weatherCode,
                            double tempMin,
                            double tempMax) {
}
