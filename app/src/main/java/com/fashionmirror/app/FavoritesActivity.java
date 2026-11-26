package com.fashionmirror.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Set;

public class FavoritesActivity extends AppCompatActivity {

    private LinearLayout favoritesContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        favoritesContainer = findViewById(R.id.favoritesContainer);

        displayFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (favoritesContainer != null) {
            displayFavorites();
        }
    }

    private void displayFavorites() {
        favoritesContainer.removeAllViews();

        List<ClothingItem> allItems = JsonHelper.loadClothes(this);
        Set<String> favoriteIds = FavoritesManager.getFavorites(this);

        int count = 0;

        for (ClothingItem item : allItems) {
            if (favoriteIds.contains(String.valueOf(item.getId()))) {
                addFavoriteItem(item);
                count++;
            }
        }

        if (count == 0) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("Nu ai încă produse la favorite.");
            emptyMessage.setTextSize(17);
            emptyMessage.setPadding(0, 20, 0, 20);
            favoritesContainer.addView(emptyMessage);
        }
    }

    private void addFavoriteItem(ClothingItem item) {
        TextView product = new TextView(this);

        product.setText(item.getName() + " - "
                + String.format("%.0f lei", item.getPrice())
                + "\nApasă pentru detalii");

        product.setTextSize(18);
        product.setPadding(16, 20, 16, 20);
        product.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 12);
        product.setLayoutParams(params);

        product.setOnClickListener(v -> {
            Intent intent = new Intent(
                    FavoritesActivity.this,
                    ProductDetailActivity.class
            );

            intent.putExtra("id", item.getId());
            intent.putExtra("name", item.getName());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("gender", item.getGender());
            intent.putExtra("price", item.getPrice());
            intent.putExtra("image", item.getImage());

            startActivity(intent);
        });

        favoritesContainer.addView(product);
    }
}