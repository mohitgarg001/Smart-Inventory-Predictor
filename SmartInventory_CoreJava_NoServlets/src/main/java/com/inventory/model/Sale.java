package com.inventory.model;
public class Sale {
    private int id, productId, quantity;
    private String productName, soldAt;
    public Sale() {}
    public Sale(int id,int productId,String productName,int quantity,String soldAt){
        this.id=id;this.productId=productId;this.productName=productName;this.quantity=quantity;this.soldAt=soldAt;
    }
    public int getId(){return id;} public void setId(int v){id=v;}
    public int getProductId(){return productId;} public void setProductId(int v){productId=v;}
    public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
    public String getSoldAt(){return soldAt;} public void setSoldAt(String v){soldAt=v;}
}
