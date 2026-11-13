package com.example.somaliamap;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.somaliamap.data.DataManager;
import com.example.somaliamap.model.RegionModel;
import com.example.somaliamap.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

public class RegionDetailActivity extends AppCompatActivity {

    public static final String EXTRA_REGION_ID = "extra_region_id";

    private DataManager dataManager;
    private String regionId;

    private TextView tvRegionName;
    private TextView tvRegionCapital;
    private TextView tvRegionPcode;
    private TextView tvRegionVerification;
    private TextView tvStatArea;
    private TextView tvStatPcode;
    private TextView tvStatPopulation;
    private TextView tvStatDistricts;
    private TextView tvRegionSourceNote;
    private LinearLayout llRegionSections;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_region_detail);

        regionId = getIntent().getStringExtra(EXTRA_REGION_ID);
        if (regionId == null) {
            Toast.makeText(this, R.string.region_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarRegion);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvRegionName = findViewById(R.id.tvRegionName);
        tvRegionCapital = findViewById(R.id.tvRegionCapital);
        tvRegionPcode = findViewById(R.id.tvRegionPcode);
        tvRegionVerification = findViewById(R.id.tvRegionVerification);
        tvStatArea = findViewById(R.id.tvStatArea);
        tvStatPcode = findViewById(R.id.tvStatPcode);
        tvStatPopulation = findViewById(R.id.tvStatPopulation);
        tvStatDistricts = findViewById(R.id.tvStatDistricts);
        tvRegionSourceNote = findViewById(R.id.tvRegionSourceNote);
        llRegionSections = findViewById(R.id.llRegionSections);

        dataManager = DataManager.getInstance(this);
        dataManager.loadData(() -> runOnUiThread(this::bindRegion));
    }

    private void bindRegion() {
        RegionModel region = dataManager.getRegionById(regionId);
        if (region == null) {
            Toast.makeText(this, R.string.region_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarRegion);
        toolbar.setTitle(region.getName());
        toolbar.setSubtitle(R.string.region_details);

        tvRegionName.setText(region.getName());
        tvRegionCapital.setText(getString(R.string.region_capital_format,
                UiUtils.orUnavailable(this, region.getCapital())));

        if (UiUtils.isUsable(region.getPcode())) {
            tvRegionPcode.setVisibility(android.view.View.VISIBLE);
            tvRegionPcode.setText(region.getPcode());
        } else {
            tvRegionPcode.setVisibility(android.view.View.GONE);
        }
        tvRegionVerification.setText(UiUtils.verificationLabel(this, region.getVerificationStatus()));

        tvStatArea.setText(UiUtils.formatArea(this, region.getAreaKm2()));
        tvStatPcode.setText(UiUtils.orUnavailable(this, region.getPcode()));
        tvStatPopulation.setText(UiUtils.orUnavailable(this, region.getPopulation()));
        tvStatDistricts.setText(String.valueOf(dataManager.getDistrictCountForRegion(region.getId())));

        findViewById(R.id.btnRegionMap).setOnClickListener(v ->
                UiUtils.openMap(this, region.getId(), null));
        findViewById(R.id.btnRegionDistricts).setOnClickListener(v ->
                UiUtils.openDistrictList(this, region.getId()));

        buildSections(region);
        buildSourceNote(region);
    }

    private void buildSections(RegionModel region) {
        llRegionSections.removeAllViews();

        UiUtils.addSection(this, llRegionSections, R.drawable.ic_info,
                getString(R.string.section_overview), region.getOverview());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_admin,
                getString(R.string.section_admin), buildAdminBody(region));
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_globe,
                getString(R.string.section_climate), region.getClimate());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_economy,
                getString(R.string.section_economy), region.getEconomy());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_agriculture,
                getString(R.string.section_agriculture), region.getAgriculture());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_livestock,
                getString(R.string.section_livestock), region.getLivestock());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_fishing,
                getString(R.string.section_fishing), region.getFishing());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_trade,
                getString(R.string.section_trade), buildTradeBody(region));
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_resources,
                getString(R.string.section_resources), region.getNaturalResources());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_landmark,
                getString(R.string.section_places), region.getFamousPlaces());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_location,
                getString(R.string.section_transportation), region.getTransportation());
        UiUtils.addSection(this, llRegionSections, R.drawable.ic_verified,
                getString(R.string.section_source_status), buildSourceBody(region));
    }

    private String buildAdminBody(RegionModel region) {
        StringBuilder sb = new StringBuilder();
        appendLine(sb, getString(R.string.capital_label), region.getCapital());
        appendLine(sb, getString(R.string.pcode_label), region.getPcode());
        appendLine(sb, getString(R.string.area_label), UiUtils.formatArea(this, region.getAreaKm2()));
        appendLine(sb, getString(R.string.population_label), region.getPopulation());
        appendLine(sb, getString(R.string.districts_label),
                String.valueOf(dataManager.getDistrictCountForRegion(region.getId())));
        if (region.getDistrictCountOcha() > 0) {
            sb.append(getString(R.string.district_count_ocha_format,
                    region.getDistrictCountOcha())).append("\n");
        }
        appendLine(sb, getString(R.string.source_label), region.getSource());
        if (UiUtils.isUsable(region.getAreaSource())) {
            appendLine(sb, "Isha bedka", region.getAreaSource());
        }
        return sb.toString().trim();
    }

    private String buildTradeBody(RegionModel region) {
        if (!UiUtils.isUsable(region.getEconomy())) {
            return getString(R.string.data_unavailable);
        }
        return getString(R.string.section_economy) + ":\n" + region.getEconomy();
    }

    private String buildSourceBody(RegionModel region) {
        StringBuilder sb = new StringBuilder();
        appendLine(sb, getString(R.string.source_label), region.getSource());
        appendLine(sb, getString(R.string.source_version_label), region.getSourceVersion());
        if (UiUtils.isUsable(region.getVerifiedOn())) {
            sb.append(getString(R.string.verified_on_format, region.getVerifiedOn())).append("\n");
        }
        appendLine(sb, "Xaaladda xogta", UiUtils.verificationLabel(this, region.getVerificationStatus()));
        return sb.toString().trim();
    }

    private void buildSourceNote(RegionModel region) {
        StringBuilder sb = new StringBuilder(UiUtils.sourceLine(
                this, region.getSource(), region.getSourceVersion(), region.getVerifiedOn()));
        if (region.getContentStatus() != null
                && !region.getContentStatus().startsWith("verified")) {
            sb.append("\n").append(getString(R.string.content_needs_verification));
        }
        tvRegionSourceNote.setText(sb.toString());
    }

    private void appendLine(StringBuilder sb, String label, String value) {
        if (label == null || label.trim().isEmpty()) return;
        String safeValue = UiUtils.isUsable(value) ? value : getString(R.string.data_unavailable);
        sb.append(label).append(": ").append(safeValue).append("\n");
    }
}
