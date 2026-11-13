package com.example.somaliamap.data;

import android.content.Context;
import android.util.Log;
import com.example.somaliamap.model.DistrictModel;
import com.example.somaliamap.model.RegionModel;
import com.example.somaliamap.model.SearchResult;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataManager {
    private static final String TAG = "DataManager";
    private static DataManager instance;

    private final Context context;
    private final Gson gson;
    private final ExecutorService executor;

    private List<RegionModel> regionList = new ArrayList<>();
    private List<DistrictModel> districtList = new ArrayList<>();
    private String geographyJson = "";
    private String historyJson = "";
    private String economyJson = "";
    private String agricultureJson = "";
    private String livestockJson = "";
    private String fishingJson = "";
    private String naturalResourcesJson = "";
    private String famousPlacesJson = "";
    private String sourcesJson = "";

    private boolean isLoaded = false;

    public interface OnDataLoadedListener {
        void onDataLoaded();
    }

    private DataManager(Context context) {
        this.context = context.getApplicationContext();
        this.gson = new Gson();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public static synchronized DataManager getInstance(Context context) {
        if (instance == null) {
            instance = new DataManager(context);
        }
        return instance;
    }

    public void loadData(OnDataLoadedListener listener) {
        if (isLoaded) {
            if (listener != null) listener.onDataLoaded();
            return;
        }

        executor.execute(() -> {
            try {
                String regionsStr = loadJsonFromAsset("data/regions.json");
                Type regionListType = new TypeToken<ArrayList<RegionModel>>(){}.getType();
                regionList = gson.fromJson(regionsStr, regionListType);

                String districtsStr = loadJsonFromAsset("data/districts.json");
                Type districtListType = new TypeToken<ArrayList<DistrictModel>>(){}.getType();
                districtList = gson.fromJson(districtsStr, districtListType);

                geographyJson = loadJsonFromAsset("data/geography.json");
                historyJson = loadJsonFromAsset("data/history.json");
                economyJson = loadJsonFromAsset("data/economy.json");
                agricultureJson = loadJsonFromAsset("data/agriculture.json");
                livestockJson = loadJsonFromAsset("data/livestock.json");
                fishingJson = loadJsonFromAsset("data/fishing.json");
                naturalResourcesJson = loadJsonFromAsset("data/natural_resources.json");
                famousPlacesJson = loadJsonFromAsset("data/famous_places.json");
                sourcesJson = loadJsonFromAsset("data/sources.json");

                isLoaded = true;
                Log.d(TAG, "Data loaded: " + regionList.size() + " regions, " + districtList.size() + " districts");
            } catch (Exception e) {
                Log.e(TAG, "Error loading JSON data", e);
            }

            if (listener != null) {
                listener.onDataLoaded();
            }
        });
    }

    private String loadJsonFromAsset(String fileName) {
        try {
            InputStream is = context.getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            int read = is.read(buffer);
            is.close();
            return new String(buffer, 0, read, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e(TAG, "Failed reading asset: " + fileName, e);
            return "";
        }
    }

    public List<RegionModel> getRegions() {
        return regionList;
    }

    public List<DistrictModel> getDistricts() {
        return districtList;
    }

    public RegionModel getRegionById(String regionId) {
        if (regionId == null) return null;
        for (RegionModel r : regionList) {
            if (r.getId().equalsIgnoreCase(regionId)) {
                return r;
            }
        }
        return null;
    }

    public RegionModel getRegionByName(String name) {
        if (name == null) return null;
        String query = normalize(name);
        for (RegionModel r : regionList) {
            if (matches(r.getName(), query) || matches(r.getOfficialName(), query) || matches(r.getCapital(), query)) {
                return r;
            }
            for (String alias : r.getAliases()) {
                if (matches(alias, query)) return r;
            }
        }
        return null;
    }

    public List<DistrictModel> getDistrictsForRegion(String regionId) {
        List<DistrictModel> result = new ArrayList<>();
        if (regionId == null) return result;
        for (DistrictModel d : districtList) {
            if (d.getRegionId() != null && d.getRegionId().equalsIgnoreCase(regionId)) {
                result.add(d);
            }
        }
        return result;
    }

    public int getDistrictCountForRegion(String regionId) {
        return getDistrictsForRegion(regionId).size();
    }

    public DistrictModel getDistrictById(String districtId) {
        if (districtId == null) return null;
        for (DistrictModel d : districtList) {
            if (d.getId().equalsIgnoreCase(districtId)) {
                return d;
            }
        }
        return null;
    }

    public List<SearchResult> search(String query) {
        List<SearchResult> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) return results;
        String q = normalize(query);

        for (RegionModel r : regionList) {
            boolean matched = matches(r.getName(), q)
                    || matches(r.getOfficialName(), q)
                    || matches(r.getCapital(), q)
                    || matches(r.getPcode(), q);
            if (!matched) {
                for (String alias : r.getAliases()) {
                    if (matches(alias, q)) {
                        matched = true;
                        break;
                    }
                }
            }

            if (matched) {
                results.add(new SearchResult(
                        r.getId(),
                        r.getName(),
                        "Gobolka • Magaalo Madaxda: " + safe(r.getCapital()),
                        SearchResult.Type.REGION,
                        r.getId(),
                        r.getLatitude(),
                        r.getLongitude()
                ));
            }
        }

        for (DistrictModel d : districtList) {
            boolean matched = matches(d.getName(), q)
                    || matches(d.getOfficialName(), q)
                    || matches(d.getAdminCenter(), q)
                    || matches(d.getPcode(), q);
            if (!matched) {
                for (String alias : d.getAliases()) {
                    if (matches(alias, q)) {
                        matched = true;
                        break;
                    }
                }
            }

            if (matched) {
                RegionModel parent = getRegionById(d.getRegionId());
                String regionName = parent != null ? parent.getName() : "";
                double lat = d.getLatitude() != 0 ? d.getLatitude() : (parent != null ? parent.getLatitude() : 5.0);
                double lng = d.getLongitude() != 0 ? d.getLongitude() : (parent != null ? parent.getLongitude() : 46.0);

                results.add(new SearchResult(
                        d.getId(),
                        d.getName(),
                        "Degmada • Gobolka " + regionName,
                        SearchResult.Type.DISTRICT,
                        d.getRegionId(),
                        lat,
                        lng
                ));
            }
        }

        return results;
    }

    private boolean matches(String value, String normalizedQuery) {
        return value != null && normalize(value).contains(normalizedQuery);
    }

    private String normalize(String value) {
        if (value == null) return "";
        return value.toLowerCase(Locale.ROOT)
                .replace('’', '\'')
                .replace('‘', '\'')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String safe(String value) {
        return value != null ? value : "";
    }

    public String getGeographyJson() { return geographyJson; }
    public String getHistoryJson() { return historyJson; }
    public String getEconomyJson() { return economyJson; }
    public String getAgricultureJson() { return agricultureJson; }
    public String getLivestockJson() { return livestockJson; }
    public String getFishingJson() { return fishingJson; }
    public String getNaturalResourcesJson() { return naturalResourcesJson; }
    public String getFamousPlacesJson() { return famousPlacesJson; }
    public String getSourcesJson() { return sourcesJson; }
    public boolean isLoaded() { return isLoaded; }
}
