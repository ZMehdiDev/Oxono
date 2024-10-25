package g62761.MeteoApp.view;

public class WeatherView {

    private String name;
    private double tempMin;
    private double tempMax;
    private int  weatherCode;

    public WeatherView(String name, double tempMin, double tempMax, int weatherCode) {
        this.name = name;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.weatherCode = weatherCode;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTempMin(double tempMin) {
        this.tempMin = tempMin;
    }

    public void setTempMax(double tempMax) {
        this.tempMax = tempMax;
    }

    public void setImage(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getName() {
        return name;
    }

    public double getTempMin() {
        return tempMin;
    }

    public double getTempMax() {
        return tempMax;
    }

    public int getWeatherCode() {
        return weatherCode;
    }
}
