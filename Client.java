import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.stream.Stream;
public class Client {
    public static void main(String[] args) {
        try {
            URL url = new URL("http://13.238.167.130/weather");
            BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()));
            reader.lines()
                  .forEach(line -> {
                      String[] parts = line.split(" ");
                      if (parts.length == 5) {
                          System.out.println("Data: " + parts[4] + " - Explanation: " + explain(parts[1]));
                      }
                  });
        } catch (Exception e) {
            System.out.println("Error connecting to weather server: " + e.getMessage());
        }
    }
    private static String explain(String attribute) {
        return switch (attribute) {
            case "rain" -> "Current rainfall intensity (0.0 = dry, 1.0 = heavy rain)";
            case "windx" -> "Wind direction and speed on X-axis";
            case "windy" -> "Wind direction and speed on Y-axis";
            case "temp" -> "Current temperature (0.0 = freezing, 1.0 = scorching)";
            default -> "Unknown weather attribute";
        };
    }
}