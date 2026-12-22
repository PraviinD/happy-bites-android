package com.example.project.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import com.example.project.R;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotpasswordActivity extends AppCompatActivity {

  private EditText forEmail;
  private Button okBtn;

  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    setContentView(R.layout.activity_forgotpassword);
    forEmail = findViewById(R.id.txtEmail);
    okBtn = findViewById(R.id.btnOk);
    findViewById(R.id.txtLogin).setOnClickListener(v -> finish());
    okBtn.setOnClickListener(
        v -> {
          String email = forEmail.getText().toString().trim();
          if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            forEmail.setError("Enter a valid email");
            return;
          }
          okBtn.setEnabled(false);
          FirebaseAuth.getInstance()
              .sendPasswordResetEmail(email)
              .addOnCompleteListener(
                  t -> {
                    okBtn.setEnabled(true);
                    if (t.isSuccessful()) {
                      Session.message(
                          this, "Check your inbox for a reset link if the account exists.");
                      finish();
                    } else Session.message(this, "Unable to request a reset. Try again later.");
                  });
        });
  }
}
