package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.example.project.Adapter.CartListAdapter;
import com.example.project.Domain.FoodDomain;
import com.example.project.Helper.ManagementCart;
import com.example.project.R;
import java.util.*;

public class CartListActivity extends AppCompatActivity {
  private ManagementCart cart;
  private RecyclerView list;
  private ArrayList<FoodDomain> items;
  // A pending cloud write may outlive this screen. Guard duplicate taps per account.
  private static final Set<String> pending = new HashSet<>();
  private boolean saving;

  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    setContentView(R.layout.activity_card_list);
    if (!Session.ready(this)) return;
    cart = new ManagementCart(this);
    list = findViewById(R.id.recyclerview);
    list.setLayoutManager(new LinearLayoutManager(this));
    list.setNestedScrollingEnabled(false);
    Session.navigation(this);
    findViewById(R.id.textView16).setOnClickListener(this::checkout);
  }

  @Override
  protected void onResume() {
    super.onResume();
    if (cart == null || saving) return;
    items = cart.getListCard();
    list.setAdapter(new CartListAdapter(items, this, this::refresh));
    refresh();
  }

  private void amount(int id, double value) {
    ((TextView) findViewById(id)).setText(Order.money(value));
  }

  private void refresh() {
    boolean empty = items.isEmpty();
    findViewById(R.id.emptyTxt).setVisibility(empty ? View.VISIBLE : View.GONE);
    findViewById(R.id.scrollView4).setVisibility(empty ? View.GONE : View.VISIBLE);
    Order q = new Order(items, Session.uid(this));
    amount(R.id.totalFeeTxt, q.subtotal);
    amount(R.id.taxTxt, q.tax);
    amount(R.id.deliveryTxt, q.delivery);
    amount(R.id.totalTxt, q.total);
  }

  private void checkout(View button) {
    if (saving || items.isEmpty() || !Session.ready(this)) return;
    String owner = Session.uid(this);
    if (!pending.add(owner)) {
      Session.message(this, "An order is still pending. Check My Orders before retrying.");
      return;
    }
    saving = true;
    String id = UUID.randomUUID().toString();
    Order order = new Order(items, Session.uid(this));
    String customer = UserObject.name;
    String snapshot = new com.google.gson.Gson().toJson(items);
    list.setVisibility(View.GONE);
    ((TextView) button).setText("Saving order…");
    Session.save(
        this,
        button,
        "Orders",
        id,
        order.data,
        () -> {
          pending.remove(owner);
          if (snapshot.equals(new com.google.gson.Gson().toJson(cart.getListCard()))) cart.clear();
          Reports.save(
              this, "Order-" + id, "Customer: " + customer + "\n" + Order.describe(order.data));
          if (isFinishing() || isDestroyed() || !owner.equals(Session.uid(this))) return;
          if (!hasWindowFocus() && !Session.sample(this)) {
            finish();
            return;
          }
          Session.message(
              this,
              Session.sample(this) ? "Demo order saved locally" : "Order successfully placed");
          startActivity(new Intent(this, FeedbackActivity.class).putExtra("order", id));
          finish();
        },
        () -> {
          pending.remove(owner);
          saving = false;
          list.setVisibility(View.VISIBLE);
          ((TextView) button).setText("Checkout");
        });
  }
}
