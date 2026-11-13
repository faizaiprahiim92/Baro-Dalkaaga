package com.example.somaliamap.model;

import androidx.annotation.DrawableRes;

public class EducationCategory {
    private final String id;
    private final String title;
    private final String description;
    private final int iconRes;

    public EducationCategory(String id, String title, String description, @DrawableRes int iconRes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconRes = iconRes;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getIconRes() { return iconRes; }
}
