package g62761.MeteoApp.model;

public interface Observable {
    void registerObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObserver(WeatherObject values);
}
