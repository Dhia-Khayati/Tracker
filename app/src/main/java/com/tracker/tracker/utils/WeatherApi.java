package com.tracker.tracker.utils;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class WeatherApi {

    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=48.8566&longitude=2.3522&current_weather=true";

    public interface WeatherCallback {
        void onResult(boolean isRaining);
        void onError(Exception e);
    }

    public static void checkRain(WeatherCallback callback) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(API_URL)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onError(e));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseData = response.body().string();
                        JSONObject json = new JSONObject(responseData);
                        JSONObject current = json.getJSONObject("current_weather");
                        int weatherCode = current.getInt("weathercode");
                        
                        // WMO Weather codes: 51, 53, 55 (Drizzle), 61, 63, 65 (Rain), 80, 81, 82 (Rain showers)
                        boolean isRaining = (weatherCode >= 51 && weatherCode <= 65) || (weatherCode >= 80 && weatherCode <= 82);
                        
                        new Handler(Looper.getMainLooper()).post(() -> callback.onResult(isRaining));
                    } catch (Exception e) {
                        Log.e("WeatherApi", "Error parsing weather data", e);
                        new Handler(Looper.getMainLooper()).post(() -> callback.onError(e));
                    }
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> callback.onError(new Exception("Response not successful")));
                }
            }
        });
    }
}
