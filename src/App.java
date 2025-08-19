import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URI;

public class App {

    public static void main(String[] args) {

        if (args.length == 2 && args[0].equals("github-activity")) {
            String username = args[1];
            API api = new API();
            try {
                URL url = new URI(api.getUrlUserActivity(username)).toURL();
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                if (connection.getResponseCode() >= 200 && connection.getResponseCode() < 300) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String inputLine;
                    StringBuilder content = new StringBuilder();
                    while ((inputLine = in.readLine()) != null) {
                        content.append(inputLine);
                    }
                    api.parseGitResponse(String.valueOf(content));
                    in.close();
                } else {
                    System.out.println("Status not 200");
                }
                connection.disconnect();
            }
            catch (Exception ex) {
                System.out.println(ex.getMessage());
            }

        } else {
            System.out.println("Unknown command. Use: github-activity <username>");
        }
    }
}
