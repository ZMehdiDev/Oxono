package g62761.MeteoApp.model;

import java.time.LocalDate;

public class Model {


    public WeatherObject fetch(String address,
                               LocalDate date){
        return WeatherAPI.fetch(address, date);
    }
}
