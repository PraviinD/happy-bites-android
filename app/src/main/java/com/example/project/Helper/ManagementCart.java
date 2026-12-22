package com.example.project.Helper;

import android.content.Context;
import android.widget.Toast;
import com.example.project.Domain.FoodDomain;
import com.example.project.Interface.ChangeNumberItemsListener;
import java.util.ArrayList;

public class ManagementCart {
  private Context context;
  private TinyDB tinyDB;
  private final String key;

  public ManagementCart(Context context) {
    this.context = context;
    key = "Cart." + com.example.project.Activity.Session.uid(context);
    this.tinyDB = new TinyDB(context);
  }

  public void insertFood(FoodDomain item) {
    ArrayList<FoodDomain> listFood = getListCard();
    boolean existAlready = false;
    int n = 0;
    for (int i = 0; i < listFood.size(); i++) {
      if (listFood.get(i).getTitle().equals(item.getTitle())) {
        existAlready = true;
        n = i;
        break;
      }
    }

    if (existAlready) {
      listFood.get(n).setNumberInCart(listFood.get(n).getNumberInCart() + item.getNumberInCart());
    } else {
      listFood.add(item);
    }

    tinyDB.putListObject(key, listFood);
    Toast.makeText(context, "Added to your cart", Toast.LENGTH_SHORT).show();
  }

  public ArrayList<FoodDomain> getListCard() {
    return tinyDB.getListObject(key);
  }

  public void plusNumberFood(
      ArrayList<FoodDomain> listfood,
      int position,
      ChangeNumberItemsListener changeNumberItemsListener) {
    listfood.get(position).setNumberInCart(listfood.get(position).getNumberInCart() + 1);
    tinyDB.putListObject(key, listfood);
    changeNumberItemsListener.changed();
  }

  public void MinusNumerFood(
      ArrayList<FoodDomain> listfood,
      int position,
      ChangeNumberItemsListener changeNumberItemsListener) {
    if (listfood.get(position).getNumberInCart() == 1) {
      listfood.remove(position);
    } else {
      listfood.get(position).setNumberInCart(listfood.get(position).getNumberInCart() - 1);
    }
    tinyDB.putListObject(key, listfood);
    changeNumberItemsListener.changed();
  }

  public void clear() {
    tinyDB.putListObject(key, new ArrayList<FoodDomain>());
  }

  public Double getTotalFee() {
    ArrayList<FoodDomain> listFood2 = getListCard();
    double fee = 0;
    for (int i = 0; i < listFood2.size(); i++) {
      fee = fee + (listFood2.get(i).getFee() * listFood2.get(i).getNumberInCart());
    }
    return fee;
  }
}
