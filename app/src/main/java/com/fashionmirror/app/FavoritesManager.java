package com.fashionmirror.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoritesManager {

    private static final String PREFS = "fashion_preferences";
    private static final String FAVORITES = "favorite_products";

    private static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isFavorite(Context context, int id) {
        Set<String> favorites = getPreferences(context)
                .getStringSet(FAVORITES, new HashSet<>());

        return favorites.contains(String.valueOf(id));
    }

    public static void toggleFavorite(Context context, int id) {
        Set<String> favorites = new HashSet<>(
                getPreferences(context).getStringSet(FAVORITES, new HashSet<>())
        );

        String productId = String.valueOf(id);

        if (favorites.contains(productId)) {
            favorites.remove(productId);
        } else {
            favorites.add(productId);
        }

        getPreferences(context).edit()
                .putStringSet(FAVORITES, favorites)
                .apply();
    }

    public static Set<String> getFavorites(Context context) {
        return new HashSet<>(
                getPreferences(context).getStringSet(FAVORITES, new HashSet<>())
        );
    }
}
