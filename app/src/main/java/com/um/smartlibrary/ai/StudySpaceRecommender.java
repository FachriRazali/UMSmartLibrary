package com.um.smartlibrary.ai;

import com.um.smartlibrary.data.model.StudyPreferences;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.data.model.ZoneRecommendation;

import java.util.List;

/**
 * Contract for recommending study zones. Implemented by local heuristic scoring
 * and optionally backed by Google Gemini API.
 */
public interface StudySpaceRecommender {

    interface Callback {
        void onResult(List<ZoneRecommendation> recommendations, boolean usedCloudAi);
    }

    void recommend(List<StudyZone> zones, StudyPreferences preferences, Callback callback);
}
