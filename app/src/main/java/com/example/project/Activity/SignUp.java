package com.example.project.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.project.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignUp extends AppCompatActivity {

  private FirebaseAuth firebaseAuth;
  private DatabaseReference userReference;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_sign_up);

    final EditText username = findViewById(R.id.inputUsername);
    final EditText email = findViewById(R.id.inputEmail);
    final EditText phone = findViewById(R.id.inputContactNo);
    final EditText password = findViewById(R.id.inputPassword);
    final EditText confirmPassword = findViewById(R.id.inputConfirmPassword);

    final Button signUpBtn = findViewById(R.id.btnSignUp);
    final TextView login = findViewById(R.id.Login);

    firebaseAuth = FirebaseAuth.getInstance();

    userReference = FirebaseDatabase.getInstance().getReference().child("User");

    signUpBtn.setOnClickListener(
        view -> {
          final String usernameTxt = username.getText().toString().trim();
          final String emailTxt = email.getText().toString().trim();
          final String phoneTxt = phone.getText().toString().trim();
          final String passwordTxt = password.getText().toString();
          final String confirmPasswordTxt = confirmPassword.getText().toString();

          if (usernameTxt.isEmpty()
              || emailTxt.isEmpty()
              || phoneTxt.isEmpty()
              || passwordTxt.isEmpty()
              || confirmPasswordTxt.isEmpty()) {

            Toast.makeText(SignUp.this, "Please fill all fields", Toast.LENGTH_SHORT).show();

            return;
          }

          if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailTxt).matches()) {

            Toast.makeText(SignUp.this, "Invalid email address", Toast.LENGTH_SHORT).show();

            return;
          }

          if (usernameTxt.length() > 80) {
            username.setError("Use up to 80 characters");
            return;
          }
          if (!phoneTxt.matches("[+0-9 ()-]{5,25}")
              || phoneTxt.replaceAll("[^0-9]", "").length() < 5) {
            phone.setError("Enter a valid number");
            return;
          }
          if (passwordTxt.length() < 8) {

            Toast.makeText(
                    SignUp.this, "Password must be at least 8 characters", Toast.LENGTH_SHORT)
                .show();

            return;
          }

          if (!isStrongPassword(passwordTxt)) {

            Toast.makeText(
                    SignUp.this,
                    "Password must include uppercase, lowercase, number and special character",
                    Toast.LENGTH_LONG)
                .show();

            return;
          }

          if (!passwordTxt.equals(confirmPasswordTxt)) {

            Toast.makeText(SignUp.this, "Passwords do not match", Toast.LENGTH_SHORT).show();

            return;
          }

          signUpBtn.setEnabled(false);

          firebaseAuth
              .createUserWithEmailAndPassword(emailTxt, passwordTxt)
              .addOnCompleteListener(
                  SignUp.this,
                  task -> {
                    if (!task.isSuccessful()) {

                      signUpBtn.setEnabled(true);

                      String errorMessage = "Sign up failed";

                      if (task.getException() != null && task.getException().getMessage() != null) {

                        errorMessage = task.getException().getMessage();
                      }

                      Toast.makeText(SignUp.this, errorMessage, Toast.LENGTH_LONG).show();

                      return;
                    }

                    FirebaseUser currentUser = firebaseAuth.getCurrentUser();

                    if (currentUser == null) {

                      signUpBtn.setEnabled(true);

                      Toast.makeText(
                              SignUp.this, "Unable to create user account", Toast.LENGTH_SHORT)
                          .show();

                      return;
                    }

                    String uid = currentUser.getUid();

                    saveUserProfile(uid, usernameTxt, currentUser.getEmail(), phoneTxt, signUpBtn);
                  });
        });

    login.setOnClickListener(
        view -> {
          startActivity(
              new android.content.Intent(this, Login.class)
                  .addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP));
          finish();
        });
  }

  private void saveUserProfile(
      String uid, String username, String email, String phone, Button signUpBtn) {

    DatabaseReference currentUserReference = userReference.child(uid);

    java.util.Map<String, Object> fields = new java.util.HashMap<>();
    fields.put("Name", username);
    fields.put("Email", email);
    fields.put("Phone", phone);
    currentUserReference
        .setValue(fields)
        .addOnCompleteListener(
            task -> {
              signUpBtn.setEnabled(true);

              if (task.isSuccessful()) {

                Reports.save(
                    this,
                    "Profile-" + uid,
                    "Name: " + username + "\nEmail: " + email + "\nPhone: " + phone);
                firebaseAuth.signOut();
                Toast.makeText(SignUp.this, "Successfully Signed Up", Toast.LENGTH_SHORT).show();

                startActivity(
                    new android.content.Intent(this, Login.class)
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();

              } else {

                Toast.makeText(
                        SignUp.this,
                        "Account created, but profile could not be saved",
                        Toast.LENGTH_LONG)
                    .show();
              }
            });
  }

  private boolean isStrongPassword(String password) {

    boolean hasUppercase = false;
    boolean hasLowercase = false;
    boolean hasNumber = false;
    boolean hasSpecialCharacter = false;

    for (char character : password.toCharArray()) {

      if (Character.isUpperCase(character)) {
        hasUppercase = true;

      } else if (Character.isLowerCase(character)) {
        hasLowercase = true;

      } else if (Character.isDigit(character)) {
        hasNumber = true;

      } else {
        hasSpecialCharacter = true;
      }
    }

    return hasUppercase && hasLowercase && hasNumber && hasSpecialCharacter;
  }
}
