package com.example.somaliamap;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.somaliamap.adapter.DistrictCardAdapter;
import com.example.somaliamap.data.DataManager;
import com.example.somaliamap.model.DistrictModel;
import com.example.somaliamap.model.RegionModel;
import com.example.somaliamap.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class DistrictListActivity extends AppCompatActivity {

    public static final String EXTRA_REGION_ID = "extra_region_id";

    private DataManager dataManager;
    private String regionId;

    private TextView tvTitle;
    private TextView tvSubtitle;
    private TextView tvEmpty;
    private RecyclerView rvDistricts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_district_list);

        regionId = getIntent().getStringExtra(EXTRA_REGION_ID);
        if (regionId == null) {
            Toast.makeText(this, R.string.region_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarDistrictList);
        toolbar.setTitle(R.string.districts_label);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTitle = findViewById(R.id.tvDistrictListTitle);
        tvSubtitle = findViewById(R.id.tvDistrictListSubtitle);
        tvEmpty = findViewById(R.id.tvDistrictListEmpty);
        rvDistricts = findViewById(R.id.rvDistrictList);
        rvDistricts.setLayoutManager(new LinearLayoutManager(this));

        dataManager = DataManager.getInstance(this);
        dataManager.loadData(() -> runOnUiThread(this::bindDistricts));
    }

    private void bindDistricts() {
        RegionModel region = dataManager.getRegionById(regionId);
        if (region == null) {
            Toast.makeText(this, R.string.region_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        List<DistrictModel> districts = dataManager.getDistrictsForRegion(regionId);
        tvTitle.setText(getString(R.string.district_list_title_format, region.getName()));
        tvSubtitle.setText(getString(R.string.district_list_subtitle_format,
                districts.size(), region.getName()));

        if (districts.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvDistricts.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvDistricts.setVisibility(View.VISIBLE);
        }

        DistrictCardAdapter adapter = new DistrictCardAdapter(
                districts,
                district -> UiUtils.openDistrict(this, district.getId()));
        rvDistricts.setAdapter(adapter);
    }
}
