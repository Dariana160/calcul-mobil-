package com.fashionmirror.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OutfitCreatorActivity extends AppCompatActivity {

    private Spinner spinnerTop, spinnerPants, spinnerShoes;
    private LinearLayout outfitPreview, savedOutfitsContainer;

    private List<ClothingItem> tops = new ArrayList<>();
    private List<ClothingItem> pants = new ArrayList<>();
    private List<ClothingItem> shoes = new ArrayList<>();
    private List<ClothingItem> allClothes;

    private static final String PREFS = "outfit_preferences";
    private static final String OUTFITS = "saved_outfits";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outfit_creator);

        spinnerTop = findViewById(R.id.spinnerTop);
        spinnerPants = findViewById(R.id.spinnerPants);
        spinnerShoes = findViewById(R.id.spinnerShoes);

        outfitPreview = findViewById(R.id.outfitPreview);
        savedOutfitsContainer = findViewById(R.id.savedOutfitsContainer);

        Button createButton = findViewById(R.id.createOutfitButton);
        Button saveButton = findViewById(R.id.saveOutfitButton);

        allClothes = JsonHelper.loadClothes(this);

        // Separăm produsele în funcție de categorie
        for (ClothingItem item : allClothes) {
            switch (item.getCategory()) {
                case "Bluze":
                    tops.add(item);
                    break;

                case "Pantaloni":
                    pants.add(item);
                    break;

                case "Incaltaminte":
                    shoes.add(item);
                    break;
            }
        }

        setupSpinner(spinnerTop, tops);
        setupSpinner(spinnerPants, pants);
        setupSpinner(spinnerShoes, shoes);

        createButton.setOnClickListener(v -> createOutfitPreview());
        saveButton.setOnClickListener(v -> saveOutfit());

        displaySavedOutfits();
    }

    private void setupSpinner(Spinner spinner, List<ClothingItem> items) {
        List<String> names = new ArrayList<>();

        for (ClothingItem item : items) {
            names.add(item.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                names
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    private ClothingItem getSelectedItem(Spinner spinner, List<ClothingItem> items) {
        int position = spinner.getSelectedItemPosition();

        if (position < 0 || position >= items.size()) {
            return null;
        }

        return items.get(position);
    }

    private void createOutfitPreview() {
        ClothingItem top = getSelectedItem(spinnerTop, tops);
        ClothingItem pant = getSelectedItem(spinnerPants, pants);
        ClothingItem shoe = getSelectedItem(spinnerShoes, shoes);

        if (top == null || pant == null || shoe == null) {
            Toast.makeText(this, "Nu există suficiente produse pentru ținută.", Toast.LENGTH_SHORT).show();
            return;
        }

        outfitPreview.removeAllViews();

        addPreviewItem("Partea de sus: ", top);
        addPreviewItem("Pantaloni: ", pant);
        addPreviewItem("Încălțăminte: ", shoe);

        double total = top.getPrice() + pant.getPrice() + shoe.getPrice();

        TextView totalText = new TextView(this);
        totalText.setText(String.format("Preț total: %.0f lei", total));
        totalText.setTextSize(19);
        totalText.setTextColor(0xFFA77B72);
        totalText.setPadding(0, 15, 0, 10);
        outfitPreview.addView(totalText);
    }

    private void addPreviewItem(String label, ClothingItem item) {
        TextView text = new TextView(this);

        text.setText(label + item.getName() + " - "
                + String.format("%.0f lei", item.getPrice()));

        text.setTextSize(16);
        text.setTextColor(0xFF292321);
        text.setPadding(0, 8, 0, 8);

        outfitPreview.addView(text);
    }

    private void saveOutfit() {
        ClothingItem top = getSelectedItem(spinnerTop, tops);
        ClothingItem pant = getSelectedItem(spinnerPants, pants);
        ClothingItem shoe = getSelectedItem(spinnerShoes, shoes);

        if (top == null || pant == null || shoe == null) {
            Toast.makeText(this, "Nu se poate salva ținuta.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);

            String savedData = preferences.getString(OUTFITS, "[]");
            JSONArray outfits = new JSONArray(savedData);

            JSONObject outfit = new JSONObject();
            outfit.put("top", top.getId());
            outfit.put("pants", pant.getId());
            outfit.put("shoes", shoe.getId());

            outfits.put(outfit);

            preferences.edit()
                    .putString(OUTFITS, outfits.toString())
                    .apply();

            Toast.makeText(this, "Ținuta a fost salvată!", Toast.LENGTH_SHORT).show();

            displaySavedOutfits();

        } catch (Exception e) {
            Toast.makeText(this, "A apărut o eroare la salvare.", Toast.LENGTH_SHORT).show();
        }
    }

    private void displaySavedOutfits() {
        savedOutfitsContainer.removeAllViews();

        SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        String savedData = preferences.getString(OUTFITS, "[]");

        try {
            JSONArray outfits = new JSONArray(savedData);

            if (outfits.length() == 0) {
                TextView emptyText = new TextView(this);
                emptyText.setText("Nu ai salvat încă nicio ținută.");
                emptyText.setTextSize(16);
                savedOutfitsContainer.addView(emptyText);
                return;
            }

            for (int i = 0; i < outfits.length(); i++) {
                JSONObject outfit = outfits.getJSONObject(i);

                int topId = outfit.getInt("top");
                int pantsId = outfit.getInt("pants");
                int shoesId = outfit.getInt("shoes");

                ClothingItem top = findItemById(topId);
                ClothingItem pant = findItemById(pantsId);
                ClothingItem shoe = findItemById(shoesId);

                if (top != null && pant != null && shoe != null) {
                    TextView savedText = new TextView(this);

                    savedText.setText(
                            "Ținuta " + (i + 1) + "\n"
                                    + top.getName() + " + "
                                    + pant.getName() + " + "
                                    + shoe.getName()
                    );

                    savedText.setTextSize(16);
                    savedText.setTextColor(0xFF292321);
                    savedText.setPadding(12, 15, 12, 15);
                    savedText.setBackgroundColor(0xFFFFFFFF);

                    LinearLayout.LayoutParams params =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    params.setMargins(0, 0, 0, 12);
                    savedText.setLayoutParams(params);

                    savedOutfitsContainer.addView(savedText);
                }
            }

        } catch (Exception e) {
            Toast.makeText(this, "Nu s-au putut încărca ținutele.", Toast.LENGTH_SHORT).show();
        }
    }

    private ClothingItem findItemById(int id) {
        for (ClothingItem item : allClothes) {
            if (item.getId() == id) {
                return item;
            }
        }

        return null;
    }
}