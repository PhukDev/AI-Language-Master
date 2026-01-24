package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.local.SkillTagEntity;
import com.example.ailanguagemaster.data.repository.SkillTagRepository;
import com.google.android.gms.tasks.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminSkillTagsViewModel extends ViewModel {
    
    public enum SortType { NAME_ASC, NAME_DESC, TYPE, WEIGHT }
    
    private final SkillTagRepository skillTagRepository;
    private final MutableLiveData<String> filterType = new MutableLiveData<>("ALL");
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<SortType> sortType = new MutableLiveData<>(SortType.NAME_ASC);

    private final MediatorLiveData<List<SkillTagEntity>> skillTags = new MediatorLiveData<>();
    private LiveData<List<SkillTagEntity>> allTagsLiveData;

    @Inject
    public AdminSkillTagsViewModel(SkillTagRepository skillTagRepository) {
        this.skillTagRepository = skillTagRepository;
        
        allTagsLiveData = skillTagRepository.getAllSkillTags();
        
        skillTags.addSource(allTagsLiveData, tags -> applyFilterAndSort());
        skillTags.addSource(filterType, type -> applyFilterAndSort());
        skillTags.addSource(searchQuery, query -> applyFilterAndSort());
        skillTags.addSource(sortType, sort -> applyFilterAndSort());
        
        skillTagRepository.syncSkillTags();
    }

    private void applyFilterAndSort() {
        List<SkillTagEntity> allTags = allTagsLiveData.getValue();
        String type = filterType.getValue();
        String query = searchQuery.getValue();
        SortType sort = sortType.getValue();
        
        if (allTags == null) {
            skillTags.setValue(new ArrayList<>());
            return;
        }

        // Filter
        List<SkillTagEntity> filtered = new ArrayList<>();
        for (SkillTagEntity tag : allTags) {
            boolean matchesType = type == null || type.equals("ALL") || tag.getSkillType().equalsIgnoreCase(type);
            boolean matchesSearch = query == null || query.isEmpty() || tag.getName().toLowerCase().contains(query.toLowerCase());
            
            if (matchesType && matchesSearch) {
                filtered.add(tag);
            }
        }
        
        // Sort
        if (sort == null) sort = SortType.NAME_ASC;
        final SortType finalSort = sort;
        Collections.sort(filtered, (t1, t2) -> {
            switch (finalSort) {
                case NAME_ASC:
                    return t1.getName().compareToIgnoreCase(t2.getName());
                case NAME_DESC:
                    return t2.getName().compareToIgnoreCase(t1.getName());
                case TYPE:
                    return t1.getSkillType().compareToIgnoreCase(t2.getSkillType());
                case WEIGHT:
                    return Double.compare(t2.getBktWeight(), t1.getBktWeight()); // Desc
                default:
                    return 0;
            }
        });
        
        skillTags.setValue(filtered);
    }

    public LiveData<List<SkillTagEntity>> getSkillTags() {
        return skillTags;
    }

    public void setFilterType(String type) {
        filterType.setValue(type);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }
    
    public void setSortType(SortType sort) {
        sortType.setValue(sort);
    }

    public void refresh() {
        skillTagRepository.syncSkillTags();
    }

    public Task<Void> addSkillTag(SkillTagEntity skillTag) {
        return skillTagRepository.addSkillTag(skillTag);
    }

    public Task<Void> updateSkillTag(SkillTagEntity skillTag) {
        return skillTagRepository.updateSkillTag(skillTag);
    }

    public Task<Void> deleteSkillTag(SkillTagEntity skillTag) {
        return skillTagRepository.deleteSkillTag(skillTag);
    }
}
