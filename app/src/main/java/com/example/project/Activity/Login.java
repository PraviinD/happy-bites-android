package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.project.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Login extends AppCompatActivity {

  private FirebaseAuth firebaseAuth;
  private DatabaseReference userReference;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_login);

    final EditText email = findViewById(R.id.txtEmail);
    final EditText password = findViewById(R.id.txtPassword);
    final Button loginBtn = findViewById(R.id.btnLogin);
    final TextView forgetPassword = findViewById(R.id.txtForgetPass);
    final TextView signup = findViewById(R.id.txtSignup);

    firebaseAuth = FirebaseAuth.getInstance();
    userReference = FirebaseDatabase.getInstance().getReference().child("User");

    loginBtn.setOnClickListener(
        view -> {
          final String emailTxt = email.getText().toString().trim();
          final String passwordTxt = password.getText().toString();

          if (emailTxt.isEmpty() || passwordTxt.isEmpty()) {
            Toast.makeText(Login.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
          }

          loginBtn.setEnabled(false);

          firebaseAuth
              .signInWithEmailAndPassword(emailTxt, passwordTxt)
              .addOnCompleteListener(
                  Login.this,
                  task -> {
                    if (task.isSuccessful()) {

                      FirebaseUser currentUser = firebaseAuth.getCurrentUser();

                      if (currentUser == null) {
                        loginBtn.setEnabled(true);

                        Toast.makeText(
                                Login.this, "Unable to load user account", Toast.LENGTH_SHORT)
                            .show();

                        return;
                      }

                      loadUserProfile(currentUser.getUid(), loginBtn);

                    } else {

                      loginBtn.setEnabled(true);

                      String errorMessage = "Login failed";

                      if (task.getException() != null && task.getException().getMessage() != null) {

                        errorMessage = task.getException().getMessage();
                      }

                      Toast.makeText(Login.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                  });
        });

    signup.setOnClickListener(view -> startActivity(new Intent(Login.this, SignUp.class)));

    forgetPassword.setOnClickListener(
        view -> startActivity(new Intent(Login.this, ForgotpasswordActivity.class)));
  }

  private void loadUserProfile(String uid, Button loginBtn) {

    userReference
        .child(uid)
        .addListenerForSingleValueEvent(
            new ValueEventListener() {

              @Override
              public void onDataChange(@NonNull DataSnapshot snapshot) {

                loginBtn.setEnabled(true);

                if (!snapshot.exists()) {
                  UserObject.name = "Customer";
                  UserObject.email = firebaseAuth.getCurrentUser().getEmail();
                  UserObject.number = "";
                  Session.message(Login.this, "Please complete your profile");
                  startActivity(
                      new Intent(Login.this, Dashboard.class)
                          .addFlags(
                              Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                  startActivity(new Intent(Login.this, Profile.class));
                  finish();
                  return;
                }
                UserObject.name = snapshot.child("Name").getValue(String.class);

                UserObject.email = snapshot.child("Email").getValue(String.class);

                UserObject.number = snapshot.child("Phone").getValue(String.class);

                Toast.makeText(Login.this, "Successfully Logged in", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(Login.this, Dashboard.class);

                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
              }

              @Override
              public void onCancelled(@NonNull DatabaseError error) {

                loginBtn.setEnabled(true);

                Toast.makeText(
                        Login.this,
                        "Unable to load profile: " + error.getMessage(),
                        Toast.LENGTH_LONG)
                    .show();
              }
            });
  }
}
