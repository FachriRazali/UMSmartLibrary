package com.um.smartlibrary.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.um.smartlibrary.BuildConfig;
import com.um.smartlibrary.data.model.StudyPreferences;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.data.model.ZoneRecommendation;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Hybrid AI recommender: uses Google Gemini API via Retrofit when {@code BuildConfig.GEMINI_API_KEY}
 * is configured, and gracefully falls back to {@link LocalHeuristicRecommender} offline or on error.
 */
public class GeminiAiRecommender implements StudySpaceRecommender {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";
    private static final String PLACEHOLDER_KEY = "YOUR_GEMINI_API_KEY_HERE";

    private final LocalHeuristicRecommender localFallback = new LocalHeuristicRecommender();
    private final GeminiApiService apiService;

    public GeminiAiRecommender() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.apiService = retrofit.create(GeminiApiService.class);
    }

    public static boolean isGeminiConfigured() {
        String key = BuildConfig.GEMINI_API_KEY;
        return key != null && !key.trim().isEmpty() && !PLACEHOLDER_KEY.equals(key);
    }

    @Override
    public void recommend(List<StudyZone> zones, StudyPreferences preferences,
                          StudySpaceRecommender.Callback callback) {
        List<ZoneRecommendation> baseline = localFallback.scoreZones(zones, preferences);
        if (!isGeminiConfigured() || baseline.isEmpty()) {
            callback.onResult(baseline, false);
            return;
        }

        JsonObject body = buildPromptBody(baseline, preferences);
        apiService.generateContent(BuildConfig.GEMINI_API_KEY, body).enqueue(new retrofit2.Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String aiTip = extractText(response.body());
                    if (aiTip != null && !aiTip.isEmpty()) {
                        ZoneRecommendation top = baseline.get(0);
                        baseline.set(0, new ZoneRecommendation(top.getZone(), top.getScore(), aiTip));
                        callback.onResult(baseline, true);
                        return;
                    }
                }
                callback.onResult(baseline, false);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onResult(baseline, false);
            }
        });
    }

    private JsonObject buildPromptBody(List<ZoneRecommendation> topZones, StudyPreferences prefs) {
        StringBuilder sb = new StringBuilder();
        sb.append("In one concise sentence (max 18 words), explain why ")
          .append(topZones.get(0).getZone().getName())
          .append(" (").append(topZones.get(0).getZone().getAvailableSeats()).append(" seats free, ")
          .append(topZones.get(0).getZone().getNoiseLevel()).append(" noise) ")
          .append("fits a student wanting ").append(prefs.getNoiseLevel()).append(" study")
          .append(prefs.isNeedsPowerOutlet() ? " with power outlets." : ".");

        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", sb.toString());

        JsonArray parts = new JsonArray();
        parts.add(textPart);

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject root = new JsonObject();
        root.add("contents", contents);
        return root;
    }

    private String extractText(JsonObject root) {
        try {
            return root.getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString().trim();
        } catch (Exception e) {
            return null;
        }
    }
}
