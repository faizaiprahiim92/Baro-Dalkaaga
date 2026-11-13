package com.example.somaliamap;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.somaliamap.data.DataManager;
import com.example.somaliamap.data.EducationCatalog;
import com.example.somaliamap.model.EducationCategory;
import com.google.android.material.appbar.MaterialToolbar;

public class EducationCategoryActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "extra_category_id";

    private String categoryId;
    private DataManager dataManager;

    private TextView tvTitle;
    private TextView tvIntro;
    private TextView tvContent;
    private ImageView ivIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_education_category);

        categoryId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        EducationCategory category = EducationCatalog.findCategory(this, categoryId);
        if (category == null) {
            Toast.makeText(this, R.string.education_unavailable, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarEducation);
        toolbar.setTitle(category.getTitle());
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTitle = findViewById(R.id.tvEducationTitle);
        tvIntro = findViewById(R.id.tvEducationIntro);
        tvContent = findViewById(R.id.tvEducationContent);
        ivIcon = findViewById(R.id.ivEducationIcon);

        tvTitle.setText(category.getTitle());
        tvIntro.setText(category.getDescription());
        ivIcon.setImageResource(category.getIconRes());

        dataManager = DataManager.getInstance(this);
        dataManager.loadData(() -> runOnUiThread(this::bindContent));
    }

    private void bindContent() {
        EducationCategory category = EducationCatalog.findCategory(this, categoryId);
        if (category == null) {
            tvContent.setText(R.string.education_unavailable);
            return;
        }
        tvContent.setText(EducationCatalog.getContent(this, categoryId, dataManager));
    }
}
