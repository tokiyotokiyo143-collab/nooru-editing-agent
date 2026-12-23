package com.nooru.editingagent;

import com.nooru.editingagent.brain.EditPlan;
import com.nooru.editingagent.brain.EditStep;
import com.nooru.editingagent.brain.Item;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * The plan on screen is also kept on disk. Without this, the confirm button dies the moment Android
 * restarts the screen (which it does when he goes to Settings and comes back), and pressing it looks
 * like it does nothing.
 */
public final class PlanStore {

    private PlanStore() {
    }

    public static String toJson(EditPlan plan) {
        if (plan == null) {
            return "";
        }
        try {
            JSONObject o = new JSONObject();
            o.put("index", plan.index);
            o.put("title", plan.title);
            o.put("summary", plan.summary);
            o.put("seconds", plan.estimatedSeconds);
            JSONArray steps = new JSONArray();
            for (EditStep s : plan.steps) {
                JSONObject so = new JSONObject();
                so.put("item", s.item.name());
                so.put("title", s.title);
                so.put("detail", s.detail);
                so.put("spoken", s.spoken);
                so.put("key", s.actionKey == null ? "" : s.actionKey);
                so.put("guided", s.guided);
                steps.put(so);
            }
            o.put("steps", steps);
            return o.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static EditPlan fromJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(json);
            List<EditStep> steps = new ArrayList<>();
            JSONArray arr = o.optJSONArray("steps");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject so = arr.getJSONObject(i);
                    Item item;
                    try {
                        item = Item.valueOf(so.optString("item"));
                    } catch (Exception e) {
                        item = Item.TRIM;
                    }
                    String key = so.optString("key", "");
                    steps.add(new EditStep(item, so.optString("title"), so.optString("detail"),
                            so.optString("spoken"), key.isEmpty() ? null : key, so.optBoolean("guided")));
                }
            }
            if (steps.isEmpty()) {
                return null;
            }
            return new EditPlan(o.optInt("index", 1), o.optString("title"), o.optString("summary"),
                    steps, o.optInt("seconds", 30));
        } catch (Exception e) {
            return null;
        }
    }
}
