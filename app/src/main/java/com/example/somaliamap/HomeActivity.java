package com.example.somaliamap;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.somaliamap.adapter.EducationCategoryAdapter;
import com.example.somaliamap.adapter.RegionAdapter;
import com.example.somaliamap.adapter.SearchResultAdapter;
import com.example.somaliamap.data.DataManager;
import com.example.somaliamap.data.EducationCatalog;
import com.example.somaliamap.model.SearchResult;
import com.example.somaliamap.util.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private DataManager dataManager;

    private View sectionHome;
    private View sectionRegions;
    private View sectionSearch;
    private View sectionEducation;
    private View sectionAbout;
    private BottomNavigationView bottomNav;

    private TextView tvHomeRegionCount;
    private TextView tvHomeDistrictCount;
    private TextView tvRegionsSubtitle;
    private TextView tvSearchHint;
    private TextView tvSearchEmpty;
    private TextView tvFeaturedEmpty;
    private TextView tvAboutSources;
    private LinearLayout llFeatured;
    private EditText etSearch;
    private RecyclerView rvSearch;

    private SearchResultAdapter searchAdapter;
    private int currentSection = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initViews();
        setupBottomNavigation();
        setupClickListeners();
        setupSearch();
        setupBackNavigation();
        loadData();
    }

    private void initViews() {
        sectionHome = findViewById(R.id.sectionHome);
        sectionRegions = findViewById(R.id.sectionRegions);
        sectionSearch = findViewById(R.id.sectionSearch);
        sectionEducation = findViewById(R.id.sectionEducation);
        sectionAbout = findViewById(R.id.sectionAbout);
        bottomNav = findViewById(R.id.bottomNav);

        tvHomeRegionCount = findViewById(R.id.tvHomeRegionCount);
        tvHomeDistrictCount = findViewById(R.id.tvHomeDistrictCount);
        tvRegionsSubtitle = findViewById(R.id.tvRegionsSubtitle);
        tvSearchHint = findViewById(R.id.tvSearchHint);
        tvSearchEmpty = findViewById(R.id.tvSearchEmpty);
        tvFeaturedEmpty = findViewById(R.id.tvFeaturedEmpty);
        tvAboutSources = findViewById(R.id.tvAboutSources);
        llFeatured = findViewById(R.id.llFeatured);
        etSearch = findViewById(R.id.etSearch);
        rvSearch = findViewById(R.id.rvSearch);

        RecyclerView rvRegions = findViewById(R.id.rvRegions);
        rvRegions.setLayoutManager(new LinearLayoutManager(this));

        RecyclerView rvEducation = findViewById(R.id.rvEducation);
        rvEducation.setLayoutManager(new LinearLayoutManager(this));

        searchAdapter = new SearchResultAdapter(new ArrayList<>(), this::openSearchResult);
        rvSearch.setLayoutManager(new LinearLayoutManager(this));
        rvSearch.setAdapter(searchAdapter);
        rvSearch.setVisibility(View.GONE);
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            showSection(item.getItemId());
            return true;
        });
        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    private void setupClickListeners() {
        View.OnClickListener openMap = v -> UiUtils.openMap(this, null, null);
        findViewById(R.id.btnOpenMap).setOnClickListener(openMap);
        findViewById(R.id.btnHomeMap).setOnClickListener(openMap);
        findViewById(R.id.cardHomeMap).setOnClickListener(openMap);

        findViewById(R.id.btnHomeRegions).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_regions));
        findViewById(R.id.cardHomeRegions).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_regions));

        findViewById(R.id.btnHomeSearch).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_search));
        findViewById(R.id.cardHomeSearch).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_search));

        findViewById(R.id.btnHomeEducation).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_education));
        findViewById(R.id.cardHomeEducation).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_education));

        findViewById(R.id.btnHomeAbout).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_about));
        findViewById(R.id.cardHomeAbout).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.nav_about));

        findViewById(R.id.chipHomeGeography).setOnClickListener(v ->
                UiUtils.openEducation(this, EducationCatalog.ID_GEOGRAPHY));
        findViewById(R.id.chipHomeEconomy).setOnClickListener(v ->
                UiUtils.openEducation(this, EducationCatalog.ID_ECONOMY));
        findViewById(R.id.chipHomeAgriculture).setOnClickListener(v ->
                UiUtils.openEducation(this, EducationCatalog.ID_AGRICULTURE));
        findViewById(R.id.chipHomeLivestock).setOnClickListener(v ->
                UiUtils.openEducation(this, EducationCatalog.ID_LIVESTOCK));
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentSection != R.id.nav_home) {
                    bottomNav.setSelectedItemId(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void loadData() {
        dataManager = DataManager.getInstance(this);
        dataManager.loadData(() -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            bindData();
        }));
    }

    private void bindData() {
        if (!dataManager.isLoaded()) {
            Toast.makeText(this, R.string.data_load_error, Toast.LENGTH_LONG).show();
            tvHomeRegionCount.setText("—");
            tvHomeDistrictCount.setText("—");
            tvFeaturedEmpty.setText(R.string.home_featured_empty);
            tvFeaturedEmpty.setVisibility(View.VISIBLE);
            tvAboutSources.setText(R.string.data_load_error);
            bindEducation();
            bindSearch();
            return;
        }

        int regionCount = dataManager.getRegions().size();
        int districtCount = dataManager.getDistricts().size();
        tvHomeRegionCount.setText(String.valueOf(regionCount));
        tvHomeDistrictCount.setText(String.valueOf(districtCount));
        tvRegionsSubtitle.setText(getString(R.string.region_count_format, regionCount)
                + " • " + getString(R.string.district_count_format, districtCount));

        bindRegions();
        bindEducation();
        bindSearch();
        bindFeatured();
        bindSources();
    }

    private void bindRegions() {
        RecyclerView rvRegions = findViewById(R.id.rvRegions);
        RegionAdapter adapter = new RegionAdapter(
                dataManager.getRegions(),
                dataManager,
                region -> UiUtils.openRegion(this, region.getId()));
        rvRegions.setAdapter(adapter);
    }

    private void bindEducation() {
        RecyclerView rvEducation = findViewById(R.id.rvEducation);
        EducationCategoryAdapter adapter = new EducationCategoryAdapter(
                EducationCatalog.getCategories(this),
                category -> UiUtils.openEducation(this, category.getId()));
        rvEducation.setAdapter(adapter);
    }

    private void bindSearch() {
        filterSearch(etSearch.getText().toString());
    }

    private void filterSearch(String rawQuery) {
        String query = rawQuery.trim();
        if (query.isEmpty()) {
            tvSearchHint.setVisibility(View.VISIBLE);
            tvSearchEmpty.setVisibility(View.GONE);
            rvSearch.setVisibility(View.GONE);
            searchAdapter = new SearchResultAdapter(new ArrayList<>(), this::openSearchResult);
            rvSearch.setAdapter(searchAdapter);
            return;
        }

        List<SearchResult> results = dataManager != null && dataManager.isLoaded()
                ? dataManager.search(query)
                : new ArrayList<>();

        tvSearchHint.setVisibility(View.GONE);
        if (results.isEmpty()) {
            tvSearchEmpty.setVisibility(View.VISIBLE);
            rvSearch.setVisibility(View.GONE);
        } else {
            tvSearchEmpty.setVisibility(View.GONE);
            rvSearch.setVisibility(View.VISIBLE);
        }

        searchAdapter = new SearchResultAdapter(results, this::openSearchResult);
        rvSearch.setAdapter(searchAdapter);
    }

    private void openSearchResult(SearchResult result) {
        if (result.getType() == SearchResult.Type.REGION) {
            UiUtils.openRegion(this, result.getId());
        } else {
            UiUtils.openDistrict(this, result.getId());
        }
    }

    private void bindFeatured() {
        llFeatured.removeAllViews();
        try {
            JSONObject obj = new JSONObject(dataManager.getFamousPlacesJson());
            JSONArray landmarks = obj.optJSONArray("landmarks");
            if (landmarks == null || landmarks.length() == 0) {
                tvFeaturedEmpty.setText(R.string.home_featured_empty);
                tvFeaturedEmpty.setVisibility(View.VISIBLE);
                return;
            }

            int count = Math.min(3, landmarks.length());
            LayoutInflater inflater = LayoutInflater.from(this);
            for (int i = 0; i < count; i++) {
                JSONObject landmark = landmarks.getJSONObject(i);
                View row = inflater.inflate(R.layout.item_featured_place, llFeatured, false);
                TextView name = row.findViewById(R.id.tvFeaturedName);
                TextView description = row.findViewById(R.id.tvFeaturedDescription);
                name.setText(landmark.optString("name"));
                description.setText(landmark.optString("description"));
                row.setOnClickListener(v ->
                        UiUtils.openEducation(this, EducationCatalog.ID_FAMOUS_PLACES));
                llFeatured.addView(row);
            }
            tvFeaturedEmpty.setVisibility(View.GONE);
        } catch (Exception e) {
            tvFeaturedEmpty.setText(R.string.home_featured_empty);
            tvFeaturedEmpty.setVisibility(View.VISIBLE);
        }
    }

    private void bindSources() {
        try {
            JSONObject obj = new JSONObject(dataManager.getSourcesJson());
            JSONObject primary = obj.optJSONObject("primary_source");
            StringBuilder sb = new StringBuilder();

            if (primary != null) {
                sb.append(getString(R.string.primary_source_label)).append(": ")
                        .append(primary.optString("title")).append("\n");
                if (UiUtils.isUsable(primary.optString("publisher"))) {
                    sb.append("Daabacaha: ").append(primary.optString("publisher")).append("\n");
                }
                if (UiUtils.isUsable(primary.optString("file_name"))) {
                    sb.append("Faylka: ").append(primary.optString("file_name")).append("\n");
                }
                sb.append("\n");
            }

            JSONArray secondary = obj.optJSONArray("secondary_sources");
            if (secondary != null && secondary.length() > 0) {
                sb.append("Ilo kale:\n");
                for (int i = 0; i < secondary.length(); i++) {
                    sb.append("• ").append(secondary.optString(i)).append("\n");
                }
            }

            tvAboutSources.setText(sb.length() > 0
                    ? sb.toString().trim()
                    : getString(R.string.data_unavailable));
        } catch (Exception e) {
            tvAboutSources.setText(R.string.data_unavailable);
        }
    }

    private void showSection(int sectionId) {
        currentSection = sectionId;
        sectionHome.setVisibility(sectionId == R.id.nav_home ? View.VISIBLE : View.GONE);
        sectionRegions.setVisibility(sectionId == R.id.nav_regions ? View.VISIBLE : View.GONE);
        sectionSearch.setVisibility(sectionId == R.id.nav_search ? View.VISIBLE : View.GONE);
        sectionEducation.setVisibility(sectionId == R.id.nav_education ? View.VISIBLE : View.GONE);
        sectionAbout.setVisibility(sectionId == R.id.nav_about ? View.VISIBLE : View.GONE);

        if (sectionId == R.id.nav_search) {
            etSearch.requestFocus();
        }
    }
}
