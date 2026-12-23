package com.nooru.editingagent;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.Scanner;

/**
 * The course, inside the app: every module and lesson as a row. Lessons that already carry steps open
 * them; the rest say plainly that their steps are still to come, and fill in when the data file does.
 */
public class LearnActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#FBFAF7"));
        root.setPadding(dp(16), dp(18), dp(16), dp(18));

        TextView title = new TextView(this);
        title.setText("Katrokkom");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        title.setTextColor(Color.parseColor("#111111"));
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Course modules-um, ippo ready-a irukura CapCut lessons-um. Steps irukura lesson-a thattunga.");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setPadding(0, dp(6), 0, dp(12));
        root.addView(sub);

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        try {
            JSONObject kb = new JSONObject(readAsset());
            JSONArray modules = kb.getJSONArray("modules");
            for (int m = 0; m < modules.length(); m++) {
                JSONObject mod = modules.getJSONObject(m);
                TextView head = new TextView(this);
                head.setText(mod.optString("title"));
                head.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                head.setTextColor(Color.parseColor("#E0356B"));
                head.setPadding(0, dp(14), 0, dp(6));
                list.addView(head);

                JSONArray lessons = mod.optJSONArray("lessons");
                if (lessons == null || lessons.length() == 0) {
                    TextView soon = new TextView(this);
                    soon.setText("Indha lessons-oda steps innum varala - vandhadhum inga thaana varum.");
                    soon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    soon.setPadding(0, 0, 0, dp(6));
                    list.addView(soon);
                    continue;
                }
                for (int l = 0; l < lessons.length(); l++) {
                    JSONObject les = lessons.getJSONObject(l);
                    Button b = new Button(this);
                    b.setAllCaps(false);
                    b.setText(les.optString("title"));
                    b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                    JSONArray steps = les.optJSONArray("steps");
                    b.setOnClickListener(v -> showLesson(les.optString("title"), steps));
                    list.addView(b, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                }
            }
        } catch (Exception e) {
            TextView err = new TextView(this);
            err.setText("Lesson-a padikka mudiyala: " + e.getMessage());
            list.addView(err);
        }

        Button back = new Button(this);
        back.setAllCaps(false);
        back.setText("Chat-ku thirumbu");
        back.setOnClickListener(v -> finish());
        root.addView(back);

        setContentView(root);
    }

    private void showLesson(String title, JSONArray steps) {
        StringBuilder b = new StringBuilder();
        if (steps == null || steps.length() == 0) {
            b.append("Indha lesson-oda steps innum varala.");
        } else {
            for (int i = 0; i < steps.length(); i++) {
                b.append(i + 1).append(". ").append(steps.optString(i)).append('\n');
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(b.toString())
                .setPositiveButton("Sari", null)
                .show();
    }

    private String readAsset() {
        try (InputStream in = getAssets().open("kb.json")) {
            Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A");
            return s.hasNext() ? s.next() : "{}";
        } catch (Exception e) {
            return "{}";
        }
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }

    public static void open(Activity a) {
        a.startActivity(new Intent(a, LearnActivity.class));
    }
}
