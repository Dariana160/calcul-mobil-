package com.fashionmirror.app;

public class ClothingItem implements java.io.Serializable {
    private int id;
    private String name;
    private String category;
    private String gender;
    private double price;
    private String image;

    public ClothingItem(int id, String name, String category,
                        String gender, double price, String image) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.gender = gender;
        this.price = price;
        this.image = image;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getGender() {
        return gender;
    }

    public double getPrice() {
        return price;
    }

    public String getImage() {
        return image;
    }
}
