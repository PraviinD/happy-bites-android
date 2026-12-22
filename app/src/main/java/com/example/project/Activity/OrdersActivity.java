package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.project.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;

public class OrdersActivity extends AppCompatActivity {

  private RecyclerView ordersRecyclerView;
  private TextView emptyOrdersTxt;

  private String exportText;

  private ArrayList<String> orderList;
  private SimpleOrdersAdapter ordersAdapter;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_orders);

    initView();
    setupRecyclerView();

    Session.navigation(this);
    if (savedInstanceState != null) exportText = savedInstanceState.getString("export");
  }

  private void initView() {

    ordersRecyclerView = findViewById(R.id.ordersRecyclerView);

    emptyOrdersTxt = findViewById(R.id.emptyOrdersTxt);
  }

  private void setupRecyclerView() {

    orderList = new ArrayList<>();

    ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

    ordersAdapter = new SimpleOrdersAdapter(orderList);

    ordersRecyclerView.setAdapter(ordersAdapter);
  }

  @Override
  protected void onResume() {
    super.onResume();
    loadOrders();
  }

  private void loadOrders() {
    if (!Session.ready(this)) return;
    String uid = Session.uid(this);
    java.util.List<java.util.Map<?, ?>> rows = new ArrayList<>();
    if (Session.sample(this)) {
      for (java.util.Map.Entry<String, ?> e : Session.prefs(this).getAll().entrySet())
        if (e.getKey().startsWith("Orders/"))
          rows.add(
              new com.google.gson.Gson().fromJson(e.getValue().toString(), java.util.Map.class));
      display(rows);
      return;
    }
    FirebaseDatabase.getInstance()
        .getReference("Orders")
        .orderByChild("userId")
        .equalTo(uid)
        .addListenerForSingleValueEvent(
            new ValueEventListener() {
              public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!uid.equals(Session.uid(OrdersActivity.this))) return;
                for (DataSnapshot child : snapshot.getChildren()) {
                  Object value = child.getValue();
                  if (value instanceof java.util.Map
                      && uid.equals(((java.util.Map<?, ?>) value).get("userId")))
                    rows.add((java.util.Map<?, ?>) value);
                }
                display(rows);
              }

              public void onCancelled(@NonNull DatabaseError error) {
                emptyOrdersTxt.setText("Unable to load orders. Check database permissions.");
                emptyOrdersTxt.setVisibility(View.VISIBLE);
              }
            });
  }

  private long time(java.util.Map<?, ?> row) {
    Object n = row.get("created");
    return n instanceof Number ? ((Number) n).longValue() : 0;
  }

  private void display(java.util.List<java.util.Map<?, ?>> rows) {
    java.util.Collections.sort(rows, (a, b) -> Long.compare(time(b), time(a)));
    emptyOrdersTxt.setText("You have no orders yet");
    orderList.clear();
    for (java.util.Map<?, ?> row : rows) orderList.add(Order.describe(row));
    ordersAdapter.notifyDataSetChanged();
    emptyOrdersTxt.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);
    ordersRecyclerView.setVisibility(orderList.isEmpty() ? View.GONE : View.VISIBLE);
  }

  @Override
  protected void onSaveInstanceState(Bundle state) {
    super.onSaveInstanceState(state);
    state.putString("export", exportText);
  }

  @Override
  protected void onActivityResult(int request, int result, Intent data) {
    super.onActivityResult(request, result, data);
    if (request != 42
        || result != RESULT_OK
        || data == null
        || data.getData() == null
        || exportText == null) return;
    try (java.io.OutputStream stream = getContentResolver().openOutputStream(data.getData())) {
      if (stream == null) throw new java.io.IOException();
      Reports.write(stream, "Order", exportText);
      Session.message(this, "PDF saved");
    } catch (Exception e) {
      Session.message(this, "Unable to save PDF");
    }
  }

  private class SimpleOrdersAdapter
      extends RecyclerView.Adapter<SimpleOrdersAdapter.OrderViewHolder> {

    private final ArrayList<String> orders;

    public SimpleOrdersAdapter(ArrayList<String> orders) {

      this.orders = orders;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(
        @NonNull android.view.ViewGroup parent, int viewType) {

      TextView textView = new TextView(OrdersActivity.this);

      textView.setLayoutParams(
          new RecyclerView.LayoutParams(
              RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));

      int padding = (int) (16 * getResources().getDisplayMetrics().density);

      textView.setPadding(padding, padding, padding, padding);

      textView.setTextSize(16);

      textView.setTextColor(getResources().getColor(android.R.color.black));

      textView.setBackgroundColor(getResources().getColor(android.R.color.white));

      return new OrderViewHolder(textView);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {

      holder.orderText.setOnClickListener(
          v -> {
            exportText = holder.orderText.getText().toString();
            Intent save =
                new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/pdf")
                    .putExtra(Intent.EXTRA_TITLE, "Happy Bites Order.pdf");
            try {
              startActivityForResult(save, 42);
            } catch (android.content.ActivityNotFoundException e) {
              Session.message(OrdersActivity.this, "File picker unavailable");
            }
          });
      holder.orderText.setText(orders.get(position));
    }

    @Override
    public int getItemCount() {
      return orders.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {

      TextView orderText;

      public OrderViewHolder(@NonNull View itemView) {

        super(itemView);

        orderText = (TextView) itemView;
      }
    }
  }
}
