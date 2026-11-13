package com.example.somaliamap.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.somaliamap.R;
import com.example.somaliamap.model.EducationCategory;

import java.util.List;

public class EducationCategoryAdapter
        extends RecyclerView.Adapter<EducationCategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(EducationCategory category);
    }

    private final List<EducationCategory> categories;
    private final OnCategoryClickListener listener;

    public EducationCategoryAdapter(List<EducationCategory> categories,
                                    OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_education_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EducationCategory category = categories.get(position);
        holder.tvTitle.setText(category.getTitle());
        holder.tvDescription.setText(category.getDescription());
        holder.ivIcon.setImageResource(category.getIconRes());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(category);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription;
        ImageView ivIcon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvCategoryTitle);
            tvDescription = itemView.findViewById(R.id.tvCategoryDescription);
            ivIcon = itemView.findViewById(R.id.ivCategoryIcon);
        }
    }
}
