package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.repository.ExerciseRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminExamsViewModel extends ViewModel {
    
    public enum SortType { NAME_ASC, NAME_DESC, NEWEST, TYPE }
    
    private final ExerciseRepository exerciseRepository;
    private final MediatorLiveData<List<ExerciseEntity>> filteredExercises = new MediatorLiveData<>();
    private final MutableLiveData<Filter> currentFilter = new MutableLiveData<>(new Filter());
    private final MutableLiveData<SortType> currentSort = new MutableLiveData<>(SortType.NAME_ASC);
    private LiveData<List<ExerciseEntity>> allExercises;

    @Inject
    public AdminExamsViewModel(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
        this.allExercises = exerciseRepository.getAllExercises();

        filteredExercises.addSource(allExercises, exercises -> applyFilterAndSort());
        filteredExercises.addSource(currentFilter, filter -> applyFilterAndSort());
        filteredExercises.addSource(currentSort, sort -> applyFilterAndSort());
        
        refresh();
    }

    private void applyFilterAndSort() {
        List<ExerciseEntity> exercises = allExercises.getValue();
        Filter filter = currentFilter.getValue();
        SortType sort = currentSort.getValue();
        
        if (exercises == null) {
            filteredExercises.setValue(new ArrayList<>());
            return;
        }
        
        // Filter
        List<ExerciseEntity> result = new ArrayList<>();
        for (ExerciseEntity exercise : exercises) {
            if (matchesFilter(exercise, filter)) {
                result.add(exercise);
            }
        }
        
        // Sort
        if (sort == null) sort = SortType.NAME_ASC;
        final SortType finalSort = sort;
        Collections.sort(result, (e1, e2) -> {
            switch (finalSort) {
                case NAME_ASC:
                    String t1 = e1.getTitle() != null ? e1.getTitle() : "";
                    String t2 = e2.getTitle() != null ? e2.getTitle() : "";
                    return t1.compareToIgnoreCase(t2);
                case NAME_DESC:
                    String td1 = e1.getTitle() != null ? e1.getTitle() : "";
                    String td2 = e2.getTitle() != null ? e2.getTitle() : "";
                    return td2.compareToIgnoreCase(td1);
                case NEWEST:
                    // Sort by ID (assuming IDs are time-based or sequential)
                    String id1 = e1.getId() != null ? e1.getId() : "";
                    String id2 = e2.getId() != null ? e2.getId() : "";
                    return id2.compareTo(id1);
                case TYPE:
                    String type1 = e1.getType() != null ? e1.getType() : "";
                    String type2 = e2.getType() != null ? e2.getType() : "";
                    return type1.compareToIgnoreCase(type2);
                default:
                    return 0;
            }
        });
        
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

    public void addExercise(ExerciseEntity exercise) {
        exerciseRepository.addExercise(exercise);
    }

    public void updateExercise(ExerciseEntity exercise) {
        exerciseRepository.updateExercise(exercise);
    }

    public void deleteExercise(ExerciseEntity exercise) {
        exerciseRepository.deleteExercise(exercise);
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
    
    public void setSortType(SortType sort) {
        currentSort.setValue(sort);
    }

    public void refresh() {
        exerciseRepository.syncAllExercises();
    }
    
    static class Filter {
        String type = "ALL";
        String query = "";
    }
}
