package com.example.project.Activity;

import com.example.project.Domain.FoodDomain;
import java.util.*;

public class OrderTest {
  public static void main(String[] args) {
    List<FoodDomain> cart = new ArrayList<>();
    assert new Order(cart, "a").total == 0;
    FoodDomain cake = new FoodDomain("Wedding Cake", "wedding", "Cake", 4000.0, 1);
    cart.add(cake);
    Order initial = new Order(cart, "a");
    assert initial.total == 4090;
    assert initial.tax == 80;
    cake.setNumberInCart(2);
    assert new Order(cart, "a").total == 8170;
    cart.add(new FoodDomain("Cupcakes", "cupcakes", "Vanilla", 650.0, 2));
    assert new Order(cart, "a").total == 9496;
    cart.clear();
    String receipt = Order.describe(initial.data);
    assert receipt.contains("Wedding Cake x1");
    assert receipt.contains("Total: LKR 4090.00");
    assert new Order(cart, "b").delivery == 0;
    System.out.println("Eight order assertions passed");
  }
}
