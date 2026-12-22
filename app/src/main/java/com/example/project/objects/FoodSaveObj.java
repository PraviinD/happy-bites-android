package com.example.project.objects;

public class FoodSaveObj {

    String dateTime;
    String user;
    String foodTitle;
    String quantity;
    String total;

    public FoodSaveObj() {
    }

    public FoodSaveObj(String dateTime, String user, String foodTitle, String quantity, String total) {
        this.dateTime = dateTime;
        this.user = user;
        this.foodTitle = foodTitle;
        this.quantity = quantity;
        this.total = total;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getFoodTitle() {
        return foodTitle;
    }

    public void setFoodTitle(String foodTitle) {
        this.foodTitle = foodTitle;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }
}
