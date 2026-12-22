package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.project.Adapter.PopularAdapter;
import com.example.project.Domain.FoodDomain;
import com.example.project.R;
import com.example.project.objects.Promotions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;

public class Dashboard extends AppCompatActivity {
  private final ArrayList<FoodDomain> catalog = new ArrayList<>();
  private final ArrayList<FoodDomain> products = new ArrayList<>();
  private final ArrayList<Promotions> offers = new ArrayList<>();
  private final Handler timer = new Handler(android.os.Looper.getMainLooper());
  private int index;
  private PopularAdapter adapter;
  private android.widget.EditText search;
  private final Runnable rotate =
      new Runnable() {
        public void run() {
          if (!offers.isEmpty()) {
            Promotions current = offers.get(index++ % offers.size());
            ((TextView) findViewById(R.id.textView6)).setText(current.getText1());
            ((TextView) findViewById(R.id.textView7)).setText(current.getText2());
          }
          timer.postDelayed(this, 10000);
        }
      };

  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    setContentView(R.layout.activity_dashboard);
    if (!Session.ready(this)) return;
    Session.navigation(this);
    findViewById(R.id.imageView3)
        .setOnClickListener(v -> startActivity(new Intent(this, Profile.class)));
    search = findViewById(R.id.editTextTextPersonName);
    RecyclerView view = findViewById(R.id.recyclerView2);
    view.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    adapter = new PopularAdapter(products);
    view.setAdapter(adapter);
    search.addTextChangedListener(
        new android.text.TextWatcher() {
          public void onTextChanged(CharSequence s, int start, int before, int count) {
            filter();
          }

          public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

          public void afterTextChanged(android.text.Editable s) {}
        });
    findViewById(R.id.textView8)
        .setOnClickListener(
            v -> {
              search.setText("");
              ((android.widget.ScrollView) findViewById(R.id.scrollView2))
                  .fullScroll(View.FOCUS_DOWN);
              view.scrollToPosition(0);
            });
    if (Session.sample(this)) {
      catalog.add(new FoodDomain("Rose Cake", "rose_cake", "Rose buttercream cake", 3200.0));
      catalog.add(new FoodDomain("Red Velvet", "redvelvet_cake", "Red velvet cake", 2800.0));
      catalog.add(new FoodDomain("Wedding Cake", "wedding", "Celebration cake", 4000.0));
      catalog.add(new FoodDomain("Cupcakes", "cupcakes", "Vanilla cupcakes", 650.0));
      filter();
    } else {
      load(
          "FoodItems",
          rows -> {
            catalog.clear();
            for (DataSnapshot row : rows.getChildren()) {
              String title = value(row, "foodName"), img = value(row, "foodImgLink");
              try {
                double price = Double.parseDouble(value(row, "foodPrice"));
                if (!title.trim().isEmpty() && price > 0 && price < 10000000)
                  catalog.add(
                      new FoodDomain(title, getImgName(img), value(row, "foodDesc"), price));
              } catch (NumberFormatException ignored) {
                /* Skip malformed product rows. */
              }
            }
            filter();
          });
      load(
          "Promotions",
          rows -> {
            offers.clear();
            for (DataSnapshot row : rows.getChildren())
              offers.add(new Promotions(value(row, "text1"), value(row, "text2")));
            if (!isFinishing() && !isDestroyed() && hasWindowFocus()) {
              timer.removeCallbacks(rotate);
              rotate.run();
            }
          });
    }
  }

  private String value(DataSnapshot row, String key) {
    Object v = row.child(key).getValue();
    return v == null ? "" : v.toString();
  }

  private interface Result {
    void accept(DataSnapshot rows);
  }

  private void load(String path, Result result) {
    FirebaseDatabase.getInstance()
        .getReference(path)
        .addListenerForSingleValueEvent(
            new ValueEventListener() {
              public void onDataChange(@NonNull DataSnapshot rows) {
                if (!isDestroyed()) result.accept(rows);
              }

              public void onCancelled(@NonNull DatabaseError e) {
                Session.message(Dashboard.this, "Could not load " + path);
              }
            });
  }

  private void filter() {
    String query = search.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
    products.clear();
    for (FoodDomain item : catalog)
      if (item.getTitle().toLowerCase(java.util.Locale.ROOT).contains(query)) products.add(item);
    adapter.notifyDataSetChanged();
    ((TextView) findViewById(R.id.textView10))
        .setText(products.isEmpty() ? "No products found" : "Products");
  }

  @Override
  protected void onResume() {
    super.onResume();
    ((TextView) findViewById(R.id.textView4)).setText("Hi " + UserObject.name);
    timer.removeCallbacks(rotate);
    rotate.run();
  }

  @Override
  protected void onPause() {
    timer.removeCallbacks(rotate);
    super.onPause();
  }

  public String getImgName(String url) {

    if (url.matches("rose_cake|redvelvet_cake|cupcakes|wedding|pizza1|pizza2")) return url;
    if (url.equalsIgnoreCase(
        "https://iambaker.net/wp-content/uploads/2013/09/pink-rose-cake-1200x900.jpg"))
      return "rose_cake";
    else {
      if (url.equalsIgnoreCase(
          "https://img-global.cpcdn.com/recipes/ff1d50a95e4ead44/1200x630cq70/photo.jpg")) {
        return "redvelvet_cake";
      } else {
        if (url.equalsIgnoreCase(
            "https://hips.hearstapps.com/hmg-prod.s3.amazonaws.com/images/green-wedding-shoes-cake-1563561633.jpg")) {
          return "wedding";
        } else {
          if (url.equalsIgnoreCase(
              "https://natashaskitchen.com/wp-content/uploads/2020/05/Vanilla-Cupcakes-3.jpg")) {
            return "cupcakes";
          } else {
            return "pizza1";
          }
        }
      }
    }
  }
}
