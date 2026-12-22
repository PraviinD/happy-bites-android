package com.example.project.Activity;

import android.app.Activity;
import android.content.*;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.project.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.gson.Gson;
import java.util.*;

public final class Session {
  public static boolean sample(Context c) {
    return FirebaseApp.getApps(c).isEmpty();
  }

  public static SharedPreferences prefs(Context c) {
    return c.getSharedPreferences("sample", 0);
  }

  public static String uid(Context c) {
    return sample(c) ? "local" : FirebaseAuth.getInstance().getUid();
  }

  static void message(Context c, String msg) {
    Toast.makeText(c, msg, Toast.LENGTH_LONG).show();
  }

  static void logout(Activity a) {
    if (!sample(a)) FirebaseAuth.getInstance().signOut();
    UserObject.name = UserObject.email = UserObject.number = "";
    a.startActivity(
        new Intent(a, WelcomeActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
  }

  static boolean ready(Activity a) {
    if (uid(a) == null) {
      logout(a);
      return false;
    }
    if (sample(a)) {
      UserObject.name = prefs(a).getString("name", "Guest");
      UserObject.email = prefs(a).getString("email", "guest@example.com");
      UserObject.number = prefs(a).getString("phone", "");
    } else if (UserObject.name == null || UserObject.name.isEmpty()) {
      message(a, "Please sign in again to load your profile.");
      logout(a);
      return false;
    }
    return true;
  }

  static void navigation(Activity a) {
    open(a, R.id.card_btn, CartListActivity.class);
    open(a, R.id.homeBtn, Dashboard.class);
    open(a, R.id.ordersBtn, OrdersActivity.class);
    open(a, R.id.profileBtn, Profile.class);
    a.findViewById(R.id.settingsBtn)
        .setOnClickListener(
            v ->
                new AlertDialog.Builder(a)
                    .setTitle("Settings")
                    .setItems(
                        new String[] {"Profile", sample(a) ? "Exit demo" : "Sign out"},
                        (d, i) -> {
                          if (i == 0) a.startActivity(new Intent(a, Profile.class));
                          else logout(a);
                        })
                    .show());
  }

  private static void open(Activity a, int id, Class<?> screen) {
    a.findViewById(id)
        .setOnClickListener(
            v -> {
              if (a.getClass() != screen)
                a.startActivity(
                    new Intent(a, screen)
                        .addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            });
  }

  static void save(
      Activity a, View button, String group, String key, Map<String, Object> value, Runnable done) {
    save(a, button, group, key, value, done, () -> {});
  }

  static void save(
      Activity a,
      View button,
      String group,
      String key,
      Map<String, Object> value,
      Runnable done,
      Runnable failed) {
    String owner = uid(a);
    if (owner == null) {
      logout(a);
      return;
    }
    button.setEnabled(false);
    if (sample(a)) {
      boolean ok = prefs(a).edit().putString(group + "/" + key, new Gson().toJson(value)).commit();
      if (ok) done.run();
      else {
        failed.run();
        button.setEnabled(true);
        message(a, "Unable to save on this device.");
      }
      return;
    }
    FirebaseDatabase.getInstance()
        .getReference(group)
        .child(key)
        .setValue(value)
        .addOnCompleteListener(
            t -> {
              if (t.isSuccessful()) done.run();
              else {
                failed.run();
                button.setEnabled(true);
                message(a, "Save failed. Check the connection and database permissions.");
              }
            });
  }
}
