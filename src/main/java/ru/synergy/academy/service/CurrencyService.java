package ru.synergy.academy.service;

import org.apache.hc.client5.http.fluent.Request;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;

public class CurrencyService {
    private static final String API_URL = "https://api.exchangerate.host/latest?base=RUB";

    public static double getUsdRate() {
        try {
            String response = Request.get(API_URL).execute().returnContent().asString();
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();
            JsonObject rates = json.getAsJsonObject("rates");
            if (rates != null && rates.has("USD")) {
                return rates.get("USD").getAsDouble();
            }
            return 0.011;
        } catch (IOException e) {
            System.err.println("API недоступен: " + e.getMessage());
            return 0.011;
        }
    }
}