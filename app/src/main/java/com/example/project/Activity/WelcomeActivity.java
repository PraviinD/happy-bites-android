package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.project.R;

public class WelcomeActivity extends AppCompatActivity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_welcome);

    final Button loginBtn = findViewById(R.id.btnWelcomeLogin);
    final Button signupBtn = findViewById(R.id.btnWelcomeSignup);
    if (Session.sample(this)) {
      loginBtn.setText("Try offline demo");
      signupBtn.setText("About demo");
      loginBtn.setOnClickListener(v -> startActivity(new Intent(this, Dashboard.class)));
      signupBtn.setOnClickListener(
          v ->
              Session.message(
                  this, "Sample orders stay here. Add Firebase configuration to enable accounts."));
      return;
    }

    loginBtn.setOnClickListener(
        new View.OnClickListener() {
          @Override
          public void onClick(View v) {

            // open register activity
            startActivity(new Intent(WelcomeActivity.this, Login.class));
          }
        });

    signupBtn.setOnClickListener(
        new View.OnClickListener() {
          @Override
          public void onClick(View v) {

            // open register activity
            startActivity(new Intent(WelcomeActivity.this, SignUp.class));
          }
        });
  }
}
