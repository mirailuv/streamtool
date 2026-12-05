package streamtool;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import common.Api;

public class LeagueApi {
    public static JSONObject getStandings(int leagueNumber, int weekNumber) {
        File dlFile = Paths.get("download.json").toFile();
        JSONArray a;

        try {
            BufferedInputStream in = new BufferedInputStream(new URI("https://cautious-ox-332.convex.site/api/weeks/standings?weekNumber=" + weekNumber + "&leagueTier=" + leagueNumber).toURL().openStream());
            FileOutputStream out = new FileOutputStream(dlFile);
            byte dataBuffer[] = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(dataBuffer, 0, 1024)) != -1) {
                out.write(dataBuffer, 0, bytesRead);
            }
            out.close();

        a = Api.readJSONArray(dlFile);

        } catch (IOException e) {
            System.out.println("IOException");
            return null;
        } catch (URISyntaxException e) {
            System.out.println("URISyntaxException");
            return null;
        } catch (JSONException e) {
            System.out.println("JSONException");
            return null;
        }

        JSONObject current = new JSONObject();
        JSONObject mw = new JSONObject();

        current.put("league", leagueNumber);
        current.put("week", weekNumber);

        mw.put("league", leagueNumber);
        mw.put("week", weekNumber);

        JSONArray players = new JSONArray();
        ArrayList<JSONObject> playersMw = new ArrayList<>();

        int prom = 0;
        int dem = 0;

        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            JSONObject p = new JSONObject();
            if (o != null) {
                String s = o.optString("movement", "");
                if (s.equals("promoted")) prom++;
                if (s.equals("demoted")) dem++;

                p.put("name", o.optString("name", "UNKNOWN PLAYER"));
                p.put("points", o.optInt("totalPoints"));
                
                DecimalFormat formatter = new DecimalFormat("#0.0", DecimalFormatSymbols.getInstance( Locale.ENGLISH ));
                p.put("perfRounded", formatter.format(o.optDouble("currentPercentage", 200.0)) + "%");
                p.put("perfMulti", formatter.format(o.optDouble("averagePercentage", 200.0)) + "%");

                p.put("avgPerf", o.optDouble("averagePercentage", 200.0));

                int average = (int) Math.round(o.optDouble("averageTimeMs", 0.0));

                int avgMin = average / 60000;
                int avgSec = (average / 1000) - (avgMin * 60);
                int avgMs = average - (avgMin * 60000) - (avgSec * 1000);

                String avgMinStr, avgSecStr, avgMsStr;
                if (avgMin < 10) avgMinStr = "0" + avgMin; else avgMinStr = "" + avgMin;
                if (avgSec < 10) avgSecStr = "0" + avgSec; else avgSecStr = "" + avgSec;
                if (avgMs < 10) avgMsStr = "00" + avgMs; else if (avgMs < 100) avgMsStr = "0" + avgMs; else avgMsStr = "" + avgMs;

                String avgStr = avgMinStr + ":" + avgSecStr + "." + avgMsStr;

                p.put("average", avgStr);
                p.put("averageMs", average);

                if (!p.getString("perfRounded").equals("200.0%")) {
                    players.put(p);
                    playersMw.add(p);
                }
            }
        }

        current.put("promotions", prom);
        mw.put("promotions", prom);
        current.put("demotions", dem);
        mw.put("demotions", dem);
        mw.put("initial", false);

        playersMw.sort(new Comparator<JSONObject>() {
            public int compare(JSONObject a, JSONObject b) {
                if (a.optString("perfRounded", "").equals("100.0%")) return -1;
                if (b.optString("perfRounded", "").equals("100.0%")) return 1;

                Double xa = a.optDouble("avgPerf", 200.0);
                Double xb = b.optDouble("avgPerf", 200.0);

                if (xa > xb) return -1;
                if (xb > xa) return 1;
                return 0;
            }
        });

        JSONArray playersMwJ = new JSONArray();
        for (int i = 0; i < playersMw.size(); i++) playersMwJ.put(playersMw.get(i));

        current.put("players", players);
        mw.put("players", playersMwJ);

        JSONObject result = new JSONObject();

        result.put("current", current);
        result.put("mw", mw);
        return result;
    }
}
