package g62761.MeteoApp.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.image.Image;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class WeatherAPI {

    static final WeatherAPI weatherResponse = new WeatherAPI();

    protected double[] getCoor(String locality){
        //Tab pour la latitude et la longitude.
        double[] coor= new double[2];

        //Obtention des données de l'API (Latitude et longitude)
        try{
            String apiUrl = "https://nominatim.openstreetmap.org/search?q="
                    + locality + "&format=json&addressdetails=1&limit=1";
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("User-Agent", "g62761")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request,
                    HttpResponse.BodyHandlers.ofString());

            //Si réponse OK alors
            if (response.statusCode() == 200){
                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootnode = mapper.readTree(response.body());

                //Si des données sont trouvées alors
                if (rootnode.isArray() && !rootnode.isEmpty()){
                    JsonNode firstResult = rootnode.get(0);
                    coor[0] = firstResult.get("lat").asDouble();
                    coor[1] = firstResult.get("lon").asDouble();
                }else { //Sinon renvoie d'une WeatherException
                    throw new WeatherException("Erreur lors de la recherche des coordonnées");
                }
            }else { //Sinon renvoie d'une WeatherException
                throw new WeatherException("Erreur lors de " +
                        "la recherche de la localité");
            }
        }catch (IOException | InterruptedException e){ //Renvoie d'une WeatherException
                                                        // si connexion à l'API non établie
            throw new WeatherException("Une erreur s'est produite lors" +
                    "de la connexion à l'API");
        }
        //Retour de la latitude et longitude sous forme d'un tableau
        return coor ;
    }


    protected static WeatherObject fetch(String locality, LocalDate date){

        double[] coor = weatherResponse.getCoor(locality);

        //Si Tab de coor rempli alors + Obtention de l'API
        if (coor[0] != 0 && coor[1] != 0) {
            String apiUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                    + coor[0] + "&longitude="
                    + coor[1] + "&current_weather=true&daily=weather_code" +
                    ",temperature_2m_max" +
                    ",temperature_2m_min&timezone=Europe%2FBerlin" +
                    "&start_date="
                    + date.toString() + "&end_date="
                    + date.toString();
            //Obtention de la réponse HTTP
            try {
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(apiUrl))
                        .GET().build();

                HttpResponse<String> response = client.send(request,
                        HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode rootNode = mapper.readTree(response.body());

                    JsonNode daily = rootNode.path("daily");
                    String str = daily.path("weather_code").toString();
                    str = str.replaceAll("[\\[\\]]", "");

                    int intTempCode = Integer.parseInt(str);

                    double tempMin = daily.path("temperature_2m_min")
                            .get(0).asDouble();
                    double tempMax = daily.path("temperature_2m_max")
                            .get(0).asDouble();

                    System.out.println(tempMax);
                    System.out.println(tempMin);

                    return new WeatherObject(locality,
                            date, intTempCode, tempMin, tempMax);
                }

            }catch (IOException | InterruptedException e){
                throw new WeatherException("Une erreur s'est produite lors " +
                        "de la connexion à l'API");
            }
        }
        return null;
    }
}
