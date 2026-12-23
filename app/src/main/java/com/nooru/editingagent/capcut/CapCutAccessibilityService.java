package com.nooru.editingagent.capcut;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.nooru.editingagent.Store;
import com.nooru.editingagent.brain.EditStep;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Drives CapCut one step at a time while he watches. It only taps a control it can see on screen; when a
 * label is missing it stops and asks instead of tapping something it has not identified.
 */
public class CapCutAccessibilityService extends AccessibilityService {

    public static final String CAPCUT_INTL = "com.lemon.lvoverseas";
    public static final String CAPCUT_CN = "com.lemon.lv";

    public interface Chat {
        void onDriverMessage(String text);
    }

    private static CapCutAccessibilityService instance;
    private static final List<EditStep> PLAN = new ArrayList<>();
    private static int stepIndex = 0;
    private static boolean running = false;
    private static Chat chatListener;
    /** True only while the chat screen is in front. Nothing is drawn on his screen when it is false. */
    private static boolean appVisible;
    private static final List<String> PENDING = new ArrayList<>();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager windowManager;
    private LinearLayout panel;
    private TextView panelTitle;
    private TextView panelBody;
    private Button panelDone;
    private Button panelStop;
    private View highlight;
    private String teachKey;
    private String lastScreenHash = "";

    public static CapCutAccessibilityService get() {
        return instance;
    }

    public static boolean isRunning() {
        return running;
    }

    public static void setChatListener(Chat c) {
        chatListener = c;
    }

    /**
     * Called from the chat screen. When he leaves the app the run stops and the panel is taken off the
     * screen: it must never sit on top of him, and it must never come back on its own.
     */
    public static void setAppVisible(boolean visible) {
        appVisible = visible;
        if (!visible && instance != null) {
            running = false;
            instance.teachKey = null;
            instance.handler.removeCallbacksAndMessages(null);
            instance.hidePanel();
            instance.hideHighlight();
        }
    }

    /** Messages the chat may have missed while it was not on screen. */
    public static List<String> drainPending() {
        List<String> out = new ArrayList<>(PENDING);
        PENDING.clear();
        return out;
    }

    public static void startPlan(List<EditStep> steps) {
        PLAN.clear();
        PLAN.addAll(steps);
        stepIndex = 0;
        running = true;
        if (instance != null) {
            instance.handler.post(instance::runCurrentStep);
        }
    }

    public static void stopPlan(String why) {
        running = false;
        if (instance != null) {
            instance.teachKey = null;
            instance.hideHighlight();
            instance.hidePanel();
            instance.say(why == null ? "Niruthitten." : why);
        }
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        say("Nooru ready. CapCut-la project-a thirandhu vaiyunga.");
    }

    @Override
    public void onDestroy() {
        instance = null;
        hidePanel();
        super.onDestroy();
    }

    @Override
    public void onInterrupt() {
        stopPlan("Service ninnuduthu.");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) {
            return;
        }
        if (teachKey != null && event.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED) {
            String label = labelOf(event);
            if (label != null && !label.isEmpty()) {
                new Store(this).putLabel(teachKey, label);
                say("Sari, '" + label + "'-a kathukitten. Adha inime naane tattuven.");
                teachKey = null;
                handler.postDelayed(this::runCurrentStep, 900);
            }
        }
    }

    private String labelOf(AccessibilityEvent event) {
        if (event.getContentDescription() != null && event.getContentDescription().length() > 0) {
            return event.getContentDescription().toString();
        }
        if (event.getText() != null && !event.getText().isEmpty()) {
            return event.getText().get(0).toString();
        }
        AccessibilityNodeInfo src = event.getSource();
        if (src != null) {
            CharSequence t = src.getText();
            if (t != null && t.length() > 0) {
                return t.toString();
            }
        }
        return "";
    }

    // ---------------- the run ----------------

    private void runCurrentStep() {
        if (!running) {
            return;
        }
        if (!appVisible) {
            // He is not in the app any more: stop quietly, draw nothing.
            running = false;
            hidePanel();
            hideHighlight();
            return;
        }
        if (stepIndex >= PLAN.size()) {
            running = false;
            say("Ella step-um mudinjadhu.");
            showPanel("Mudinjadhu", "Ella step-um mudinjadhu. Export aanadhum oru thadava paarunga.", false);
            autoHide(6000);
            return;
        }
        EditStep step = PLAN.get(stepIndex);
        showPanel("Step " + (stepIndex + 1) + "/" + PLAN.size() + " · " + step.title, step.detail,
                step.guided || step.actionKey == null);

        if (step.actionKey == null || step.guided) {
            // He does this part; the panel shows what to do and waits for Done.
            return;
        }
        AccessibilityNodeInfo node = findNode(LabelMap.labelsFor(step.actionKey));
        if (node == null) {
            teachKey = step.actionKey;
            showPanel("Button kidaikkala", "'" + LabelMap.titleFor(step.actionKey)
                    + "' kidaikkala. CapCut-la andha button-a oru thadava thatti kaattunga - naan kathukiren.", false);
            say("'" + LabelMap.titleFor(step.actionKey) + "' button kidaikkala. Tatti kaattunga.");
            return;
        }
        lastScreenHash = screenHash();
        highlightNode(node);
        handler.postDelayed(() -> {
            if (!running) {
                return;
            }
            clickNode(node);
            handler.postDelayed(() -> {
                hideHighlight();
                if (lastScreenHash.equals(screenHash())) {
                    say("'" + LabelMap.titleFor(step.actionKey) + "'-a tattinen, aana screen maarala. Niruthitten.");
                    running = false;
                    showPanel("Niruthitten", "Screen maarala. Neenga oru thadava paathu sollunga.", false);
                    autoHide(6000);
                    return;
                }
                if ("export_open".equals(step.actionKey)) {
                    verifyExportPanel();
                }
                stepIndex++;
                handler.postDelayed(this::runCurrentStep, 800);
            }, 1400);
        }, 800);
    }

    /** Reads the export panel back and says what it actually sees, instead of assuming. */
    private void verifyExportPanel() {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            say("Export panel-a padikka mudiyala - neenga oru thadava paathu sollunga.");
            return;
        }
        StringBuilder b = new StringBuilder();
        collect(root, b, 0);
        String text = b.toString();
        boolean full = text.contains("1080");
        boolean fps = text.contains("30") || text.contains("60");
        boolean bitrate = text.contains("Higher") || text.contains("Recommended");
        boolean codec = text.contains("264") || text.toLowerCase(Locale.ROOT).contains("h264");
        if (full && fps && bitrate) {
            say("Export settings sariya irukku: 1080p, " + (text.contains("60") ? "60" : "30")
                    + " fps, " + (text.contains("Higher") ? "Higher" : "Recommended")
                    + (codec ? ", H.264" : "") + ".");
        } else {
            say("Export panel-la idha paathen: " + (full ? "1080p irukku" : "1080p kaanala")
                    + ", " + (fps ? "fps irukku" : "fps kaanala")
                    + ", " + (bitrate ? "bitrate irukku" : "bitrate kaanala")
                    + ". Illaadhadha neenga set pannunga.");
        }
    }

    private void onDonePressed() {
        if (!running) {
            return;
        }
        stepIndex++;
        hideHighlight();
        handler.postDelayed(this::runCurrentStep, 400);
    }

    private void clickNode(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo clickable = node;
        int guard = 0;
        while (clickable != null && !clickable.isClickable() && guard++ < 6) {
            clickable = clickable.getParent();
        }
        if (clickable != null && clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            return;
        }
        Rect r = new Rect();
        node.getBoundsInScreen(r);
        if (r.width() <= 0 || r.height() <= 0) {
            return;
        }
        Path p = new Path();
        p.moveTo(r.centerX(), r.centerY());
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(p, 0, 60);
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(stroke);
        dispatchGesture(b.build(), null, null);
    }

    private AccessibilityNodeInfo findNode(String[] labels) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || labels.length == 0) {
            return null;
        }
        Store store = new Store(this);
        List<String> candidates = new ArrayList<>();
        for (String l : labels) {
            candidates.add(l.toLowerCase(Locale.ROOT));
        }
        for (String l : labels) {
            String taught = store.labels().optString(l, "");
            if (!taught.isEmpty()) {
                candidates.add(0, taught.toLowerCase(Locale.ROOT));
            }
        }
        return search(root, candidates, 0);
    }

    private AccessibilityNodeInfo search(AccessibilityNodeInfo node, List<String> candidates, int depth) {
        if (node == null || depth > 26) {
            return null;
        }
        String text = node.getText() == null ? "" : node.getText().toString().toLowerCase(Locale.ROOT);
        String desc = node.getContentDescription() == null ? ""
                : node.getContentDescription().toString().toLowerCase(Locale.ROOT);
        String id = node.getViewIdResourceName() == null ? "" : node.getViewIdResourceName().toLowerCase(Locale.ROOT);
        for (String c : candidates) {
            if (!c.isEmpty() && (text.equals(c) || desc.equals(c) || text.contains(c) || desc.contains(c)
                    || id.endsWith(c))) {
                if (node.isVisibleToUser()) {
                    return node;
                }
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo found = search(node.getChild(i), candidates, depth + 1);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private String screenHash() {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            return "";
        }
        StringBuilder b = new StringBuilder();
        collect(root, b, 0);
        return Integer.toHexString(b.toString().hashCode());
    }

    private void collect(AccessibilityNodeInfo n, StringBuilder b, int depth) {
        if (n == null || depth > 18) {
            return;
        }
        if (n.getText() != null) {
            b.append(n.getText());
        }
        if (n.getContentDescription() != null) {
            b.append(n.getContentDescription());
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            collect(n.getChild(i), b, depth + 1);
        }
    }

    // ---------------- the panel he watches ----------------

    /** A message panel is not a fixture: it goes away by itself. */
    private void autoHide(int millis) {
        handler.postDelayed(() -> {
            if (!running) {
                hidePanel();
            }
        }, millis);
    }

    private void showPanel(String title, String body, boolean showDone) {
        if (windowManager == null || !appVisible) {
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            say(title + " — " + body);
            return;
        }
        if (panel == null) {
            panel = new LinearLayout(this);
            panel.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(12);
            panel.setPadding(pad, pad, pad, pad);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#EE111111"));
            bg.setCornerRadius(dp(14));
            panel.setBackground(bg);

            panelTitle = new TextView(this);
            panelTitle.setTextColor(Color.WHITE);
            panelTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            panel.addView(panelTitle);

            panelBody = new TextView(this);
            panelBody.setTextColor(Color.parseColor("#DDDDDD"));
            panelBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            panelBody.setPadding(0, dp(4), 0, dp(6));
            panel.addView(panelBody);

            LinearLayout buttons = new LinearLayout(this);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            panelDone = new Button(this);
            panelDone.setText("Mudinjadhu");
            panelDone.setAllCaps(false);
            panelDone.setOnClickListener(v -> onDonePressed());
            buttons.addView(panelDone);

            panelStop = new Button(this);
            panelStop.setText("Niruthu");
            panelStop.setAllCaps(false);
            panelStop.setOnClickListener(v -> stopPlan("Niruthitten."));
            buttons.addView(panelStop);
            panel.addView(buttons);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    Build.VERSION.SDK_INT >= 26
                            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                            : WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.BOTTOM;
            lp.y = dp(90);
            try {
                windowManager.addView(panel, lp);
            } catch (Exception e) {
                panel = null;
                return;
            }
        }
        panelTitle.setText(title);
        panelBody.setText(body);
        panelDone.setVisibility(showDone ? View.VISIBLE : View.GONE);
        panel.setVisibility(View.VISIBLE);
    }

    private void hidePanel() {
        if (panel != null && windowManager != null) {
            try {
                windowManager.removeView(panel);
            } catch (Exception ignored) {
            }
            panel = null;
        }
    }

    private void highlightNode(AccessibilityNodeInfo node) {
        Rect r = new Rect();
        node.getBoundsInScreen(r);
        if (windowManager == null || r.width() <= 0) {
            return;
        }
        hideHighlight();
        View v = new View(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#33FF3366"));
        bg.setStroke(dp(2), Color.parseColor("#E0356B"));
        bg.setCornerRadius(dp(8));
        v.setBackground(bg);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                r.width(), r.height(),
                Build.VERSION.SDK_INT >= 26
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = r.left;
        lp.y = r.top;
        try {
            windowManager.addView(v, lp);
            highlight = v;
        } catch (Exception ignored) {
        }
    }

    private void hideHighlight() {
        if (highlight != null && windowManager != null) {
            try {
                windowManager.removeView(highlight);
            } catch (Exception ignored) {
            }
            highlight = null;
        }
    }

    private void say(String text) {
        if (chatListener != null) {
            chatListener.onDriverMessage(text);
        } else if (appVisible) {
            PENDING.add(text);
        }
        // With the app closed there is nobody to tell: the run is already stopped, and the panel is gone.
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }
}
