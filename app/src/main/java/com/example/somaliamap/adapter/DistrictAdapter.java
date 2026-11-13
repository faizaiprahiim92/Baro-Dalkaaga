package com.example.somaliamap.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.somaliamap.R;
import com.example.somaliamap.model.DistrictModel;
import java.util.List;

public class DistrictAdapter extends RecyclerView.Adapter<DistrictAdapter.ViewHolder> {

    public interface OnDistrictClickListener {
        void onDistrictClick(DistrictModel district);
    }

    private final List<DistrictModel> districtList;
    private final OnDistrictClickListener listener;

    public DistrictAdapter(List<DistrictModel> districtList, OnDistrictClickListener listener) {
        this.districtList = districtList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_district, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistrictModel district = districtList.get(position);
        holder.tvName.setText(district.getName());
        holder.tvSub.setText("Xarunta: " + district.getAdminCenter());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDistrictClick(district);
        });
    }

    @Override
    public int getItemCount() {
        return districtList != null ? districtList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSub;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDistrictName);
            tvSub = itemView.findViewById(R.id.tvDistrictSub);
        }
    }
}
