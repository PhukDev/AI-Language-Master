package com.example.ailanguagemaster.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.FragmentDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        boolean isGuest = FirebaseAuth.getInstance().getCurrentUser() == null;
        if (isGuest) {
            binding.tvGreeting.setText("Chào bạn,");
            binding.tvUsername.setText("Khách 👋");
            binding.ivProfile.setImageResource(android.R.drawable.ic_menu_help);
            
            // Show guest banner
            binding.cardGuestBanner.setVisibility(View.VISIBLE);
            binding.btnRegisterPrompt.setOnClickListener(v -> 
                Navigation.findNavController(view).navigate(R.id.action_dashboardFragment_to_registerFragment)
            );
        }

        viewModel.getMasteryList().observe(getViewLifecycleOwner(), masteryList -> 
            binding.masteryRadarView.setData(masteryList, viewModel.getSkillLabels().getValue())
        );

        binding.cardRecWriting.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_dashboardFragment_to_writingTopicListFragment)
        );

        binding.cardRecReading.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_dashboardFragment_to_readingTopicListFragment)
        );

        binding.btnNotifications.setOnClickListener(v -> {
            // Notification logic here
        });

        // Logout logic - pop back stack to login
        // Assuming the logout button is in the profile or elsewhere, 
        // but for now I'll just use the old binding if it exists or remove if not.
        // The mockup doesn't show a logout button on main dashboard, usually it's in Profile (Cá nhân).
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
