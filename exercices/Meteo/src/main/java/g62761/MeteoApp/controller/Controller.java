package g62761.MeteoApp.controller;

import g62761.MeteoApp.model.Model;
import g62761.MeteoApp.model.WeatherException;
import g62761.MeteoApp.model.WeatherObject;
import g62761.MeteoApp.view.MainView;

import java.time.LocalDate;

public class Controller {

    private Model model;
    private MainView view;

    public Controller(Model model, MainView view) {
        this.model = model;
        this.view = view;
        model.registerObserver(view);
    }

    public void actionFetch (String address, LocalDate date){
        try{
            WeatherObject weatherObject = model.fetch(address,date);
            System.out.println(weatherObject.locality()+weatherObject.tempMax());
            model.fetch(address,date);
        }catch (WeatherException e){
            throw new WeatherException("Erreur lors de la récupération des données");
        }
    }
}
