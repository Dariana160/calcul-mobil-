package com.fashionmirror.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class ProductDetailActivity extends AppCompatActivity {

    private int productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_product_detail);

        productId = getIntent().getIntExtra("id", -1);

        String name = getIntent().getStringExtra("name");
        String category = getIntent().getStringExtra("category");
        String gender = getIntent().getStringExtra("gender");
        String image = getIntent().getStringExtra("image");
        double price = getIntent().getDoubleExtra("price", 0);

        ImageView productImage = findViewById(R.id.productImage);
        TextView productName = findViewById(R.id.productName);
        TextView productCategory = findViewById(R.id.productCategory);
        TextView productGender = findViewById(R.id.productGender);
        TextView productPrice = findViewById(R.id.productPrice);
        Button favoriteButton = findViewById(R.id.favoriteButton);

        productName.setText(name);
        productCategory.setText("Categorie: " + category);
        productGender.setText("Colecție: " + gender);
        productPrice.setText(String.format("%.0f lei", price));

        Glide.with(this)
                .load(image)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(productImage);

        updateFavoriteButton(favoriteButton);

        favoriteButton.setOnClickListener(v -> {
            FavoritesManager.toggleFavorite(this, productId);
            updateFavoriteButton(favoriteButton);
        });
    }

    private void updateFavoriteButton(Button button) {
        if (FavoritesManager.isFavorite(this, productId)) {
            button.setText("♥ Elimină din favorite");
        } else {
            button.setText("♡ Adaugă la favorite");
        }
    }
}
