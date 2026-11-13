package com.example.somaliamap.data;

import android.content.Context;

import com.example.somaliamap.R;
import com.example.somaliamap.model.EducationCategory;
import com.example.somaliamap.model.RegionModel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class EducationCatalog {

    public static final String ID_GEOGRAPHY = "geography";
    public static final String ID_ECONOMY = "economy";
    public static final String ID_AGRICULTURE = "agriculture";
    public static final String ID_LIVESTOCK = "livestock";
    public static final String ID_FISHING = "fishing";
    public static final String ID_TRADE = "trade";
    public static final String ID_RESOURCES = "resources";
    public static final String ID_HISTORY = "history";
    public static final String ID_FAMOUS_PLACES = "famous_places";
    public static final String ID_ADMIN = "admin";

    private EducationCatalog() {}

    public static List<EducationCategory> getCategories(Context context) {
        List<EducationCategory> categories = new ArrayList<>();
        categories.add(new EducationCategory(ID_GEOGRAPHY,
                context.getString(R.string.category_geography),
                context.getString(R.string.category_geography_desc),
                R.drawable.ic_globe));
        categories.add(new EducationCategory(ID_ECONOMY,
                context.getString(R.string.category_economy),
                context.getString(R.string.category_economy_desc),
                R.drawable.ic_economy));
        categories.add(new EducationCategory(ID_AGRICULTURE,
                context.getString(R.string.category_agriculture),
                context.getString(R.string.category_agriculture_desc),
                R.drawable.ic_agriculture));
        categories.add(new EducationCategory(ID_LIVESTOCK,
                context.getString(R.string.category_livestock),
                context.getString(R.string.category_livestock_desc),
                R.drawable.ic_livestock));
        categories.add(new EducationCategory(ID_FISHING,
                context.getString(R.string.category_fishing),
                context.getString(R.string.category_fishing_desc),
                R.drawable.ic_fishing));
        categories.add(new EducationCategory(ID_TRADE,
                context.getString(R.string.category_trade),
                context.getString(R.string.category_trade_desc),
                R.drawable.ic_trade));
        categories.add(new EducationCategory(ID_RESOURCES,
                context.getString(R.string.category_resources),
                context.getString(R.string.category_resources_desc),
                R.drawable.ic_resources));
        categories.add(new EducationCategory(ID_HISTORY,
                context.getString(R.string.category_history),
                context.getString(R.string.category_history_desc),
                R.drawable.ic_history));
        categories.add(new EducationCategory(ID_FAMOUS_PLACES,
                context.getString(R.string.category_famous_places),
                context.getString(R.string.category_famous_places_desc),
                R.drawable.ic_landmark));
        categories.add(new EducationCategory(ID_ADMIN,
                context.getString(R.string.category_admin),
                context.getString(R.string.category_admin_desc),
                R.drawable.ic_admin));
        return categories;
    }

    public static EducationCategory findCategory(Context context, String categoryId) {
        if (categoryId == null) return null;
        for (EducationCategory category : getCategories(context)) {
            if (category.getId().equals(categoryId)) return category;
        }
        return null;
    }

    public static String getContent(Context context, String categoryId, DataManager dataManager) {
        if (categoryId == null || dataManager == null || !dataManager.isLoaded()) {
            return context.getString(R.string.education_unavailable);
        }

        if (ID_GEOGRAPHY.equals(categoryId)) return geographyContent(context, dataManager);
        if (ID_ECONOMY.equals(categoryId)) return economyContent(context, dataManager);
        if (ID_AGRICULTURE.equals(categoryId)) return agricultureContent(context, dataManager);
        if (ID_LIVESTOCK.equals(categoryId)) return livestockContent(context, dataManager);
        if (ID_FISHING.equals(categoryId)) return fishingContent(context, dataManager);
        if (ID_TRADE.equals(categoryId)) return tradeContent(context, dataManager);
        if (ID_RESOURCES.equals(categoryId)) return resourcesContent(context, dataManager);
        if (ID_HISTORY.equals(categoryId)) return historyContent(context, dataManager);
        if (ID_FAMOUS_PLACES.equals(categoryId)) return famousPlacesContent(context, dataManager);
        if (ID_ADMIN.equals(categoryId)) return adminContent(context, dataManager);
        return context.getString(R.string.education_unavailable);
    }

    private static String geographyContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getGeographyJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");
            sb.append("Bedka guud: ").append(formatInt(obj.optInt("total_area_km2"))).append(" km²\n");
            sb.append("Dhererka xeebta: ").append(formatInt(obj.optInt("coastline_km"))).append(" km\n\n");

            appendArray(sb, "Badaha ku xeeran", obj.optJSONArray("seas"));
            appendArray(sb, "Magaalooyinka xeebta", obj.optJSONArray("coastal_cities"));

            JSONArray rivers = obj.optJSONArray("rivers");
            if (rivers != null && rivers.length() > 0) {
                sb.append("Webiyada:\n");
                for (int i = 0; i < rivers.length(); i++) {
                    JSONObject river = rivers.getJSONObject(i);
                    sb.append("• ").append(river.optString("name"));
                    if (river.has("length_km")) {
                        sb.append(" (").append(formatInt(river.optInt("length_km"))).append(" km)");
                    }
                    sb.append("\n");
                    if (!isBlank(river.optString("entry_point"))) {
                        sb.append("  Bilowga: ").append(river.optString("entry_point")).append("\n");
                    }
                    appendInlineArray(sb, "  Magaalooyinka: ", river.optJSONArray("cities_crossed"));
                    if (!isBlank(river.optString("end_point"))) {
                        sb.append("  Dhamaadka: ").append(river.optString("end_point")).append("\n");
                    }
                    sb.append("\n");
                }
            }

            JSONObject distances = obj.optJSONObject("distances_from_mogadishu");
            if (distances != null && distances.length() > 0) {
                sb.append("Masaafooyinka laga bilaabo Muqdisho:\n");
                JSONArray names = distances.names();
                if (names != null) {
                    for (int i = 0; i < names.length(); i++) {
                        String place = names.getString(i);
                        sb.append("• ").append(place).append(": ").append(distances.optString(place)).append("\n");
                    }
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String economyContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getEconomyJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");

            JSONObject occupations = obj.optJSONObject("population_occupations");
            if (occupations != null) {
                sb.append("Qaybinta shaqada iyo dadka:\n");
                appendJsonValue(sb, "Reer Miyi (Xoolo dhaqato)", occupations.optString("nomadic_livestock"));
                appendJsonValue(sb, "Reer Magaal (Ganacsi iyo adeegyo)", occupations.optString("urban_trade"));
                appendJsonValue(sb, "Beeraley", occupations.optString("farming"));
                appendJsonValue(sb, "Kaluumaysato", occupations.optString("fishing"));
                sb.append("\n");
            }

            JSONArray factories = obj.optJSONArray("historical_factories");
            if (factories != null && factories.length() > 0) {
                sb.append("Warshadaha taariikhiga ah:\n");
                for (int i = 0; i < factories.length(); i++) {
                    JSONObject factory = factories.getJSONObject(i);
                    sb.append("• ").append(factory.optString("name"));
                    if (!isBlank(factory.optString("year"))) {
                        sb.append(" (").append(factory.optString("year")).append(")");
                    }
                    sb.append("\n");
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String agricultureContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getAgricultureJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");

            JSONArray crops = obj.optJSONArray("crops_maturation");
            if (crops != null && crops.length() > 0) {
                sb.append("Dalagyada iyo xilliga bislaanshaha:\n");
                for (int i = 0; i < crops.length(); i++) {
                    JSONObject crop = crops.getJSONObject(i);
                    sb.append("• ").append(crop.optString("crop")).append(": ");
                    Object days = crop.opt("days");
                    if (days instanceof Number) {
                        sb.append(((Number) days).intValue()).append(" maalmood");
                    } else {
                        sb.append(String.valueOf(days));
                    }
                    sb.append("\n");
                }
                sb.append("\n");
            }

            appendArray(sb, "Geedaha miroodka dabiiciga ah", obj.optJSONArray("wild_fruits"));
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String livestockContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getLivestockJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");

            JSONObject categories = obj.optJSONObject("categories");
            if (categories != null) {
                sb.append("Qaybaha xoolaha:\n");
                JSONArray names = categories.names();
                if (names != null) {
                    for (int i = 0; i < names.length(); i++) {
                        String key = names.getString(i);
                        sb.append("• ").append(key).append(": ").append(categories.optString(key)).append("\n");
                    }
                }
                sb.append("\n");
            }

            appendTerms(sb, "Geela", obj.optJSONObject("camel_terms"));
            appendTerms(sb, "Lo'da", obj.optJSONObject("cattle_terms"));
            appendTerms(sb, "Riyaha", obj.optJSONObject("goat_terms"));
            appendTerms(sb, "Idaha", obj.optJSONObject("sheep_terms"));

            JSONArray periods = obj.optJSONArray("gestation_periods");
            if (periods != null && periods.length() > 0) {
                sb.append("Xilliyada rimaada:\n");
                for (int i = 0; i < periods.length(); i++) {
                    JSONObject period = periods.getJSONObject(i);
                    Object days = period.opt("days");
                    sb.append("• ").append(period.optString("animal")).append(": ");
                    if (days instanceof Number) {
                        sb.append(((Number) days).intValue()).append(" maalmood");
                    } else {
                        sb.append(String.valueOf(days));
                    }
                    sb.append("\n");
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String fishingContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getFishingJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");
            if (!isBlank(obj.optString("coastline"))) {
                sb.append("Dhererka xeebta: ").append(obj.optString("coastline")).append("\n\n");
            }
            appendArray(sb, "Dekedaha iyo xarumaha kaluumaysiga", obj.optJSONArray("ports_and_hubs"));
            appendArray(sb, "Khayraadka muhiimka ah", obj.optJSONArray("key_resources"));
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String tradeContent(Context context, DataManager dataManager) {
        try {
            JSONObject economy = new JSONObject(dataManager.getEconomyJson());
            JSONObject fishing = new JSONObject(dataManager.getFishingJson());
            StringBuilder sb = new StringBuilder();
            sb.append(context.getString(R.string.category_trade)).append("\n\n");

            JSONObject occupations = economy.optJSONObject("population_occupations");
            if (occupations != null) {
                sb.append("Dadka ku hawlan ganacsiga iyo adeegyada:\n");
                appendJsonValue(sb, "Reer Magaal (Ganacsi iyo adeegyo)", occupations.optString("urban_trade"));
                appendJsonValue(sb, "Beeraley", occupations.optString("farming"));
                appendJsonValue(sb, "Kaluumaysato", occupations.optString("fishing"));
                sb.append("\n");
            }

            appendArray(sb, "Dekedaha ganacsiga", fishing.optJSONArray("ports_and_hubs"));

            JSONArray factories = economy.optJSONArray("historical_factories");
            if (factories != null && factories.length() > 0) {
                sb.append("Warshadaha taariikhiga ah:\n");
                for (int i = 0; i < factories.length(); i++) {
                    JSONObject factory = factories.getJSONObject(i);
                    sb.append("• ").append(factory.optString("name"));
                    if (!isBlank(factory.optString("year"))) {
                        sb.append(" (").append(factory.optString("year")).append(")");
                    }
                    sb.append("\n");
                }
                sb.append("\n");
            }

            sb.append(context.getString(R.string.education_trade_note));
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String resourcesContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getNaturalResourcesJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");
            appendArray(sb, "Khayraadka dabiiciga ah", obj.optJSONArray("resources"));
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String historyContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getHistoryJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");
            if (!isBlank(obj.optString("etymology"))) {
                sb.append("Asalka magaca Soomaali:\n").append(obj.optString("etymology")).append("\n\n");
            }

            appendArray(sb, "Magacyada taariikhiga ah", obj.optJSONArray("historical_names"));

            JSONArray dates = obj.optJSONArray("key_dates");
            if (dates != null && dates.length() > 0) {
                sb.append("Taariikho muhiim ah:\n");
                for (int i = 0; i < dates.length(); i++) {
                    JSONObject date = dates.getJSONObject(i);
                    sb.append("• ").append(date.optString("date")).append(": ")
                            .append(date.optString("event")).append("\n");
                }
                sb.append("\n");
            }

            JSONArray founders = obj.optJSONArray("syl_founders");
            if (founders != null && founders.length() > 0) {
                sb.append("Aasaasayaashii S.Y.L:\n");
                for (int i = 0; i < founders.length(); i++) {
                    sb.append(i + 1).append(". ").append(founders.optString(i)).append("\n");
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String famousPlacesContent(Context context, DataManager dataManager) {
        try {
            JSONObject obj = new JSONObject(dataManager.getFamousPlacesJson());
            StringBuilder sb = new StringBuilder();
            sb.append(obj.optString("title")).append("\n\n");
            JSONArray landmarks = obj.optJSONArray("landmarks");
            if (landmarks != null && landmarks.length() > 0) {
                for (int i = 0; i < landmarks.length(); i++) {
                    JSONObject landmark = landmarks.getJSONObject(i);
                    sb.append("• ").append(landmark.optString("name")).append("\n");
                    if (!isBlank(landmark.optString("description"))) {
                        sb.append("  ").append(landmark.optString("description")).append("\n");
                    }
                    sb.append("\n");
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return context.getString(R.string.education_unavailable);
        }
    }

    private static String adminContent(Context context, DataManager dataManager) {
        List<RegionModel> regions = dataManager.getRegions();
        if (regions == null || regions.isEmpty()) {
            return context.getString(R.string.education_unavailable);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(context.getString(R.string.category_admin)).append("\n\n");
        for (RegionModel region : regions) {
            sb.append("• ").append(region.getName());
            if (!isBlank(region.getPcode())) {
                sb.append(" (").append(region.getPcode()).append(")");
            }
            sb.append("\n");
            if (!isBlank(region.getCapital())) {
                sb.append("  Magaalo Madaxda: ").append(region.getCapital()).append("\n");
            }
            sb.append("  Degmooyinka: ")
                    .append(dataManager.getDistrictCountForRegion(region.getId()))
                    .append("\n\n");
        }
        sb.append(context.getString(R.string.education_admin_note));
        return sb.toString().trim();
    }

    private static void appendTerms(StringBuilder sb, String label, JSONObject terms) {
        if (terms == null || terms.length() == 0) return;
        sb.append(label).append(":\n");
        JSONArray names = terms.names();
        if (names == null) return;
        for (int i = 0; i < names.length(); i++) {
            String key = names.optString(i);
            sb.append("• ").append(key).append(": ").append(terms.optString(key)).append("\n");
        }
        sb.append("\n");
    }

    private static void appendArray(StringBuilder sb, String label, JSONArray values) {
        if (values == null || values.length() == 0) return;
        sb.append(label).append(":\n");
        for (int i = 0; i < values.length(); i++) {
            sb.append("• ").append(values.optString(i)).append("\n");
        }
        sb.append("\n");
    }

    private static void appendInlineArray(StringBuilder sb, String label, JSONArray values) {
        if (values == null || values.length() == 0) return;
        sb.append(label);
        for (int i = 0; i < values.length(); i++) {
            if (i > 0) sb.append(" • ");
            sb.append(values.optString(i));
        }
        sb.append("\n");
    }

    private static void appendJsonValue(StringBuilder sb, String label, String value) {
        if (isBlank(value)) return;
        sb.append("• ").append(label).append(": ").append(value).append("\n");
    }

    private static String formatInt(int value) {
        return String.format(Locale.US, "%,d", value);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
