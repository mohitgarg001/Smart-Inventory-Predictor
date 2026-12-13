package com.inventory.model;

public class Product {
    private int id;
    private String name, category, sku;
    private int quantity, reorderLevel;
    private double price;

    public Product() {}
    public Product(int id, String name, String category, String sku, int quantity, int reorderLevel, double price) {
        this.id=id; this.name=name; this.category=category; this.sku=sku;
        this.quantity=quantity; this.reorderLevel=reorderLevel; this.price=price;
    }
    public int getId(){return id;} public void setId(int v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getSku(){return sku;} public void setSku(String v){sku=v;}
    public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
    public int getReorderLevel(){return reorderLevel;} public void setReorderLevel(int v){reorderLevel=v;}
    public double getPrice(){return price;} public void setPrice(double v){price=v;}
    public boolean isLowStock(){return quantity<=reorderLevel;}
}
