package com.example.project.Activity;

import com.example.project.Domain.FoodDomain;
import java.text.SimpleDateFormat;
import java.util.*;

final class Order {
  final double subtotal, tax, delivery, total;
  final Map<String, Object> data = new LinkedHashMap<>();

  static double round(double n) {
    return Math.round(n * 100.0) / 100.0;
  }

  static String money(double n) {
    return String.format(Locale.US, "LKR %.2f", n);
  }

  Order(List<FoodDomain> cart, String uid) {
    double sum = 0;
    Map<String, Object> items = new LinkedHashMap<>();
    for (FoodDomain item : cart) {
      Map<String, Object> row = new HashMap<>();
      row.put("title", item.getTitle());
      row.put("quantity", item.getNumberInCart());
      row.put("price", item.getFee());
      items.put("item" + items.size(), row);
      sum += item.getFee() * item.getNumberInCart();
    }
    subtotal = round(sum);
    tax = round(subtotal * .02);
    delivery = cart.isEmpty() ? 0 : 10;
    total = round(subtotal + tax + delivery);
    data.put("userId", uid);
    data.put("date", new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).format(new Date()));
    data.put("created", System.currentTimeMillis());
    data.put("items", items);
    data.put("subtotal", subtotal);
    data.put("tax", tax);
    data.put("delivery", delivery);
    data.put("total", total);
  }

  static String describe(Map<?, ?> data) {
    StringBuilder out = new StringBuilder("Order Date: " + data.get("date") + "\n");
    Object items = data.get("items");
    if (items instanceof Map)
      for (Object entry : ((Map<?, ?>) items).values()) {
        if (!(entry instanceof Map)) continue;
        Map<?, ?> row = (Map<?, ?>) entry;
        if (!(row.get("quantity") instanceof Number)) continue;
        int qty = ((Number) row.get("quantity")).intValue();
        out.append("\n").append(row.get("title")).append(" x").append(qty);
        if (row.get("price") instanceof Number)
          out.append("   ").append(money(qty * ((Number) row.get("price")).doubleValue()));
      }
    out.append("\n");
    for (String label : new String[] {"Subtotal", "Tax", "Delivery", "Total"}) {
      Object n = data.get(label.toLowerCase(Locale.US));
      if (n instanceof Number)
        out.append("\n").append(label).append(": ").append(money(((Number) n).doubleValue()));
    }
    return out.toString();
  }
}
