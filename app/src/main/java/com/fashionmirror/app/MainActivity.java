package com.fashionmirror.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private LinearLayout clothesContainer;
    private LinearLayout categoryContainer;
    private TextView txtSectionTitle;

    private Button btnWomen;
    private Button btnMen;

    private List<ClothingItem> clothes;

    private String selectedGender = "Femei";
    private String selectedCategory = "Toate";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        clothesContainer = findViewById(R.id.clothesContainer);
        categoryContainer = findViewById(R.id.categoryContainer);
        txtSectionTitle = findViewById(R.id.txtSectionTitle);

        Button favoritesPageButton = findViewById(R.id.favoritesPageButton);

        favoritesPageButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });

        Button outfitCreatorButton = findViewById(R.id.outfitCreatorButton);

        outfitCreatorButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, OutfitCreatorActivity.class);
            startActivity(intent);
        });

        btnWomen = findViewById(R.id.btnWomen);
        btnMen = findViewById(R.id.btnMen);

        clothes = JsonHelper.loadClothes(this);

        btnWomen.setOnClickListener(v -> {
            selectedGender = "Femei";
            selectedCategory = "Toate";
            displayClothes();
        });

        btnMen.setOnClickListener(v -> {
            selectedGender = "Barbati";
            selectedCategory = "Toate";
            displayClothes();
        });

        displayClothes();
    }

    private void displayClothes() {

        clothesContainer.removeAllViews();

        if (selectedGender.equals("Femei")) {
            txtSectionTitle.setText("Haine femei");
        } else {
            txtSectionTitle.setText("Haine bărbați");
        }

        displayCategoryFilters();

        for (ClothingItem item : clothes) {

            boolean genderMatches =
                    item.getGender().equals(selectedGender)
                            || item.getGender().equals("Unisex");

            boolean categoryMatches =
                    selectedCategory.equals("Toate")
                            || item.getCategory().equals(selectedCategory);

            if (!genderMatches || !categoryMatches) {
                continue;
            }

            createProductCard(item);
        }

        if (clothesContainer.getChildCount() == 0) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("Nu există produse în această categorie.");
            emptyMessage.setTextSize(16);
            emptyMessage.setTextColor(Color.GRAY);
            emptyMessage.setGravity(Gravity.CENTER);
            emptyMessage.setPadding(20, 40, 20, 40);

            clothesContainer.addView(emptyMessage);
        }
    }

    private void displayCategoryFilters() {

        categoryContainer.removeAllViews();

        Set<String> categories = new LinkedHashSet<>();

        categories.add("Toate");

        for (ClothingItem item : clothes) {

            boolean genderMatches =
                    item.getGender().equals(selectedGender)
                            || item.getGender().equals("Unisex");

            if (genderMatches) {
                categories.add(item.getCategory());
            }
        }

        for (String category : categories) {

            Button categoryButton = new Button(this);
            categoryButton.setText(category);
            categoryButton.setAllCaps(false);
            categoryButton.setTextSize(13);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            dp(44)
                    );

            params.setMargins(0, 0, dp(8), 0);
            categoryButton.setLayoutParams(params);

            if (selectedCategory.equals(category)) {
                categoryButton.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.rgb(167, 123, 114)
                        )
                );
                categoryButton.setTextColor(Color.WHITE);
            } else {
                categoryButton.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.rgb(230, 220, 215)
                        )
                );
                categoryButton.setTextColor(Color.rgb(41, 35, 33));
            }

            categoryButton.setOnClickListener(v -> {
                selectedCategory = category;
                displayClothes();
            });

            categoryContainer.addView(categoryButton);
        }
    }

    private void createProductCard(ClothingItem item) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(12));
        card.setBackground(background);
        card.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(16));
        card.setLayoutParams(cardParams);

        ImageView productImage = new ImageView(this);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(220)
                );

        productImage.setLayoutParams(imageParams);
        productImage.setScaleType(ImageView.ScaleType.CENTER_CROP);

        Glide.with(this)
                .load(item.getImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(productImage);

        TextView name = new TextView(this);
        name.setText(item.getName());
        name.setTextSize(19);
        name.setTextColor(Color.rgb(41, 35, 33));
        name.setTypeface(null, Typeface.BOLD);
        name.setPadding(0, dp(12), 0, dp(4));

        TextView category = new TextView(this);
        category.setText(item.getCategory());
        category.setTextSize(14);
        category.setTextColor(Color.rgb(130, 115, 109));

        TextView price = new TextView(this);
        price.setText(
                String.format(Locale.getDefault(), "%.0f lei", item.getPrice())
        );
        price.setTextSize(17);
        price.setTextColor(Color.rgb(167, 123, 114));
        price.setTypeface(null, Typeface.BOLD);
        price.setPadding(0, dp(8), 0, 0);

        card.addView(productImage);
        card.addView(name);
        card.addView(category);
        card.addView(price);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);

            intent.putExtra("id", item.getId());
            intent.putExtra("name", item.getName());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("gender", item.getGender());
            intent.putExtra("price", item.getPrice());
            intent.putExtra("image", item.getImage());

            startActivity(intent);
        });

        clothesContainer.addView(card);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
