
package com.example.project.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import android.text.InputType;
import android.util.Patterns;
import androidx.appcompat.app.*;
import com.example.project.R;
import java.util.*;

public class Profile extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_profile);

        if (!Session.ready(this)) return;

        showDetails();

        findViewById(R.id.backButton)
                .setOnClickListener(v -> finish());

        findViewById(R.id.button2)
                .setOnClickListener(v -> edit());

        findViewById(R.id.textView4)
                .setOnClickListener(v -> edit());

        android.view.View notification =
                (android.view.View) findViewById(R.id.textView3).getParent();

        notification.setOnClickListener(v ->
                startActivity(new Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.parse("package:" + getPackageName()))));
    }

    private void showDetails() {
        ((TextView) findViewById(R.id.textView)).setText(UserObject.name);
        ((TextView) findViewById(R.id.textView2)).setText(UserObject.email);
        ((TextView) findViewById(R.id.textView4)).setText(UserObject.number);
        ((TextView) findViewById(R.id.textView10)).setText(UserObject.email);
        ((TextView) findViewById(R.id.textView11)).setText(UserObject.name);
    }

    private void edit() {

        boolean offline = Session.sample(this);

        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(48, 12, 48, 12);

        EditText name = new EditText(this);
        EditText phone = new EditText(this);
        EditText email = new EditText(this);

        name.setText(UserObject.name);
        name.setHint("Name");

        phone.setText(UserObject.number);
        phone.setHint("Phone");
        phone.setInputType(InputType.TYPE_CLASS_PHONE);

        email.setText(UserObject.email);
        email.setHint("Email address");
        email.setInputType(
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        email.setEnabled(offline);

        fields.addView(name);
        fields.addView(phone);
        fields.addView(email);

        if (!offline) {
            TextView note = new TextView(this);
            note.setText("Account email changes require verification.");
            fields.addView(note);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(fields)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .show();

        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

        save.setOnClickListener(v -> {

            String n = name.getText().toString().trim();
            String p = phone.getText().toString().trim();
            String e = offline
                    ? email.getText().toString().trim()
                    : UserObject.email;

            if (n.isEmpty() || n.length() > 80) {
                name.setError("Enter a name up to 80 characters");
                return;
            }

            if (!p.matches("[+0-9 ()-]{5,25}") ||
                    p.replaceAll("[^0-9]", "").length() < 5) {
                phone.setError("Enter a phone number");
                return;
            }

            if (offline &&
                    !Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                email.setError("Enter a valid email address");
                return;
            }

            Runnable done = () -> {
                UserObject.name = n;
                UserObject.number = p;
                UserObject.email = e;

                showDetails();
                dialog.dismiss();

                Session.message(this, "Profile saved");
            };

            if (offline) {
                boolean saved = Session.prefs(this).edit()
                        .putString("name", n)
                        .putString("phone", p)
                        .putString("email", e)
                        .commit();

                if (saved) {
                    done.run();
                } else {
                    Session.message(this, "Unable to save profile");
                }

                return;
            }

            Map<String, Object> values = new HashMap<>();
            values.put("Name", n);
            values.put("Phone", p);
            values.put("Email", UserObject.email);

            Session.save(this, save, "User",
                    Session.uid(this), values, done);
        });
    }
}
