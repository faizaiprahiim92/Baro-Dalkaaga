package com.example.somaliamap.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.somaliamap.R;
import com.example.somaliamap.data.DataManager;
import com.example.somaliamap.model.RegionModel;
import com.example.somaliamap.util.UiUtils;

import java.util.List;

public class RegionAdapter extends RecyclerView.Adapter<RegionAdapter.ViewHolder> {

    public interface OnRegionClickListener {
        void onRegionClick(RegionModel region);
    }

    private final List<RegionModel> regions;
    private final DataManager dataManager;
    private final OnRegionClickListener listener;

    public RegionAdapter(List<RegionModel> regions, DataManager dataManager,
                         OnRegionClickListener listener) {
        this.regions = regions;
        this.dataManager = dataManager;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_region_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RegionModel region = regions.get(position);

        holder.tvName.setText(region.getName());
        holder.tvCapital.setText(holder.itemView.getContext().getString(
                R.string.region_capital_format,
                UiUtils.orUnavailable(holder.itemView.getContext(), region.getCapital())));

        int districtCount = dataManager.getDistrictCountForRegion(region.getId());
        holder.tvDistrictCount.setText(holder.itemView.getContext().getString(
                R.string.district_count_format, districtCount));

        if (UiUtils.isUsable(region.getPcode())) {
            holder.tvPcode.setVisibility(View.VISIBLE);
            holder.tvPcode.setText(region.getPcode());
        } else {
            holder.tvPcode.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRegionClick(region);
        });
        holder.btnExplore.setOnClickListener(v -> {
            if (listener != null) listener.onRegionClick(region);
        });
    }

    @Override
    public int getItemCount() {
        return regions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCapital, tvDistrictCount, tvPcode;
        View btnExplore;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRegionName);
            tvCapital = itemView.findViewById(R.id.tvRegionCapital);
            tvDistrictCount = itemView.findViewById(R.id.tvRegionDistrictCount);
            tvPcode = itemView.findViewById(R.id.tvRegionPcode);
            btnExplore = itemView.findViewById(R.id.btnExploreRegion);
        }
    }
}
