package org.example;

import com.nandbox.bots.api.Nandbox;
import com.nandbox.bots.api.NandboxClient;
import com.nandbox.bots.api.data.*;
import com.nandbox.bots.api.inmessages.*;
import com.nandbox.bots.api.outmessages.*;
import com.nandbox.bots.api.util.*;
import com.nandbox.bots.api.test.*;

import net.minidev.json.*;
import net.minidev.json.parser.JSONParser;

import org.example.CallbackAdapter;
import java.io.FileInputStream;
import java.io.IOException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ExtensionCustomLogic extends CallbackAdapter {
    private Nandbox.Api api;

    private static final String TOKEN = "90091783789179192:0:yw1HXsivChBLcL1qq3l4sH7z6yHpK6";

    private static final String API_BASE_URL = "https://openweathermap.org/api";
    private static final String WEATHER_PATH = "/data/2.5/weather";
    private static final String API_KEY = "123456789";

    private static final long CACHE_TTL_MS = 2L * 60L * 1000L;
    private final Map cache = new HashMap();

    public static void main(String[] args) throws Exception {
        NandboxClient client = NandboxClient.get();
        client.connect(TOKEN, new ExtensionCustomLogic());
    }

    @Override
    public void onConnect(Nandbox.Api api) {
        this.api = api;
    }

    @Override
    public void onReceive(IncomingMessage incomingMsg) {
        if (incomingMsg == null || incomingMsg.getChat() == null || incomingMsg.getFrom() == null) {
            return;
        }

        String chatId = incomingMsg.getChat().getId();
        String text = incomingMsg.getText();
        String reference = Utils.getUniqueId();
        String userId = incomingMsg.getFrom().getId();
        String appId = incomingMsg.getAppId();
        Integer chatSettings = incomingMsg.getChatSettings();

        if (text == null) {
            return;
        }

        String trimmed = text.trim();
        if (trimmed.length() == 0) {
            return;
        }

        try {
            if (equalsIgnoreCase(trimmed, "/start") || equalsIgnoreCase(trimmed, "start")) {
                sendText(chatId,
                        "Your instant weather guide.\n\nCommands:\n" +
                        "- /weather <city>\n" +
                        "- /weather <city>,<country_code> (e.g. /weather Paris,FR)\n" +
                        "- /help",
                        reference, userId, chatSettings, appId);
                return;
            }

            if (equalsIgnoreCase(trimmed, "/help") || equalsIgnoreCase(trimmed, "help")) {
                sendText(chatId,
                        "Usage:\n" +
                        "/weather <city>\n" +
                        "/weather <city>,<country_code>\n\nExamples:\n" +
                        "/weather London\n" +
                        "/weather Berlin,DE",
                        reference, userId, chatSettings, appId);
                return;
            }

            if (startsWithIgnoreCase(trimmed, "/weather")) {
                String query = trimmed.substring(8).trim();
                if (query.length() == 0) {
                    sendText(chatId, "Please provide a city name. Example: /weather London", reference, userId, chatSettings, appId);
                    return;
                }

                WeatherResult result = getCurrentWeather(query);
                if (result == null) {
                    sendText(chatId, "Sorry, I couldn't fetch the weather right now. Please try again later.", reference, userId, chatSettings, appId);
                    return;
                }

                sendText(chatId, formatWeather(result), reference, userId, chatSettings, appId);
                return;
            }

            sendText(chatId,
                    "I can help with current weather. Try: /weather <city> or /help",
                    reference, userId, chatSettings, appId);

        } catch (Exception e) {
            try {
                sendText(chatId, "An error occurred while processing your request.", Utils.getUniqueId(), userId, chatSettings, appId);
            } catch (Exception ignore) {
            }
        }
    }

    @Override
    public void onReceive(JSONObject obj) {
        if (obj == null) {
            return;
        }
        Object t = obj.get("text");
        Object chat = obj.get("chat");
        if (t != null || chat != null) {
            return;
        }
    }

    @Override
    public void onClose() {
    }

    @Override
    public void onError() {
    }

    @Override
    public void onChatMenuCallBack(ChatMenuCallback chatMenuCallback) {
    }

    @Override
    public void onInlineMessageCallback(InlineMessageCallback inlineMsgCallback) {
    }

    @Override
    public void onMessagAckCallback(MessageAck msgAck) {
    }

    @Override
    public void onUserJoinedBot(User user) {
    }

    @Override
    public void onChatMember(ChatMember chatMember) {
    }

    @Override
    public void onChatAdministrators(ChatAdministrators chatAdministrators) {
    }

    @Override
    public void userStartedBot(User user) {
    }

    @Override
    public void onMyProfile(User user) {
    }

    @Override
    public void onProductDetail(ProductItemResponse productItem) {
    }

    @Override
    public void onCollectionProduct(GetProductCollectionResponse collectionProduct) {
    }

    @Override
    public void listCollectionItemResponse(ListCollectionItemResponse collections) {
    }

    @Override
    public void onUserDetails(User user, String appId) {
    }

    @Override
    public void userStoppedBot(User user) {
    }

    @Override
    public void userLeftBot(User user) {
    }

    @Override
    public void permanentUrl(PermanentUrl permenantUrl) {
    }

    @Override
    public void onChatDetails(Chat chat, String appId) {
    }

    @Override
    public void onInlineSearh(InlineSearch inlineSearch) {
    }

    @Override
    public void onBlackListPattern(com.nandbox.bots.api.inmessages.Pattern pattern) {
    }

    @Override
    public void onWhiteListPattern(com.nandbox.bots.api.inmessages.Pattern pattern) {
    }

    @Override
    public void onBlackList(BlackList blackList) {
    }

    @Override
    public void onDeleteBlackList(List_ak blackList) {
    }

    @Override
    public void onWhiteList(WhiteList whiteList) {
    }

    @Override
    public void onDeleteWhiteList(List_ak whiteList) {
    }

    @Override
    public void onScheduleMessage(IncomingMessage incomingScheduleMsg) {
    }

    @Override
    public void onWorkflowDetails(WorkflowDetails workflowDetails) {
    }

    @Override
    public void onCreateChat(Chat chat) {
    }

    @Override
    public void onMenuCallBack(MenuCallback menuCallback) {
    }

    private void sendText(String chatId, String message, String reference, String userId, Integer chatSettings, String appId) throws Exception {
        api.sendText(
                chatId,
                message,
                reference,
                null,
                userId,
                0,
                false,
                chatSettings,
                null,
                null,
                null,
                appId
        );
    }

    private WeatherResult getCurrentWeather(String query) throws Exception {
        String cacheKey = normalizeQuery(query);
        CachedWeather cached = (CachedWeather) cache.get(cacheKey);
        long now = System.currentTimeMillis();
        if (cached != null && (now - cached.timestamp) <= CACHE_TTL_MS) {
            return cached.result;
        }

        String q = query.trim();
        String urlStr = API_BASE_URL + WEATHER_PATH + "?q=" + URLEncoder.encode(q, "UTF-8") + "&appid=" + URLEncoder.encode(API_KEY, "UTF-8") + "&units=metric";
        HttpURLConnection conn = null;
        InputStream in = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(12000);
            conn.setUseCaches(false);
            conn.setRequestProperty("Accept", "application/json");

            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                in = conn.getInputStream();
            } else {
                in = conn.getErrorStream();
                if (in == null) {
                    return null;
                }
            }

            String body = readAll(in);
            if (body == null || body.trim().length() == 0) {
                return null;
            }

            JSONParser parser = new JSONParser(JSONParser.MODE_PERMISSIVE);
            Object parsed = parser.parse(body);
            if (!(parsed instanceof JSONObject)) {
                return null;
            }
            JSONObject obj = (JSONObject) parsed;

            WeatherResult result = parseWeather(obj);
            if (result != null) {
                cache.put(cacheKey, new CachedWeather(result, now));
            }
            return result;
        } finally {
            if (in != null) {
                try { in.close(); } catch (Exception ignore) {}
            }
            if (conn != null) {
                try { conn.disconnect(); } catch (Exception ignore) {}
            }
        }
    }

    private WeatherResult parseWeather(JSONObject obj) {
        if (obj == null) {
            return null;
        }

        Object cod = obj.get("cod");
        if (cod != null) {
            String codStr = String.valueOf(cod);
            if (!"200".equals(codStr)) {
                return null;
            }
        }

        String name = toStr(obj.get("name"));
        String country = null;
        JSONObject sys = asObject(obj.get("sys"));
        if (sys != null) {
            country = toStr(sys.get("country"));
        }

        JSONObject main = asObject(obj.get("main"));
        if (main == null) {
            return null;
        }

        Double temp = toDouble(main.get("temp"));
        Integer humidity = toInt(main.get("humidity"));

        Double windSpeed = null;
        JSONObject wind = asObject(obj.get("wind"));
        if (wind != null) {
            windSpeed = toDouble(wind.get("speed"));
        }

        String description = null;
        Object wArr = obj.get("weather");
        if (wArr instanceof JSONArray) {
            JSONArray arr = (JSONArray) wArr;
            if (arr.size() > 0 && arr.get(0) instanceof JSONObject) {
                description = toStr(((JSONObject) arr.get(0)).get("description"));
            }
        }

        if (temp == null) {
            return null;
        }

        WeatherResult r = new WeatherResult();
        r.city = name;
        r.country = country;
        r.tempC = temp;
        r.humidity = humidity;
        r.description = description;
        r.windSpeed = windSpeed;
        r.fetchedAt = new Date();
        return r;
    }

    private String formatWeather(WeatherResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Weather");
        if (r.city != null && r.city.length() > 0) {
            sb.append(" in ").append(r.city);
            if (r.country != null && r.country.length() > 0) {
                sb.append(", ").append(r.country);
            }
        }
        sb.append(":\n");
        if (r.description != null && r.description.length() > 0) {
            sb.append("- Conditions: ").append(capitalize(r.description)).append("\n");
        }
        sb.append("- Temperature: ").append(round1(r.tempC)).append(" °C\n");
        if (r.humidity != null) {
            sb.append("- Humidity: ").append(r.humidity).append("%\n");
        }
        if (r.windSpeed != null) {
            sb.append("- Wind: ").append(round1(r.windSpeed)).append(" m/s\n");
        }
        sb.append("\nPowered by OpenWeather.");
        return sb.toString();
    }

    private static String readAll(InputStream in) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private static String normalizeQuery(String q) {
        if (q == null) {
            return "";
        }
        return q.trim().toLowerCase(Locale.ENGLISH);
    }

    private static boolean equalsIgnoreCase(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return a.equalsIgnoreCase(b);
    }

    private static boolean startsWithIgnoreCase(String a, String prefix) {
        if (a == null || prefix == null) {
            return false;
        }
        if (a.length() < prefix.length()) {
            return false;
        }
        return a.substring(0, prefix.length()).equalsIgnoreCase(prefix);
    }

    private static JSONObject asObject(Object o) {
        if (o instanceof JSONObject) {
            return (JSONObject) o;
        }
        return null;
    }

    private static String toStr(Object o) {
        if (o == null) {
            return null;
        }
        return String.valueOf(o);
    }

    private static Double toDouble(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof Number) {
            return new Double(((Number) o).doubleValue());
        }
        try {
            return Double.valueOf(String.valueOf(o));
        } catch (Exception e) {
            return null;
        }
    }

    private static Integer toInt(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof Number) {
            return new Integer(((Number) o).intValue());
        }
        try {
            return Integer.valueOf(String.valueOf(o));
        } catch (Exception e) {
            return null;
        }
    }

    private static String round1(Double d) {
        if (d == null) {
            return "";
        }
        double v = d.doubleValue();
        double r = Math.round(v * 10.0d) / 10.0d;
        String s = String.valueOf(r);
        return s;
    }

    private static String capitalize(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        if (t.length() == 0) {
            return t;
        }
        return t.substring(0, 1).toUpperCase(Locale.ENGLISH) + t.substring(1);
    }

    private static class WeatherResult {
        String city;
        String country;
        Double tempC;
        Integer humidity;
        String description;
        Double windSpeed;
        Date fetchedAt;
    }

    private static class CachedWeather {
        final WeatherResult result;
        final long timestamp;
        CachedWeather(WeatherResult result, long timestamp) {
            this.result = result;
            this.timestamp = timestamp;
        }
    }
}
