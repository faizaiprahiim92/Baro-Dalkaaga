package com.example.somaliamap;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.PointF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.somaliamap.adapter.DistrictAdapter;
import com.example.somaliamap.adapter.SearchResultAdapter;
import com.example.somaliamap.data.DataManager;
import com.example.somaliamap.model.DistrictModel;
import com.example.somaliamap.model.RegionModel;
import com.example.somaliamap.model.SearchResult;
import com.example.somaliamap.network.NetworkObserver;
import com.example.somaliamap.util.UiUtils;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;
import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.OnMapReadyCallback;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.expressions.Expression;
import org.maplibre.android.style.layers.FillLayer;
import org.maplibre.android.style.layers.Layer;
import org.maplibre.android.style.layers.LineLayer;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    public static final String EXTRA_REGION_ID = "extra_region_id";
    public static final String EXTRA_DISTRICT_ID = "extra_district_id";

    private static final String TAG = "MainActivity";
    private static final LatLng SOMALIA_CENTER = new LatLng(5.1521, 46.1996);
    private static final double DEFAULT_ZOOM = 5.2;
    private static final long ONLINE_STYLE_TIMEOUT_MS = 15000L;

    private enum StyleMode {
        NONE,
        ONLINE,
        OFFLINE
    }

    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private Runnable onlineStyleTimeout;
    private StyleMode currentStyleMode = StyleMode.NONE;
    private boolean mapReady = false;
    private boolean styleLoadInProgress = false;
    private boolean onlineBasemapFailed = false;
    private int styleRequestId = 0;

    private LinearLayout chipStatus;
    private ImageView imgStatusIcon;
    private TextView tvStatusText;

    private FloatingActionButton fabSearch;
    private FloatingActionButton fabEncyclopedia;
    private FloatingActionButton fabRecenter;
    private FloatingActionButton fabZoomIn;
    private FloatingActionButton fabZoomOut;

    private View bottomSheetView;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private TextView tvRegionTitle;
    private TextView tvRegionCapital;
    private TextView tvRegionOverview;
    private TextView tvRegionEconomy;
    private RecyclerView rvDistricts;

    private NetworkObserver networkObserver;
    private DataManager dataManager;

    private String selectedRegionId = null;
    private String pendingRegionId = null;
    private String pendingDistrictId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Initialize MapLibre before setContentView
        MapLibre.getInstance(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Intent launchIntent = getIntent();
        pendingRegionId = launchIntent.getStringExtra(EXTRA_REGION_ID);
        pendingDistrictId = launchIntent.getStringExtra(EXTRA_DISTRICT_ID);

        initViews();
        initData();

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        initNetworkObserver();
    }

    private void initViews() {
        mapView = findViewById(R.id.mapView);
        mapView.addOnDidFailLoadingMapListener(message -> {
            Log.e(TAG, "Map load failed: " + message);
            if (!styleLoadInProgress) return;

            styleLoadInProgress = false;
            styleRequestId++;
            cancelOnlineStyleTimeout();

            if (currentStyleMode == StyleMode.ONLINE) {
                onlineBasemapFailed = true;
                updateMapStyleForNetwork(false);
            } else {
                updateStatusChipUI(false);
            }
        });

        chipStatus = findViewById(R.id.chipStatus);
        imgStatusIcon = findViewById(R.id.imgStatusIcon);
        tvStatusText = findViewById(R.id.tvStatusText);

        fabSearch = findViewById(R.id.fabSearch);
        fabEncyclopedia = findViewById(R.id.fabEncyclopedia);
        fabRecenter = findViewById(R.id.fabRecenter);
        fabZoomIn = findViewById(R.id.fabZoomIn);
        fabZoomOut = findViewById(R.id.fabZoomOut);

        bottomSheetView = findViewById(R.id.bottomSheetRegion);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetView);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        tvRegionTitle = findViewById(R.id.tvRegionTitle);
        tvRegionCapital = findViewById(R.id.tvRegionCapital);
        tvRegionOverview = findViewById(R.id.tvRegionOverview);
        tvRegionEconomy = findViewById(R.id.tvRegionEconomy);

        rvDistricts = findViewById(R.id.rvDistricts);
        rvDistricts.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnCloseSheet).setOnClickListener(v -> bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN));
        findViewById(R.id.btnMapRegionDetails).setOnClickListener(v -> {
            if (selectedRegionId != null) {
                UiUtils.openRegion(this, selectedRegionId);
            }
        });

        fabZoomIn.setOnClickListener(v -> {
            if (mapLibreMap != null) {
                mapLibreMap.animateCamera(CameraUpdateFactory.zoomIn());
            }
        });

        fabZoomOut.setOnClickListener(v -> {
            if (mapLibreMap != null) {
                mapLibreMap.animateCamera(CameraUpdateFactory.zoomOut());
            }
        });

        fabRecenter.setOnClickListener(v -> {
            if (mapLibreMap != null) {
                mapLibreMap.animateCamera(CameraUpdateFactory.newCameraPosition(
                        new CameraPosition.Builder()
                                .target(SOMALIA_CENTER)
                                .zoom(DEFAULT_ZOOM)
                                .build()
                ));
            }
        });

        fabSearch.setOnClickListener(v -> showSearchDialog());
        fabEncyclopedia.setOnClickListener(v -> showEncyclopediaDialog());
    }

    private void initData() {
        dataManager = DataManager.getInstance(this);
        dataManager.loadData(() -> runOnUiThread(() -> {
            Log.d(TAG, "Data loaded successfully");
            applyPendingSelection();
        }));
    }

    private void initNetworkObserver() {
        networkObserver = new NetworkObserver(this);
        networkObserver.startObserving(isConnected -> {
            Log.d(TAG, "Network status changed: isConnected=" + isConnected);

            if (!isConnected) {
                onlineBasemapFailed = false;
                updateMapStyleForNetwork(false);
            } else if (onlineBasemapFailed) {
                Log.w(TAG, "Online basemap unavailable; staying offline until connectivity changes");
                updateMapStyleForNetwork(false);
            } else {
                updateMapStyleForNetwork(true);
            }
        });
    }

    @Override
    public void onMapReady(@NonNull MapLibreMap map) {
        this.mapLibreMap = map;
        this.mapReady = true;

        // Set initial camera position over Somalia
        mapLibreMap.setCameraPosition(new CameraPosition.Builder()
                .target(SOMALIA_CENTER)
                .zoom(DEFAULT_ZOOM)
                .build());

        // Initial style set based on network status
        updateMapStyleForNetwork(networkObserver.isConnected());

        // Map Click Listener to select region or district
        mapLibreMap.addOnMapClickListener(point -> {
            handleMapClick(point);
            return true;
        });

        applyPendingSelection();
    }

    private void applyPendingSelection() {
        if (!mapReady || dataManager == null || !dataManager.isLoaded()) return;

        if (pendingDistrictId != null) {
            DistrictModel district = dataManager.getDistrictById(pendingDistrictId);
            pendingDistrictId = null;
            pendingRegionId = null;
            if (district != null) {
                selectRegion(district.getRegionId(), false);
                if (mapLibreMap != null && district.getLatitude() != 0 && district.getLongitude() != 0) {
                    mapLibreMap.animateCamera(CameraUpdateFactory.newCameraPosition(
                            new CameraPosition.Builder()
                                    .target(new LatLng(district.getLatitude(), district.getLongitude()))
                                    .zoom(9.3)
                                    .build()
                    ));
                }
                showDistrictDetailDialog(district);
            }
            return;
        }

        if (pendingRegionId != null) {
            String regionId = pendingRegionId;
            pendingRegionId = null;
            selectRegion(regionId, true);
        }
    }

    private void updateMapStyleForNetwork(boolean isConnected) {
        if (!mapReady || mapLibreMap == null) return;

        StyleMode desiredMode = isConnected ? StyleMode.ONLINE : StyleMode.OFFLINE;
        if (styleLoadInProgress && currentStyleMode == desiredMode) return;
        if (!styleLoadInProgress && currentStyleMode == desiredMode) return;

        String styleUrl = isConnected ? "asset://map/style_online.json" : "asset://map/style_offline.json";
        CameraPosition camera = mapLibreMap.getCameraPosition();
        int requestId = ++styleRequestId;

        styleLoadInProgress = true;
        currentStyleMode = desiredMode;
        cancelOnlineStyleTimeout();

        mapLibreMap.setStyle(new Style.Builder().fromUri(styleUrl), style -> {
            if (requestId != styleRequestId) return;

            styleLoadInProgress = false;
            cancelOnlineStyleTimeout();
            Log.d(TAG, "Map style loaded: " + styleUrl);
            updateStatusChipUI(desiredMode == StyleMode.ONLINE);

            if (camera != null) {
                mapLibreMap.setCameraPosition(camera);
            }
            if (selectedRegionId != null) {
                highlightRegionOnMap(selectedRegionId);
            }
        });

        if (desiredMode == StyleMode.ONLINE) {
            onlineStyleTimeout = () -> {
                if (requestId != styleRequestId || !styleLoadInProgress || currentStyleMode != StyleMode.ONLINE) {
                    return;
                }

                Log.w(TAG, "Online basemap timed out; switching to offline basemap");
                onlineBasemapFailed = true;
                styleLoadInProgress = false;
                styleRequestId++;
                updateMapStyleForNetwork(false);
            };
            uiHandler.postDelayed(onlineStyleTimeout, ONLINE_STYLE_TIMEOUT_MS);
        }
    }

    private void cancelOnlineStyleTimeout() {
        if (onlineStyleTimeout != null) {
            uiHandler.removeCallbacks(onlineStyleTimeout);
            onlineStyleTimeout = null;
        }
    }

    private void updateStatusChipUI(boolean isConnected) {
        if (isConnected) {
            chipStatus.setBackgroundResource(R.drawable.bg_chip_online);
            imgStatusIcon.setImageResource(R.drawable.ic_online);
            tvStatusText.setText(R.string.status_online);
            tvStatusText.setTextColor(getResources().getColor(R.color.online_green));
        } else {
            chipStatus.setBackgroundResource(R.drawable.bg_chip_offline);
            imgStatusIcon.setImageResource(R.drawable.ic_offline);
            tvStatusText.setText(R.string.status_offline);
            tvStatusText.setTextColor(getResources().getColor(R.color.offline_orange));
        }
    }

    private void handleMapClick(LatLng clickLatLng) {
        if (mapLibreMap == null) return;

        PointF screenPoint = mapLibreMap.getProjection().toScreenLocation(clickLatLng);

        // First check districts layer
        var districtFeatures = mapLibreMap.queryRenderedFeatures(
                screenPoint,
                "districts-circle",
                "districts-label",
                "districts-label-banaadir"
        );
        if (districtFeatures != null && !districtFeatures.isEmpty()) {
            var feature = districtFeatures.get(0);
            String districtId = feature.getStringProperty("id");
            String regionId = feature.getStringProperty("region_id");

            if (districtId != null) {
                DistrictModel district = dataManager.getDistrictById(districtId);
                if (district != null) {
                    showDistrictDetailDialog(district);
                    return;
                }
            }
        }

        // Check region fill layer
        var regionFeatures = mapLibreMap.queryRenderedFeatures(screenPoint, "regions-fill");
        if (regionFeatures != null && !regionFeatures.isEmpty()) {
            var feature = regionFeatures.get(0);
            String regId = feature.getStringProperty("id");
            if (regId != null) {
                selectRegion(regId, true);
                return;
            }
        }

        // Fallback: search nearest region based on LatLng
        RegionModel nearest = findNearestRegion(clickLatLng);
        if (nearest != null) {
            selectRegion(nearest.getId(), true);
        }
    }

    private RegionModel findNearestRegion(LatLng clickPoint) {
        List<RegionModel> regions = dataManager.getRegions();
        RegionModel closest = null;
        double minDistance = Double.MAX_VALUE;

        for (RegionModel r : regions) {
            double dist = Math.hypot(r.getLatitude() - clickPoint.getLatitude(), r.getLongitude() - clickPoint.getLongitude());
            if (dist < minDistance && dist < 2.5) {
                minDistance = dist;
                closest = r;
            }
        }
        return closest;
    }

    public void selectRegion(String regionId, boolean animateCamera) {
        this.selectedRegionId = regionId;
        RegionModel region = dataManager.getRegionById(regionId);
        if (region == null) return;

        highlightRegionOnMap(regionId);

        tvRegionTitle.setText("Gobolka " + region.getName());
        tvRegionCapital.setText("Magaalo Madaxda: " + region.getCapital() + " • Bedka: " + region.getAreaKm2() + " km²");
        tvRegionOverview.setText(region.getOverview());
        tvRegionEconomy.setText(region.getEconomy() + "\n\n" + region.getAgriculture());

        List<DistrictModel> districts = dataManager.getDistrictsForRegion(regionId);
        DistrictAdapter adapter = new DistrictAdapter(districts, this::showDistrictDetailDialog);
        rvDistricts.setAdapter(adapter);

        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        if (animateCamera && mapLibreMap != null) {
            mapLibreMap.animateCamera(CameraUpdateFactory.newCameraPosition(
                    new CameraPosition.Builder()
                            .target(new LatLng(region.getLatitude(), region.getLongitude()))
                            .zoom(6.8)
                            .build()
            ));
        }
    }

    private void highlightRegionOnMap(String regionId) {
        if (mapLibreMap == null) return;

        try {
            Style style = mapLibreMap.getStyle();
            if (style == null) return;

            Expression selectedFilter = Expression.eq(
                    Expression.get("id"),
                    Expression.literal(regionId)
            );

            Layer selectedFill = style.getLayer("regions-selected-fill");
            if (selectedFill instanceof FillLayer) {
                ((FillLayer) selectedFill).setFilter(selectedFilter);
            }

            Layer selectedLine = style.getLayer("regions-selected-line");
            if (selectedLine instanceof LineLayer) {
                ((LineLayer) selectedLine).setFilter(selectedFilter);
            }

            Log.d(TAG, "Selected region highlighted: " + regionId);
        } catch (Exception e) {
            Log.e(TAG, "Error highlighting region", e);
        }
    }

    private void showDistrictDetailDialog(DistrictModel district) {
        if (district == null) return;

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_district_detail);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvTitle = dialog.findViewById(R.id.tvDistrictNameTitle);
        TextView tvSub = dialog.findViewById(R.id.tvDistrictParentRegion);
        TextView tvContent = dialog.findViewById(R.id.tvDistrictContent);

        RegionModel parentRegion = dataManager.getRegionById(district.getRegionId());
        String regionName = parentRegion != null ? parentRegion.getName() : "";

        tvTitle.setText("Degmada " + district.getName());
        tvSub.setText("Gobolka: " + regionName + " • Xarunta: " + district.getAdminCenter());

        StringBuilder sb = new StringBuilder();
        sb.append("📌 Qeybta: ").append(district.getLocation()).append("\n\n");
        sb.append("📜 Taariikhda: ").append(district.getHistory()).append("\n\n");
        sb.append("👨‍👩‍👧‍👦 Tirada Dadka: ").append(district.getPopulation()).append("\n\n");
        sb.append("🌾 Dhaqaalaha & Beeraha: ").append(district.getEconomy()).append("\n\n");
        sb.append("🐪 Xoolaha Nool: ").append(district.getLivestock()).append("\n\n");
        sb.append("🐟 Kaluumaysiga: ").append(district.getFishing()).append("\n\n");
        sb.append("💎 Khayraadka Dabiiciga: ").append(district.getNaturalResources()).append("\n\n");
        sb.append("🏛️ Meelaha Caanka Ah: ").append(district.getLandmarks());

        tvContent.setText(sb.toString());

        dialog.findViewById(R.id.btnCloseDistrictDialog).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btnOpenDistrictDetail).setOnClickListener(v -> {
            dialog.dismiss();
            UiUtils.openDistrict(this, district.getId());
        });
        dialog.show();
    }

    private void showSearchDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_search);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText etSearch = dialog.findViewById(R.id.etSearchQuery);
        RecyclerView rvResults = dialog.findViewById(R.id.rvSearchResults);
        rvResults.setLayoutManager(new LinearLayoutManager(this));

        List<SearchResult> initialList = new ArrayList<>();
        SearchResultAdapter adapter = new SearchResultAdapter(initialList, result -> {
            dialog.dismiss();
            if (result.getType() == SearchResult.Type.REGION) {
                selectRegion(result.getId(), true);
            } else {
                DistrictModel d = dataManager.getDistrictById(result.getId());
                if (d != null) {
                    selectRegion(d.getRegionId(), true);
                    showDistrictDetailDialog(d);
                }
            }
        });
        rvResults.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                List<SearchResult> filtered = dataManager.search(s.toString());
                SearchResultAdapter newAdapter = new SearchResultAdapter(filtered, result -> {
                    dialog.dismiss();
                    if (result.getType() == SearchResult.Type.REGION) {
                        selectRegion(result.getId(), true);
                    } else {
                        DistrictModel d = dataManager.getDistrictById(result.getId());
                        if (d != null) {
                            selectRegion(d.getRegionId(), true);
                            showDistrictDetailDialog(d);
                        }
                    }
                });
                rvResults.setAdapter(newAdapter);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        dialog.show();
    }

    private void showEncyclopediaDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_encyclopedia);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvContent = dialog.findViewById(R.id.tvEncContent);

        Button btnGeo = dialog.findViewById(R.id.btnEncGeo);
        Button btnHistory = dialog.findViewById(R.id.btnEncHistory);
        Button btnLivestock = dialog.findViewById(R.id.btnEncLivestock);
        Button btnAgri = dialog.findViewById(R.id.btnEncAgri);
        Button btnEconomy = dialog.findViewById(R.id.btnEncEconomy);

        btnGeo.setOnClickListener(v -> tvContent.setText(formatGeoContent()));
        btnHistory.setOnClickListener(v -> tvContent.setText(formatHistoryContent()));
        btnLivestock.setOnClickListener(v -> tvContent.setText(formatLivestockContent()));
        btnAgri.setOnClickListener(v -> tvContent.setText(formatAgriContent()));
        btnEconomy.setOnClickListener(v -> tvContent.setText(formatEconomyContent()));

        // Default content
        tvContent.setText(formatGeoContent());

        dialog.findViewById(R.id.btnCloseEncyclopedia).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private String formatGeoContent() {
        try {
            JSONObject obj = new JSONObject(dataManager.getGeographyJson());
            StringBuilder sb = new StringBuilder();
            sb.append("🌍 ").append(obj.optString("title")).append("\n\n");
            sb.append("• Bedka Dalka: ").append(obj.optInt("total_area_km2")).append(" km²\n");
            sb.append("• Dhererka Xeebta: ").append(obj.optInt("coastline_km")).append(" km (Ugu dheer Afrika)\n\n");

            sb.append("🌊 Webiyada Soomaaliya:\n");
            JSONArray rivers = obj.optJSONArray("rivers");
            if (rivers != null) {
                for (int i = 0; i < rivers.length(); i++) {
                    JSONObject r = rivers.getJSONObject(i);
                    sb.append("  - ").append(r.optString("name")).append(" (").append(r.optInt("length_km")).append(" km)\n");
                    sb.append("    Xadka Ka soo galka: ").append(r.optString("entry_point")).append("\n");
                    sb.append("    Dhamaadka: ").append(r.optString("end_point")).append("\n\n");
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return "Joqoraafiga Dalka Soomaaliya...";
        }
    }

    private String formatHistoryContent() {
        try {
            JSONObject obj = new JSONObject(dataManager.getHistoryJson());
            StringBuilder sb = new StringBuilder();
            sb.append("📜 ").append(obj.optString("title")).append("\n\n");
            sb.append("• Asalka Ereyga Soomaali: ").append(obj.optString("etymology")).append("\n\n");

            sb.append("🗓️ Taariikho La Xusuusto:\n");
            JSONArray dates = obj.optJSONArray("key_dates");
            if (dates != null) {
                for (int i = 0; i < dates.length(); i++) {
                    JSONObject d = dates.getJSONObject(i);
                    sb.append("  - ").append(d.optString("date")).append(": ").append(d.optString("event")).append("\n");
                }
            }

            sb.append("\n👥 13-kii Dhalinyaradii Aas-aastay S.Y.L (1943):\n");
            JSONArray syl = obj.optJSONArray("syl_founders");
            if (syl != null) {
                for (int i = 0; i < syl.length(); i++) {
                    sb.append("  ").append(i + 1).append(". ").append(syl.getString(i)).append("\n");
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return "Taariikhda Soomaaliya...";
        }
    }

    private String formatLivestockContent() {
        try {
            JSONObject obj = new JSONObject(dataManager.getLivestockJson());
            StringBuilder sb = new StringBuilder();
            sb.append("🐪 ").append(obj.optString("title")).append("\n\n");
            sb.append("• Ishkin: Geela iyo Lo'da\n");
            sb.append("• Ari: Riyaha iyo Idaha\n\n");

            sb.append("⏱️ Xilliyada Rimaada/Sidka Xayawaanka:\n");
            JSONArray g = obj.optJSONArray("gestation_periods");
            if (g != null) {
                for (int i = 0; i < g.length(); i++) {
                    JSONObject item = g.getJSONObject(i);
                    sb.append("  - ").append(item.optString("animal")).append(": ").append(item.opt("days")).append(" Beri\n");
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return "Xoolaha Nool...";
        }
    }

    private String formatAgriContent() {
        try {
            JSONObject obj = new JSONObject(dataManager.getAgricultureJson());
            StringBuilder sb = new StringBuilder();
            sb.append("🌾 ").append(obj.optString("title")).append("\n\n");
            sb.append("⏳ Bislaanshaha Dalagyada:\n");
            JSONArray crops = obj.optJSONArray("crops_maturation");
            if (crops != null) {
                for (int i = 0; i < crops.length(); i++) {
                    JSONObject c = crops.getJSONObject(i);
                    sb.append("  - ").append(c.optString("crop")).append(": ").append(c.opt("days")).append(" Beri\n");
                }
            }

            sb.append("\n🌳 Geed Miroodka Dabiiciga:\n");
            JSONArray fruits = obj.optJSONArray("wild_fruits");
            if (fruits != null) {
                for (int i = 0; i < fruits.length(); i++) {
                    sb.append("  • ").append(fruits.getString(i));
                    if ((i + 1) % 3 == 0) sb.append("\n");
                    else sb.append("   ");
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return "Beeraha Iyo Dalagyada...";
        }
    }

    private String formatEconomyContent() {
        try {
            JSONObject obj = new JSONObject(dataManager.getEconomyJson());
            StringBuilder sb = new StringBuilder();
            sb.append("💰 ").append(obj.optString("title")).append("\n\n");
            JSONObject pop = obj.optJSONObject("population_occupations");
            if (pop != null) {
                sb.append("👨‍👩‍👧‍👦 Qeybinta Dadka:\n");
                sb.append("  • Reer Miyi (Xoolo): ").append(pop.optString("nomadic_livestock")).append("\n");
                sb.append("  • Reer Magaal (Ganacsi): ").append(pop.optString("urban_trade")).append("\n");
                sb.append("  • Beeraley: ").append(pop.optString("farming")).append("\n");
                sb.append("  • Kaluumaysato: ").append(pop.optString("fishing")).append("\n\n");
            }

            sb.append("🏭 Warshadaha Taariikhiga:\n");
            JSONArray fac = obj.optJSONArray("historical_factories");
            if (fac != null) {
                for (int i = 0; i < fac.length(); i++) {
                    JSONObject f = fac.getJSONObject(i);
                    sb.append("  - ").append(f.optString("name")).append(" (").append(f.optString("year")).append(")\n");
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return "Dhaqaalaha...";
        }
    }

    // MapView Lifecycle Callbacks
    @Override
    protected void onStart() {
        super.onStart();
        mapView.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mapView.onStop();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelOnlineStyleTimeout();
        if (networkObserver != null) {
            networkObserver.stopObserving();
        }
        mapView.onDestroy();
    }
}