package g62761.MeteoApp.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Model implements Observable{

    private List<Observer> observers = new ArrayList<>();


    public WeatherObject fetch(String address,
                               LocalDate date){
        WeatherObject values = WeatherAPI.fetch(address, date);
        notifyObserver(values);
        return values;

    }

    @Override
    public void registerObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObserver(WeatherObject values) {
        observers.forEach(o -> o.update(values));
    }
}
