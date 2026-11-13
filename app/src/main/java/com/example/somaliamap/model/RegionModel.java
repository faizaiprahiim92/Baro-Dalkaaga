package com.example.somaliamap.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RegionModel implements Serializable {
    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("capital")
    private String capital;

    @SerializedName("area_km2")
    private double areaKm2;

    @SerializedName("population")
    private String population;

    @SerializedName("latitude")
    private double latitude;

    @SerializedName("longitude")
    private double longitude;

    @SerializedName("overview")
    private String overview;

    @SerializedName("climate")
    private String climate;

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

    @SerializedName("famous_places")
    private String famousPlaces;

    @SerializedName("transportation")
    private String transportation;

    @SerializedName("source_tag")
    private String sourceTag;

    @SerializedName("official_name")
    private String officialName;

    @SerializedName("pcode")
    private String pcode;

    @SerializedName("aliases")
    private List<String> aliases = new ArrayList<>();

    @SerializedName("legacy_area_km2")
    private double legacyAreaKm2;

    @SerializedName("district_count_ocha")
    private int districtCountOcha;

    @SerializedName("district_count_app")
    private int districtCountApp;

    @SerializedName("verification_status")
    private String verificationStatus;

    @SerializedName("source")
    private String source;

    @SerializedName("source_url")
    private String sourceUrl;

    @SerializedName("source_version")
    private String sourceVersion;

    @SerializedName("verified_on")
    private String verifiedOn;

    @SerializedName("content_status")
    private String contentStatus;

    @SerializedName("data_notes")
    private String dataNotes;

    @SerializedName("area_source")
    private String areaSource;

    @SerializedName("coordinate_source")
    private String coordinateSource;

    @SerializedName("capital_source")
    private String capitalSource;

    public RegionModel() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCapital() { return capital; }
    public void setCapital(String capital) { this.capital = capital; }

    public double getAreaKm2() { return areaKm2; }
    public void setAreaKm2(double areaKm2) { this.areaKm2 = areaKm2; }

    public String getPopulation() { return population; }
    public void setPopulation(String population) { this.population = population; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public String getClimate() { return climate; }
    public void setClimate(String climate) { this.climate = climate; }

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

    public String getFamousPlaces() { return famousPlaces; }
    public void setFamousPlaces(String famousPlaces) { this.famousPlaces = famousPlaces; }

    public String getTransportation() { return transportation; }
    public void setTransportation(String transportation) { this.transportation = transportation; }

    public String getSourceTag() { return sourceTag; }
    public void setSourceTag(String sourceTag) { this.sourceTag = sourceTag; }

    public String getOfficialName() { return officialName; }
    public void setOfficialName(String officialName) { this.officialName = officialName; }

    public String getPcode() { return pcode; }
    public void setPcode(String pcode) { this.pcode = pcode; }

    public List<String> getAliases() { return aliases != null ? aliases : new ArrayList<>(); }
    public void setAliases(List<String> aliases) { this.aliases = aliases; }

    public double getLegacyAreaKm2() { return legacyAreaKm2; }
    public void setLegacyAreaKm2(double legacyAreaKm2) { this.legacyAreaKm2 = legacyAreaKm2; }

    public int getDistrictCountOcha() { return districtCountOcha; }
    public void setDistrictCountOcha(int districtCountOcha) { this.districtCountOcha = districtCountOcha; }

    public int getDistrictCountApp() { return districtCountApp; }
    public void setDistrictCountApp(int districtCountApp) { this.districtCountApp = districtCountApp; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getSourceVersion() { return sourceVersion; }
    public void setSourceVersion(String sourceVersion) { this.sourceVersion = sourceVersion; }

    public String getVerifiedOn() { return verifiedOn; }
    public void setVerifiedOn(String verifiedOn) { this.verifiedOn = verifiedOn; }

    public String getContentStatus() { return contentStatus; }
    public void setContentStatus(String contentStatus) { this.contentStatus = contentStatus; }

    public String getDataNotes() { return dataNotes; }
    public void setDataNotes(String dataNotes) { this.dataNotes = dataNotes; }

    public String getAreaSource() { return areaSource; }
    public void setAreaSource(String areaSource) { this.areaSource = areaSource; }

    public String getCoordinateSource() { return coordinateSource; }
    public void setCoordinateSource(String coordinateSource) { this.coordinateSource = coordinateSource; }

    public String getCapitalSource() { return capitalSource; }
    public void setCapitalSource(String capitalSource) { this.capitalSource = capitalSource; }
}
