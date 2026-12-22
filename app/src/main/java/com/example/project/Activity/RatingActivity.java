package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RatingBar;
import androidx.appcompat.app.AppCompatActivity;
import com.example.project.R;
import java.util.*;

public class RatingActivity extends AppCompatActivity {
  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    setContentView(R.layout.activity_rating);
    if (!Session.ready(this)) return;
    RatingBar bar = findViewById(R.id.simpleRatingBar);
    bar.setNumStars(5);
    bar.setStepSize(.5f);
    if (state == null) bar.setRating(3.5f);
    String id = getIntent().getStringExtra("order");
    if (id == null) {
      finish();
      return;
    }
    findViewById(R.id.btnSubmit)
        .setOnClickListener(
            v -> {
              Map<String, Object> data = new HashMap<>();
              data.put("userId", Session.uid(this));
              data.put("RatedValue", bar.getRating());
              Session.save(
                  this,
                  v,
                  "Rating",
                  id,
                  data,
                  () -> {
                    if (isFinishing() || isDestroyed()) return;
                    Session.message(this, "Thank you for your rating");
                    startActivity(
                        new Intent(this, Dashboard.class)
                            .addFlags(
                                Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
                    finish();
                  });
            });
  }
}
