package com.example.somaliamap.util;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.somaliamap.DistrictDetailActivity;
import com.example.somaliamap.DistrictListActivity;
import com.example.somaliamap.EducationCategoryActivity;
import com.example.somaliamap.MainActivity;
import com.example.somaliamap.R;
import com.example.somaliamap.RegionDetailActivity;

import java.util.Locale;

public final class UiUtils {

    private UiUtils() {}

    public static boolean isUsable(String value) {
        if (value == null) return false;
        String trimmed = value.trim();
        if (trimmed.isEmpty()) return false;
        return !trimmed.equalsIgnoreCase("Lama yaqaan")
                && !trimmed.equalsIgnoreCase("Unknown")
                && !trimmed.equalsIgnoreCase("N/A")
                && !trimmed.equalsIgnoreCase("None")
                && !trimmed.equalsIgnoreCase("null");
    }

    public static String orUnavailable(Context context, String value) {
        return isUsable(value) ? value : context.getString(R.string.data_unavailable);
    }

    public static String formatArea(Context context, double areaKm2) {
        if (areaKm2 <= 0) return context.getString(R.string.data_unavailable);
        return String.format(Locale.US, "%,.1f km²", areaKm2);
    }

    public static String formatCoordinates(Context context, double latitude, double longitude) {
        if (latitude == 0 || longitude == 0) {
            return context.getString(R.string.data_unavailable);
        }
        return context.getString(R.string.coordinates_format, latitude, longitude);
    }

    public static String verificationLabel(Context context, String verificationStatus) {
        if (verificationStatus != null && verificationStatus.startsWith("verified")) {
            return context.getString(R.string.verified_admin_data);
        }
        return context.getString(R.string.requires_verification);
    }

    public static String sourceLine(Context context, String source, String version, String verifiedOn) {
        String sourceName = isUsable(source)
                ? source
                : context.getString(R.string.verified_ocha_v03);
        StringBuilder sb = new StringBuilder();
        sb.append(context.getString(R.string.source_label)).append(": ").append(sourceName);
        if (isUsable(version)) {
            sb.append(" • ").append(version);
        }
        if (isUsable(verifiedOn)) {
            sb.append("\n").append(context.getString(R.string.verified_on_format, verifiedOn));
        }
        return sb.toString();
    }

    public static void addSection(Context context, LinearLayout container, int iconRes,
                                  String title, String body) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_info_section, container, false);
        ImageView icon = view.findViewById(R.id.ivSectionIcon);
        TextView titleView = view.findViewById(R.id.tvSectionTitle);
        TextView bodyView = view.findViewById(R.id.tvSectionBody);

        icon.setImageResource(iconRes);
        titleView.setText(title);
        bodyView.setText(isUsable(body) || "Aan lahayn".equalsIgnoreCase(body)
                ? body
                : context.getString(R.string.data_unavailable));
        container.addView(view);
    }

    public static void openMap(Context context, String regionId, String districtId) {
        Intent intent = new Intent(context, MainActivity.class);
        if (isUsable(regionId)) intent.putExtra(MainActivity.EXTRA_REGION_ID, regionId);
        if (isUsable(districtId)) intent.putExtra(MainActivity.EXTRA_DISTRICT_ID, districtId);
        if (!(context instanceof android.app.Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(intent);
    }

    public static void openRegion(Context context, String regionId) {
        Intent intent = new Intent(context, RegionDetailActivity.class);
        intent.putExtra(RegionDetailActivity.EXTRA_REGION_ID, regionId);
        context.startActivity(intent);
    }

    public static void openDistrictList(Context context, String regionId) {
        Intent intent = new Intent(context, DistrictListActivity.class);
        intent.putExtra(DistrictListActivity.EXTRA_REGION_ID, regionId);
        context.startActivity(intent);
    }

    public static void openDistrict(Context context, String districtId) {
        Intent intent = new Intent(context, DistrictDetailActivity.class);
        intent.putExtra(DistrictDetailActivity.EXTRA_DISTRICT_ID, districtId);
        context.startActivity(intent);
    }

    public static void openEducation(Context context, String categoryId) {
        Intent intent = new Intent(context, EducationCategoryActivity.class);
        intent.putExtra(EducationCategoryActivity.EXTRA_CATEGORY_ID, categoryId);
        context.startActivity(intent);
    }
}
