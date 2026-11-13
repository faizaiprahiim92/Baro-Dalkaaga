package com.example.somaliamap.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.somaliamap.R;
import com.example.somaliamap.model.SearchResult;
import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.ViewHolder> {

    public interface OnSearchResultClickListener {
        void onSearchResultClick(SearchResult result);
    }

    private final List<SearchResult> results;
    private final OnSearchResultClickListener listener;

    public SearchResultAdapter(List<SearchResult> results, OnSearchResultClickListener listener) {
        this.results = results;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SearchResult item = results.get(position);
        holder.tvTitle.setText(item.getName());
        holder.tvSubtitle.setText(item.getSubtitle());
        if (item.getType() == SearchResult.Type.REGION) {
            holder.tvType.setText(R.string.search_result_region);
            holder.ivIcon.setImageResource(R.drawable.ic_map);
        } else {
            holder.tvType.setText(R.string.search_result_district);
            holder.ivIcon.setImageResource(R.drawable.ic_location);
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onSearchResultClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return results != null ? results.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle, tvType;
        ImageView ivIcon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvSearchTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSearchSubtitle);
            tvType = itemView.findViewById(R.id.tvSearchType);
            ivIcon = itemView.findViewById(R.id.ivSearchResultIcon);
        }
    }
}
