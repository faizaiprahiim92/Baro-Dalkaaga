package com.example.somaliamap.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DistrictModel implements Serializable {
    @SerializedName("id")
    private String id;

    @SerializedName("region_id")
    private String regionId;

    @SerializedName("name")
    private String name;

    @SerializedName("admin_center")
    private String adminCenter;

    @SerializedName("location")
    private String location;

    @SerializedName("history")
    private String history;

    @SerializedName("population")
    private String population;

    @SerializedName("economy")
    private String economy;

    @SerializedName("agriculture")
    private String agriculture;

    @SerializedName("livestock")
    private String livestock;

    @SerializedName("fishing")
    private String fishing;

    @SerializedName("natural_resources")
    private String naturalResources;

    @SerializedName("landmarks")
    private String landmarks;

    @SerializedName("features")
    private String features;

    @SerializedName("source_tag")
    private String sourceTag;

    @SerializedName("district_id")
    private String districtId;

    @SerializedName("pcode")
    private String pcode;

    @SerializedName("region_pcode")
    private String regionPcode;

    @SerializedName("official_name")
    private String officialName;

    @SerializedName("aliases")
    private List<String> aliases = new ArrayList<>();

    @SerializedName("area_km2")
    private double areaKm2;

    @SerializedName("latitude")
    private double latitude;

    @SerializedName("longitude")
    private double longitude;

    @SerializedName("coordinate_source")
    private String coordinateSource;

    @SerializedName("coordinate_status")
    private String coordinateStatus;

    @SerializedName("source")
    private String source;

    @SerializedName("source_url")
    private String sourceUrl;

    @SerializedName("source_version")
    private String sourceVersion;

    @SerializedName("verified_on")
    private String verifiedOn;

    @SerializedName("verification_status")
    private String verificationStatus;

    @SerializedName("content_status")
    private String contentStatus;

    @SerializedName("data_notes")
    private String dataNotes;

    public DistrictModel() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRegionId() { return regionId; }
    public void setRegionId(String regionId) { this.regionId = regionId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAdminCenter() { return adminCenter; }
    public void setAdminCenter(String adminCenter) { this.adminCenter = adminCenter; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getHistory() { return history; }
    public void setHistory(String history) { this.history = history; }

    public String getPopulation() { return population; }
    public void setPopulation(String population) { this.population = population; }

    public String getEconomy() { return economy; }
    public void setEconomy(String economy) { this.economy = economy; }

    public String getAgriculture() { return agriculture; }
    public void setAgriculture(String agriculture) { this.agriculture = agriculture; }

    public String getLivestock() { return livestock; }
    public void setLivestock(String livestock) { this.livestock = livestock; }

    public String getFishing() { return fishing; }
    public void setFishing(String fishing) { this.fishing = fishing; }

    public String getNaturalResources() { return naturalResources; }
    public void setNaturalResources(String naturalResources) { this.naturalResources = naturalResources; }

    public String getLandmarks() { return landmarks; }
    public void setLandmarks(String landmarks) { this.landmarks = landmarks; }

    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }

    public String getSourceTag() { return sourceTag; }
    public void setSourceTag(String sourceTag) { this.sourceTag = sourceTag; }

    public String getDistrictId() { return districtId; }
    public void setDistrictId(String districtId) { this.districtId = districtId; }

    public String getPcode() { return pcode; }
    public void setPcode(String pcode) { this.pcode = pcode; }

    public String getRegionPcode() { return regionPcode; }
    public void setRegionPcode(String regionPcode) { this.regionPcode = regionPcode; }

    public String getOfficialName() { return officialName; }
    public void setOfficialName(String officialName) { this.officialName = officialName; }

    public List<String> getAliases() { return aliases != null ? aliases : new ArrayList<>(); }
    public void setAliases(List<String> aliases) { this.aliases = aliases; }

    public double getAreaKm2() { return areaKm2; }
    public void setAreaKm2(double areaKm2) { this.areaKm2 = areaKm2; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getCoordinateSource() { return coordinateSource; }
    public void setCoordinateSource(String coordinateSource) { this.coordinateSource = coordinateSource; }

    public String getCoordinateStatus() { return coordinateStatus; }
    public void setCoordinateStatus(String coordinateStatus) { this.coordinateStatus = coordinateStatus; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getSourceVersion() { return sourceVersion; }
    public void setSourceVersion(String sourceVersion) { this.sourceVersion = sourceVersion; }

    public String getVerifiedOn() { return verifiedOn; }
    public void setVerifiedOn(String verifiedOn) { this.verifiedOn = verifiedOn; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public String getContentStatus() { return contentStatus; }
    public void setContentStatus(String contentStatus) { this.contentStatus = contentStatus; }

    public String getDataNotes() { return dataNotes; }
    public void setDataNotes(String dataNotes) { this.dataNotes = dataNotes; }
}
