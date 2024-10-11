package MeteoApp;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;


public class JSONResponse {

    public double[] getCoor(String city){
        double[] coor = new double[2];

        try{
            String apiUrl = "https://nominatim.openstreetmap.org/search?q="
                    + city + "&format=json&addressdetails=1&limit=1";
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("User-Agent", "MeteoApp")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200){
                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootnode = mapper.readTree(response.body());

                if (rootnode.isArray() && !rootnode.isEmpty()){
                    JsonNode firstResult = rootnode.get(0);
                    coor[0] = firstResult.get("lat").asDouble();
                    coor[1] = firstResult.get("lon").asDouble();
                }else {
                    System.out.println("Ville non-trouvé");
                }
            }else {
                System.out.println("Erreur lors de la recherche des coordonnées");
            }
        }catch (Exception e){
            e.printStackTrace();
            System.out.println("Erreur lors de la connexion à l'API");
        }
        return coor;
    }
}

