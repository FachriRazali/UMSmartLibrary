package com.um.smartlibrary.ai;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Retrofit endpoint for Google Gemini API (generateContent).
 */
public interface GeminiApiService {
    @POST("v1beta/models/gemini-2.0-flash:generateContent")
    Call<JsonObject> generateContent(
            @Query("key") String apiKey,
            @Body JsonObject requestBody
    );
}
