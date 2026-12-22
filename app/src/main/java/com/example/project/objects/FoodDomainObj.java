package com.example.project.objects;

import java.io.Serializable;

public class FoodDomainObj  {

    String foodDesc;
    String foodId;
    String foodImgLink;
    String foodName;
    String foodPrice;

    public FoodDomainObj() {
    }

    public FoodDomainObj(String foodDesc, String foodId, String foodImgLink, String foodName, String foodPrice) {
        this.foodDesc = foodDesc;
        this.foodId = foodId;
        this.foodImgLink = foodImgLink;
        this.foodName = foodName;
        this.foodPrice = foodPrice;
    }


    public String getFoodDesc() {
        return foodDesc;
    }

    public void setFoodDesc(String foodDesc) {
        this.foodDesc = foodDesc;
    }

    public String getFoodId() {
        return foodId;
    }

    public void setFoodId(String foodId) {
        this.foodId = foodId;
    }

    public String getFoodImgLink() {
        return foodImgLink;
    }

    public void setFoodImgLink(String foodImgLink) {
        this.foodImgLink = foodImgLink;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getFoodPrice() {
        return foodPrice;
    }

    public void setFoodPrice(String foodPrice) {
        this.foodPrice = foodPrice;
    }
}
