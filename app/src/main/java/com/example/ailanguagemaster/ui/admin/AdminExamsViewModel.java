package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.repository.ExerciseRepository;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminExamsViewModel extends ViewModel {
    private final ExerciseRepository exerciseRepository;
    private final MediatorLiveData<List<ExerciseEntity>> filteredExercises = new MediatorLiveData<>();
    private final MutableLiveData<Filter> currentFilter = new MutableLiveData<>(new Filter());
    private LiveData<List<ExerciseEntity>> allExercises;

    @Inject
    public AdminExamsViewModel(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
        this.allExercises = exerciseRepository.getAllExercises();

        filteredExercises.addSource(allExercises, exercises -> combineDataAndFilter(exercises, currentFilter.getValue()));
        filteredExercises.addSource(currentFilter, filter -> combineDataAndFilter(allExercises.getValue(), filter));
        
        refresh();
    }

    private void combineDataAndFilter(List<ExerciseEntity> exercises, Filter filter) {
        if (exercises == null) {
            filteredExercises.setValue(new ArrayList<>());
            return;
        }
        
        List<ExerciseEntity> result = new ArrayList<>();
        for (ExerciseEntity exercise : exercises) {
            if (matchesFilter(exercise, filter)) {
                result.add(exercise);
            }
        }
        filteredExercises.setValue(result);
    }

    private boolean matchesFilter(ExerciseEntity exercise, Filter filter) {
        if (filter == null) return true;
        
        // Type filter
        if (filter.type != null && !filter.type.isEmpty() && !filter.type.equals("ALL")) {
            if (!exercise.getType().equalsIgnoreCase(filter.type)) return false;
        }
        
        // Search query
        if (filter.query != null && !filter.query.isEmpty()) {
            String q = filter.query.toLowerCase();
            return (exercise.getTitle() != null && exercise.getTitle().toLowerCase().contains(q)) ||
                   (exercise.getId() != null && exercise.getId().toLowerCase().contains(q));
        }
        
        return true;
    }

    public LiveData<List<ExerciseEntity>> getExercises() {
        return filteredExercises;
    }

    public void setTypeFilter(String type) {
        Filter f = currentFilter.getValue();
        if (f == null) f = new Filter();
        f.type = type;
        currentFilter.setValue(f);
    }

    public void setSearchQuery(String query) {
        Filter f = currentFilter.getValue();
        if (f == null) f = new Filter();
        f.query = query;
        currentFilter.setValue(f);
    }

    public void refresh() {
        exerciseRepository.syncAllExercises();
    }
    
    static class Filter {
        String type = "ALL";
        String query = "";
    }
}
