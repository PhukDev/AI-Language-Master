package com.example.ailanguagemaster.ui.writing;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.FragmentWritingListBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class WritingTopicListFragment extends Fragment {
    private FragmentWritingListBinding binding;
    private WritingViewModel viewModel;
    private WritingTopicAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWritingListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(WritingViewModel.class);

        binding.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        adapter = new WritingTopicAdapter(exercise -> {
            Bundle args = new Bundle();
            args.putString("exerciseId", exercise.getId());
            Navigation.findNavController(view).navigate(R.id.action_writingTopicListFragment_to_writingFragment, args);
        });

        binding.rvTopics.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvTopics.setAdapter(adapter);

        viewModel.getExercises().observe(getViewLifecycleOwner(), exercises -> {
            if (exercises != null) {
                adapter.submitList(exercises);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
