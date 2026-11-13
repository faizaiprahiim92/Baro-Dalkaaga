package com.example.somaliamap;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.somaliamap.data.DataManager;
import com.example.somaliamap.model.DistrictModel;
import com.example.somaliamap.model.RegionModel;
import com.example.somaliamap.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class DistrictDetailActivity extends AppCompatActivity {

    public static final String EXTRA_DISTRICT_ID = "extra_district_id";

    private DataManager dataManager;
    private String districtId;

    private TextView tvDistrictName;
    private TextView tvDistrictParent;
    private TextView tvDistrictPcodeBadge;
    private TextView tvDistrictVerification;
    private TextView tvStatDistrictArea;
    private TextView tvStatDistrictPopulation;
    private TextView tvStatDistrictAdmin;
    private TextView tvStatDistrictPcode;
    private TextView tvDistrictSourceNote;
    private LinearLayout llDistrictSections;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_district_detail);

        districtId = getIntent().getStringExtra(EXTRA_DISTRICT_ID);
        if (districtId == null) {
            Toast.makeText(this, R.string.district_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarDistrict);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvDistrictName = findViewById(R.id.tvDistrictName);
        tvDistrictParent = findViewById(R.id.tvDistrictParent);
        tvDistrictPcodeBadge = findViewById(R.id.tvDistrictPcodeBadge);
        tvDistrictVerification = findViewById(R.id.tvDistrictVerification);
        tvStatDistrictArea = findViewById(R.id.tvStatDistrictArea);
        tvStatDistrictPopulation = findViewById(R.id.tvStatDistrictPopulation);
        tvStatDistrictAdmin = findViewById(R.id.tvStatDistrictAdmin);
        tvStatDistrictPcode = findViewById(R.id.tvStatDistrictPcode);
        tvDistrictSourceNote = findViewById(R.id.tvDistrictSourceNote);
        llDistrictSections = findViewById(R.id.llDistrictSections);

        dataManager = DataManager.getInstance(this);
        dataManager.loadData(() -> runOnUiThread(this::bindDistrict));
    }

    private void bindDistrict() {
        DistrictModel district = dataManager.getDistrictById(districtId);
        if (district == null) {
            Toast.makeText(this, R.string.district_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        RegionModel parent = dataManager.getRegionById(district.getRegionId());
        String parentName = parent != null ? parent.getName() : getString(R.string.data_unavailable);

        MaterialToolbar toolbar = findViewById(R.id.toolbarDistrict);
        toolbar.setTitle(district.getName());
        toolbar.setSubtitle(R.string.district_details);

        tvDistrictName.setText(district.getName());
        tvDistrictParent.setText(getString(R.string.district_parent_format, parentName)
                + " • " + getString(R.string.district_admin_format,
                UiUtils.orUnavailable(this, district.getAdminCenter())));

        if (UiUtils.isUsable(district.getPcode())) {
            tvDistrictPcodeBadge.setVisibility(View.VISIBLE);
            tvDistrictPcodeBadge.setText(district.getPcode());
        } else {
            tvDistrictPcodeBadge.setVisibility(View.GONE);
        }
        tvDistrictVerification.setText(UiUtils.verificationLabel(this, district.getVerificationStatus()));

        tvStatDistrictArea.setText(UiUtils.formatArea(this, district.getAreaKm2()));
        tvStatDistrictPopulation.setText(UiUtils.orUnavailable(this, district.getPopulation()));
        tvStatDistrictAdmin.setText(UiUtils.orUnavailable(this, district.getAdminCenter()));
        tvStatDistrictPcode.setText(UiUtils.orUnavailable(this, district.getPcode()));

        findViewById(R.id.btnDistrictMap).setOnClickListener(v ->
                UiUtils.openMap(this, district.getRegionId(), district.getId()));

        MaterialButton parentButton = findViewById(R.id.btnDistrictParentRegion);
        if (parent != null) {
            parentButton.setOnClickListener(v -> UiUtils.openRegion(this, parent.getId()));
        } else {
            parentButton.setVisibility(View.GONE);
        }

        buildSections(district);
        buildSourceNote(district);
    }

    private void buildSections(DistrictModel district) {
        llDistrictSections.removeAllViews();

        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_location,
                getString(R.string.section_location), district.getLocation());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_history,
                getString(R.string.section_history), district.getHistory());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_people,
                getString(R.string.section_population), district.getPopulation());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_economy,
                getString(R.string.section_economy), district.getEconomy());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_agriculture,
                getString(R.string.section_agriculture), district.getAgriculture());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_livestock,
                getString(R.string.section_livestock), district.getLivestock());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_fishing,
                getString(R.string.section_fishing), district.getFishing());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_resources,
                getString(R.string.section_resources), district.getNaturalResources());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_landmark,
                getString(R.string.section_landmarks), district.getLandmarks());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_globe,
                getString(R.string.section_features), district.getFeatures());
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_admin,
                getString(R.string.section_admin), buildAdminBody(district));
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_warning,
                getString(R.string.coordinates_label), getString(R.string.coordinate_note));
        UiUtils.addSection(this, llDistrictSections, R.drawable.ic_verified,
                getString(R.string.section_source_status), buildSourceBody(district));
    }

    private String buildAdminBody(DistrictModel district) {
        StringBuilder sb = new StringBuilder();
        appendLine(sb, getString(R.string.pcode_label), district.getPcode());
        appendLine(sb, getString(R.string.region_pcode_label), district.getRegionPcode());
        appendLine(sb, getString(R.string.area_label), UiUtils.formatArea(this, district.getAreaKm2()));
        appendLine(sb, getString(R.string.coordinates_label),
                UiUtils.formatCoordinates(this, district.getLatitude(), district.getLongitude()));
        appendLine(sb, "Isha isku-duwaha", district.getCoordinateSource());
        appendLine(sb, "Xaaladda isku-duwaha", coordinateStatusLabel(district.getCoordinateStatus()));
        appendLine(sb, getString(R.string.source_label), district.getSource());
        return sb.toString().trim();
    }

    private String buildSourceBody(DistrictModel district) {
        StringBuilder sb = new StringBuilder();
        appendLine(sb, getString(R.string.source_label), district.getSource());
        appendLine(sb, getString(R.string.source_version_label), district.getSourceVersion());
        if (UiUtils.isUsable(district.getVerifiedOn())) {
            sb.append(getString(R.string.verified_on_format, district.getVerifiedOn())).append("\n");
        }
        appendLine(sb, "Xaaladda xogta", UiUtils.verificationLabel(this, district.getVerificationStatus()));
        return sb.toString().trim();
    }

    private void buildSourceNote(DistrictModel district) {
        StringBuilder sb = new StringBuilder(UiUtils.sourceLine(
                this, district.getSource(), district.getSourceVersion(), district.getVerifiedOn()));
        if (district.getContentStatus() != null
                && !district.getContentStatus().startsWith("verified")) {
            sb.append("\n").append(getString(R.string.content_needs_verification));
        }
        tvDistrictSourceNote.setText(sb.toString());
    }

    private String coordinateStatusLabel(String status) {
        if (status == null) return getString(R.string.data_unavailable);
        if (status.contains("ocha")) {
            return "Bartamaha maamulka OCHA";
        }
        return getString(R.string.requires_verification);
    }

    private void appendLine(StringBuilder sb, String label, String value) {
        if (label == null || label.trim().isEmpty()) return;
        String safeValue = UiUtils.isUsable(value) ? value : getString(R.string.data_unavailable);
        sb.append(label).append(": ").append(safeValue).append("\n");
    }
}
