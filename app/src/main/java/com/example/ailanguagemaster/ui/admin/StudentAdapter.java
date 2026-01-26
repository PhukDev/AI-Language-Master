package com.example.ailanguagemaster.ui.admin;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import com.google.firebase.firestore.FirebaseFirestore;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.databinding.ItemAdminStudentBinding;

public class StudentAdapter extends ListAdapter<User, StudentAdapter.StudentViewHolder> {
    
    private final OnStudentActionListener listener;

    public interface OnStudentActionListener {
        void onView(User user);
        void onEdit(User user);
        void onBlock(User user);
    }

    public StudentAdapter(OnStudentActionListener listener) {
        super(new DiffUtil.ItemCallback<User>() {
            @Override
            public boolean areItemsTheSame(@NonNull User oldItem, @NonNull User newItem) {
                return oldItem.getUid().equals(newItem.getUid());
            }

            @Override
            public boolean areContentsTheSame(@NonNull User oldItem, @NonNull User newItem) {
                return oldItem.getEmail().equals(newItem.getEmail()) &&
                       oldItem.getRole().equals(newItem.getRole()) &&
                       (oldItem.getDisplayName() != null ? oldItem.getDisplayName() : "").equals(newItem.getDisplayName()) &&
                       (oldItem.getStatus() != null ? oldItem.getStatus() : "").equals(newItem.getStatus());
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminStudentBinding binding = ItemAdminStudentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StudentViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminStudentBinding binding;
        private final OnStudentActionListener listener;

        public StudentViewHolder(ItemAdminStudentBinding binding, OnStudentActionListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        public void bind(User user) {
            binding.tvStudentName.setText(user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : "Unnamed User");
            binding.tvStudentEmail.setText(user.getEmail());
            
            // Status chip
            boolean isLocked = user.isLocked();
            binding.chipStatus.setText(isLocked ? "LOCKED" : "ACTIVE");
            binding.chipStatus.setChipBackgroundColorResource(isLocked ? android.R.color.holo_red_dark : android.R.color.holo_green_dark);
            
            // Click listeners for action buttons
            binding.btnView.setOnClickListener(v -> listener.onView(user));
            binding.btnEdit.setOnClickListener(v -> listener.onEdit(user));
            binding.btnBlock.setOnClickListener(v -> listener.onBlock(user));
            
            // Use different icon for block button if already locked
            binding.btnBlock.setImageResource(isLocked ? R.drawable.ic_lock_open : R.drawable.ic_block);
            
            // Load profile image from Firestore Base64
            loadProfileImage(user.getUid());

            // 3-dot menu button with PopupMenu
            binding.btnMenu.setOnClickListener(v -> {
                ContextThemeWrapper wrapper = new ContextThemeWrapper(itemView.getContext(), R.style.DarkPopupTheme);
                PopupMenu popup = new PopupMenu(wrapper, v);
                popup.inflate(R.menu.menu_student_actions);
                
                // Update lock/unlock text based on current status
                popup.getMenu().findItem(R.id.action_toggle_lock)
                        .setTitle(isLocked ? "Mở khóa" : "Khóa");
                
                popup.setOnMenuItemClickListener(item -> {
                    int id = item.getItemId();
                    if (id == R.id.action_view) {
                        listener.onView(user);
                        return true;
                    } else if (id == R.id.action_edit) {
                        listener.onEdit(user);
                        return true;
                    } else if (id == R.id.action_toggle_lock) {
                        listener.onBlock(user);
                        return true;
                    }
                    return false;
                });
                popup.show();
            });
        }
        
        private void loadProfileImage(String userId) {
            if (userId == null || userId.isEmpty()) {
                binding.ivAvatar.setImageResource(android.R.drawable.ic_menu_gallery);
                return;
            }
            
            FirebaseFirestore.getInstance().collection("users").document(userId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.contains("profileImageBase64")) {
                        String base64 = doc.getString("profileImageBase64");
                        if (base64 != null && !base64.isEmpty()) {
                            try {
                                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                                if (bitmap != null) {
                                    binding.ivAvatar.setImageBitmap(bitmap);
                                }
                            } catch (Exception e) {
                                binding.ivAvatar.setImageResource(android.R.drawable.ic_menu_gallery);
                            }
                        }
                    }
                });
        }
    }
}
