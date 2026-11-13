package com.example.somaliamap.model;

public class SearchResult {
    public enum Type {
        REGION,
        DISTRICT
    }

    private final String id;
    private final String name;
    private final String subtitle;
    private final Type type;
    private final String regionId;
    private final double latitude;
    private final double longitude;

    public SearchResult(String id, String name, String subtitle, Type type, String regionId, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.subtitle = subtitle;
        this.type = type;
        this.regionId = regionId;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSubtitle() { return subtitle; }
    public Type getType() { return type; }
    public String getRegionId() { return regionId; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
