package com.nooru.editingagent;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Everything the app remembers, kept on the phone only. */
public final class Store {

    public static final class Msg {
        public static final String FROM_HIM = "him";
        public static final String FROM_APP = "app";
        public static final String FROM_INSTINCT = "instinct";

        public String from;
        public String text;
        public String audioPath;
        public boolean isPlan;
        public long at;

        public Msg(String from, String text) {
            this.from = from;
            this.text = text;
            this.at = System.currentTimeMillis();
        }

        public JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("from", from);
            o.put("text", text == null ? "" : text);
            o.put("audio", audioPath == null ? "" : audioPath);
            o.put("plan", isPlan);
            o.put("at", at);
            return o;
        }

        public static Msg fromJson(JSONObject o) {
            Msg m = new Msg(o.optString("from", FROM_APP), o.optString("text", ""));
            m.audioPath = o.optString("audio", "");
            m.isPlan = o.optBoolean("plan", false);
            m.at = o.optLong("at", 0);
            return m;
        }
    }

    private static final String PREFS = "nooru";
    private static final String KEY_MESSAGES = "messages";
    private static final String KEY_ACCOUNT = "account";
    private static final String KEY_LABELS = "labels";
    private static final String KEY_VARIANT = "variant";
    private static final String KEY_PLAN = "current_plan";
    private static final String KEY_CLIPS = "clips";
    private static final String KEY_DRIVER_READY = "driver_ready";

    private final SharedPreferences prefs;

    public Store(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<Msg> messages() {
        List<Msg> out = new ArrayList<>();
        String raw = prefs.getString(KEY_MESSAGES, "[]");
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                out.add(Msg.fromJson(a.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return out;
    }

    public void saveMessages(List<Msg> msgs) {
        JSONArray a = new JSONArray();
        int from = Math.max(0, msgs.size() - 300);
        for (int i = from; i < msgs.size(); i++) {
            try {
                a.put(msgs.get(i).toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_MESSAGES, a.toString()).apply();
    }

    public String account() {
        return prefs.getString(KEY_ACCOUNT, "");
    }

    public void setAccount(String email) {
        prefs.edit().putString(KEY_ACCOUNT, email == null ? "" : email).apply();
    }

    public int variant() {
        return prefs.getInt(KEY_VARIANT, 0);
    }

    public void setVariant(int v) {
        prefs.edit().putInt(KEY_VARIANT, v).apply();
    }

    public String currentPlan() {
        return prefs.getString(KEY_PLAN, "");
    }

    public void setCurrentPlan(String plan) {
        prefs.edit().putString(KEY_PLAN, plan == null ? "" : plan).apply();
    }

    public String clips() {
        return prefs.getString(KEY_CLIPS, "");
    }

    public void setClips(String json) {
        prefs.edit().putString(KEY_CLIPS, json == null ? "" : json).apply();
    }

    public boolean driverReady() {
        return prefs.getBoolean(KEY_DRIVER_READY, false);
    }

    public void setDriverReady(boolean ready) {
        prefs.edit().putBoolean(KEY_DRIVER_READY, ready).apply();
    }

    public JSONObject labels() {
        try {
            return new JSONObject(prefs.getString(KEY_LABELS, "{}"));
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    public void putLabel(String key, String label) {
        try {
            JSONObject o = labels();
            o.put(key, label);
            prefs.edit().putString(KEY_LABELS, o.toString()).apply();
        } catch (JSONException ignored) {
        }
    }
}
