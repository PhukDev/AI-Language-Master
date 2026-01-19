package com.example.ailanguagemaster.util;

import com.example.ailanguagemaster.data.model.Mastery;
import com.example.ailanguagemaster.data.model.SkillTag;
import com.google.firebase.Timestamp;

import java.util.Date;

public class BKTEngine {
    // Standard BKT parameters (can be adjusted per skill tag)
    private static final double P_TRANSIT = 0.1; // Probability of learning
    private static final double P_SLIP = 0.1;    // Probability of making a mistake despite knowing
    private static final double P_GUESS = 0.2;   // Probability of guessing correctly without knowing

    /**
     * Updates the mastery probability based on the observed result.
     * 
     * @param currentMastery The current Mastery object.
     * @param isCorrect Whether the user got the exercise right.
     * @return A new Mastery object with updated probability.
     */
    public static Mastery updateMastery(Mastery currentMastery, boolean isCorrect) {
        double pL = currentMastery.getProbability();
        double pLGivenObs;

        if (isCorrect) {
            // P(L|Correct) = (P(L) * (1 - P(Slip))) / (P(L) * (1 - P(Slip)) + (1 - P(L)) * P(Guess))
            pLGivenObs = (pL * (1 - P_SLIP)) / (pL * (1 - P_SLIP) + (1 - pL) * P_GUESS);
        } else {
            // P(L|Incorrect) = (P(L) * P(Slip)) / (P(L) * P(Slip) + (1 - P(L)) * (1 - P(Guess)))
            pLGivenObs = (pL * P_SLIP) / (pL * P_SLIP + (1 - pL) * (1 - P_GUESS));
        }

        // New P(L) = P(L|Obs) + (1 - P(L|Obs)) * P(Transit)
        double newPL = pLGivenObs + (1 - pLGivenObs) * P_TRANSIT;

        return new Mastery(
            currentMastery.getUserId(),
            currentMastery.getSkillTagId(),
            newPL,
            new Timestamp(new Date())
        );
    }

    public static Mastery initializeMastery(String userId, String skillTagId, double initialProb) {
        return new Mastery(userId, skillTagId, initialProb, new Timestamp(new Date()));
    }
}
