package com.example.ailanguagemaster.ui.admin;

import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.data.local.SkillTagEntity;
import com.example.ailanguagemaster.databinding.ItemAdminSkillTagBinding;

public class SkillTagAdapter extends ListAdapter<SkillTagEntity, SkillTagAdapter.ViewHolder> {

    private final OnSkillTagActionListener listener;

    public interface OnSkillTagActionListener {
        void onEdit(SkillTagEntity skillTag);
        void onDelete(SkillTagEntity skillTag);
    }

    protected SkillTagAdapter(OnSkillTagActionListener listener) {
        super(new DiffUtil.ItemCallback<SkillTagEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull SkillTagEntity oldItem, @NonNull SkillTagEntity newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull SkillTagEntity oldItem, @NonNull SkillTagEntity newItem) {
                return oldItem.getName().equals(newItem.getName()) &&
                        oldItem.getSkillType().equals(newItem.getSkillType()) &&
                        oldItem.getBktWeight() == newItem.getBktWeight() &&
                        oldItem.getStatus().equals(newItem.getStatus());
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminSkillTagBinding binding = ItemAdminSkillTagBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminSkillTagBinding binding;

        public ViewHolder(ItemAdminSkillTagBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SkillTagEntity tag) {
            binding.tvSkillName.setText(tag.getName());
            binding.tvSkillMeta.setText(String.format("%s • BKT Weight: %.2f", tag.getSkillType(), tag.getBktWeight()));
            
            // Status
            boolean isActive = "active".equalsIgnoreCase(tag.getStatus());
            binding.tvStatus.setText(tag.getStatus().toUpperCase());
            binding.tvStatus.setBackgroundResource(isActive ? R.drawable.bg_status_active : R.drawable.bg_status_locked);
            binding.tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), 
                    isActive ? R.color.accent_emerald : R.color.accent_red));

            // Icon based on type
            boolean isReading = "READING".equalsIgnoreCase(tag.getSkillType());
            binding.ivIcon.setImageResource(isReading ? R.drawable.ic_menu_book : R.drawable.ic_edit);
            binding.cardIcon.setCardBackgroundColor(isReading ? 0x1A3B82F6 : 0x1A10B981);
            binding.ivIcon.setColorFilter(ContextCompat.getColor(itemView.getContext(),
                    isReading ? R.color.accent_blue : R.color.accent_emerald));

            binding.btnMenu.setOnClickListener(v -> {
                ContextThemeWrapper wrapper = new ContextThemeWrapper(itemView.getContext(), R.style.DarkPopupTheme);
                PopupMenu popup = new PopupMenu(wrapper, v);
                popup.inflate(R.menu.menu_item_actions);
                popup.setOnMenuItemClickListener(item -> {
                    if (item.getItemId() == R.id.action_edit) {
                        listener.onEdit(tag);
                        return true;
                    } else if (item.getItemId() == R.id.action_delete) {
                        listener.onDelete(tag);
                        return true;
                    }
                    return false;
                });
                popup.show();
            });
        }
    }
}
