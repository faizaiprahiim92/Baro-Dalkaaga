package com.example.somaliamap.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.somaliamap.R;
import com.example.somaliamap.model.DistrictModel;
import com.example.somaliamap.util.UiUtils;

import java.util.List;

public class DistrictCardAdapter extends RecyclerView.Adapter<DistrictCardAdapter.ViewHolder> {

    public interface OnDistrictClickListener {
        void onDistrictClick(DistrictModel district);
    }

    private final List<DistrictModel> districts;
    private final OnDistrictClickListener listener;

    public DistrictCardAdapter(List<DistrictModel> districts, OnDistrictClickListener listener) {
        this.districts = districts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_district_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistrictModel district = districts.get(position);
        holder.tvName.setText(district.getName());
        holder.tvSubtitle.setText(holder.itemView.getContext().getString(
                R.string.district_admin_format,
                UiUtils.orUnavailable(holder.itemView.getContext(), district.getAdminCenter())));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDistrictClick(district);
        });
    }

    @Override
    public int getItemCount() {
        return districts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSubtitle;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDistrictName);
            tvSubtitle = itemView.findViewById(R.id.tvDistrictSub);
        }
    }
}
