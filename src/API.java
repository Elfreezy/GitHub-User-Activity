import org.json.JSONArray;
import org.json.JSONObject;

public class API {
    final static String SOURCE = "https://api.github.com";

    public String getUrlUserActivity(String username) {
        return SOURCE + "/users/" + username.toLowerCase() + "/events";
    }

    private static String getMessage(JSONObject jo) {
        String resultString = "";
        JSONObject payload = jo.getJSONObject("payload");

        if (payload != null && payload.has("commits")) {
            JSONArray commits = payload.getJSONArray("commits");

            for (Object objLoop : commits) {
                if (objLoop instanceof JSONObject) {
                    JSONObject joLoop = (JSONObject)objLoop;
                    if (joLoop.has("message")) {
                        resultString = joLoop.get("message").toString();
                        break;
                    }
                }
            }
        }
        return resultString;
    }

    private static void appendActivityTypeToStringBuilder(StringBuilder sb, JSONObject jo, String activity) {
        JSONObject repo = jo.getJSONObject("repo");

        if (repo != null && repo.get("name") != null) {
            sb.append(activity);
            sb.append(" ");
            sb.append(repo.get("name"));
            sb.append("\n");
        }
    }


    public void parseGitResponse(String response) {
        StringBuilder sb = new StringBuilder();
        JSONArray ja = new JSONArray(response);

        for(Object joLoop : ja) {
            if (joLoop instanceof JSONObject) {
                JSONObject jo = (JSONObject) joLoop;
                String eventType = jo.get("type").toString();

                switch (eventType) {
                    case "CreateEvent": {
                        API.appendActivityTypeToStringBuilder(sb, jo, "Created");
                        break;
                    }
                    case "DeleteEvent": {
                        API.appendActivityTypeToStringBuilder(sb, jo, "Deleted");
                        break;
                    }
                    case "PushEvent": {
                        API.appendActivityTypeToStringBuilder(sb, jo, "Pushed commit \"" + API.getMessage(jo) + "\" to");
                        break;
                    }
                    case "WatchEvent": {
                        API.appendActivityTypeToStringBuilder(sb, jo, "Starred");
                        break;
                    }
                }
            }
        }

        if (!sb.isEmpty()) {
            System.out.println(sb);
        }

    }

    public static void main(String[] args) {
        System.out.println(SOURCE);
    }
}