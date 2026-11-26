package com.fashionmirror.app;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class JsonHelper {

    public static List<ClothingItem> loadClothes(Context context) {
        List<ClothingItem> clothes = new ArrayList<>();

        try {
            InputStream inputStream =
                    context.getAssets().open("clothes.json");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream)
            );

            StringBuilder jsonText = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                jsonText.append(line);
            }

            reader.close();

            JSONObject jsonObject =
                    new JSONObject(jsonText.toString());

            JSONArray clothesArray =
                    jsonObject.getJSONArray("clothes");

            for (int i = 0; i < clothesArray.length(); i++) {
                JSONObject item = clothesArray.getJSONObject(i);

                ClothingItem clothing = new ClothingItem(
                        item.getInt("id"),
                        item.getString("name"),
                        item.getString("category"),
                        item.getString("gender"),
                        item.getDouble("price"),
                        item.getString("image")
                );

                clothes.add(clothing);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return clothes;
    }
}
