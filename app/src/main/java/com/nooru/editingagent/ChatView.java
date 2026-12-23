package com.nooru.editingagent;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Draws the chat: his words on the right, Nooru's on the left, a plan with its two buttons. */
public final class ChatView {

    public interface Actions {
        void onDoIt();

        void onAnotherIdea();

        void onSharePlan();

        /** Returns true when it is now playing, false when it paused. */
        boolean onPlayNote(String path);
    }

    private final Activity activity;
    private final LinearLayout container;
    private final Actions actions;

    public ChatView(Activity activity, LinearLayout container, Actions actions) {
        this.activity = activity;
        this.container = container;
        this.actions = actions;
    }

    public void clear() {
        container.removeAllViews();
    }

    public void add(Store.Msg m) {
        boolean mine = Store.Msg.FROM_HIM.equals(m.from);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(8);
        row.setLayoutParams(rowLp);
        row.setGravity(mine ? Gravity.END : Gravity.START);

        if (m.audioPath != null && !m.audioPath.isEmpty()) {
            Button play = new Button(activity);
            play.setText("▶  Voice note");
            play.setAllCaps(false);
            play.setOnClickListener(v -> {
                boolean playing = actions.onPlayNote(m.audioPath);
                play.setText(playing ? "⏸  Pause" : "▶  Voice note");
            });
            row.addView(play);
        }

        if (m.text != null && !m.text.trim().isEmpty()) {
            TextView bubble = new TextView(activity);
            bubble.setText(m.text);
            bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, m.isPlan ? 14 : 15);
            bubble.setTextColor(mine ? Color.WHITE : Color.parseColor("#111111"));
            bubble.setPadding(dp(14), dp(10), dp(14), dp(10));
            bubble.setBackground(bubbleBackground(mine, m.isPlan));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.86);
            bubble.setLayoutParams(lp);
            bubble.setTextIsSelectable(true);
            row.addView(bubble);
        }

        if (m.isPlan) {
            LinearLayout buttons = new LinearLayout(activity);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setPadding(0, dp(6), 0, 0);
            buttons.addView(smallButton("Sei", actions::onDoIt));
            buttons.addView(smallButton("Vera idea", actions::onAnotherIdea));
            buttons.addView(smallButton("Instinct-ku", actions::onSharePlan));
            row.addView(buttons);
        }

        container.addView(row);
        scrollToEnd();
    }

    private Button smallButton(String text, Runnable r) {
        Button b = new Button(activity);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setOnClickListener(v -> r.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(6);
        b.setLayoutParams(lp);
        return b;
    }

    private GradientDrawable bubbleBackground(boolean mine, boolean plan) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(16));
        if (mine) {
            d.setColor(Color.parseColor("#E0356B"));
        } else if (plan) {
            d.setColor(Color.parseColor("#F6F1E7"));
            d.setStroke(dp(1), Color.parseColor("#D8CBB0"));
        } else {
            d.setColor(Color.parseColor("#EFEFEF"));
        }
        return d;
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                activity.getResources().getDisplayMetrics());
    }

    private void scrollToEnd() {
        container.post(() -> {
            View parent = (View) container.getParent();
            if (parent != null) {
                parent.post(() -> {
                    if (parent instanceof android.widget.ScrollView) {
                        ((android.widget.ScrollView) parent).fullScroll(View.FOCUS_DOWN);
                    }
                });
            }
        });
    }
}
