package com.example.ailanguagemaster.domain.usecase;

import com.example.ailanguagemaster.data.model.Mastery;
import com.example.ailanguagemaster.data.repository.MasteryRepository;
import com.example.ailanguagemaster.util.BKTEngine;
import com.google.android.gms.tasks.Task;

import javax.inject.Inject;

public class UpdateMasteryUseCase {
    private final MasteryRepository masteryRepository;

    @Inject
    public UpdateMasteryUseCase(MasteryRepository masteryRepository) {
        this.masteryRepository = masteryRepository;
    }

    public Task<Void> execute(Mastery currentMastery, boolean isCorrect) {
        Mastery updatedMastery = BKTEngine.updateMastery(currentMastery, isCorrect);
        return masteryRepository.updateMastery(updatedMastery);
    }
}
