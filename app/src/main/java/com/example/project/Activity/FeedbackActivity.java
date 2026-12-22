package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.project.R;
import java.util.*;

public class FeedbackActivity extends AppCompatActivity {
  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    setContentView(R.layout.activity_feedback);
    if (!Session.ready(this)) return;
    EditText name = findViewById(R.id.username), comment = findViewById(R.id.comments);
    name.setText(UserObject.name);
    String id = getIntent().getStringExtra("order");
    if (id == null) {
      finish();
      return;
    }
    findViewById(R.id.btnSignUp)
        .setOnClickListener(
            v -> {
              String text = comment.getText().toString().trim(),
                  author = name.getText().toString().trim();
              if (author.isEmpty() || author.length() > 80) {
                name.setError("Enter your name");
                return;
              }
              if (text.isEmpty() || text.length() > 1000) {
                comment.setError("Enter 1 to 1000 characters");
                return;
              }
              Map<String, Object> data = new HashMap<>();
              data.put("userId", Session.uid(this));
              data.put("Name", author);
              data.put("Comment", text);
              Session.save(
                  this,
                  v,
                  "Feedback",
                  id,
                  data,
                  () -> {
                    Reports.save(this, "Feedback-" + id, author + "\n" + text);
                    if (isFinishing() || isDestroyed()) return;
                    startActivity(new Intent(this, RatingActivity.class).putExtra("order", id));
                    finish();
                  });
            });
  }
}
