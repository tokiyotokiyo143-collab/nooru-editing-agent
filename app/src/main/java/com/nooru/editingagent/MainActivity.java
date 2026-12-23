package com.nooru.editingagent;

import android.Manifest;
import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.nooru.editingagent.brain.ClipInfo;
import com.nooru.editingagent.brain.EditPlan;
import com.nooru.editingagent.brain.EditStep;
import com.nooru.editingagent.brain.IdeaEngine;
import com.nooru.editingagent.brain.IntentParser;
import com.nooru.editingagent.brain.ParsedRequest;
import com.nooru.editingagent.capcut.CapCutAccessibilityService;

import java.util.ArrayList;
import java.util.List;

/** The whole app: a chat with Nooru that ends in CapCut being driven, step by step. */
public class MainActivity extends Activity
        implements ChatView.Actions, CapCutAccessibilityService.Chat {

    private static final int REQ_PICK_CLIPS = 5001;
    private static final int REQ_PICK_PHOTO = 5002;
    private static final int REQ_CAMERA = 5003;

    private Store store;
    private Speaker speaker;
    private VoiceInput voice;
    private ChatView chatView;
    private LinearLayout messagesBox;
    private ScrollView scroll;
    private TextView header;
    private EditText input;
    private Button micButton;
    private MediaPlayer player;

    private final List<Uri> clipUris = new ArrayList<>();
    private final List<ClipInfo> clips = new ArrayList<>();
    private EditPlan currentPlan;
    private ParsedRequest lastRequest = new ParsedRequest("");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        speaker = new Speaker(this);
        voice = new VoiceInput();
        buildUi();
        if (store.account().isEmpty()) {
            showAccountGate();
        } else {
            showChat();
        }
        handleSharedText(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleSharedText(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        CapCutAccessibilityService.setChatListener(this);
        for (String m : CapCutAccessibilityService.drainPending()) {
            appSay(m);
        }
        updateHeader();
    }

    @Override
    protected void onPause() {
        CapCutAccessibilityService.setChatListener(null);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (speaker != null) {
            speaker.shutdown();
        }
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }

    // ---------------- screens ----------------

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#FBFAF7"));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        topRow.setPadding(dp(16), dp(12), dp(8), dp(6));

        header = new TextView(this);
        header.setTextColor(Color.parseColor("#111111"));
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        topRow.addView(header, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button learn = new Button(this);
        learn.setAllCaps(false);
        learn.setText("கற்று");
        learn.setOnClickListener(v -> LearnActivity.open(this));
        topRow.addView(learn, new LinearLayout.LayoutParams(dp(78), dp(44)));
        root.addView(topRow);

        scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(scrollLp);
        messagesBox = new LinearLayout(this);
        messagesBox.setOrientation(LinearLayout.VERTICAL);
        messagesBox.setPadding(dp(12), dp(4), dp(12), dp(12));
        scroll.addView(messagesBox);
        root.addView(scroll);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(dp(8), dp(6), dp(8), dp(10));
        bar.setGravity(Gravity.CENTER_VERTICAL);

        Button plus = new Button(this);
        plus.setText("+");
        plus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        plus.setAllCaps(false);
        plus.setOnClickListener(v -> showPlusMenu());
        bar.addView(plus, new LinearLayout.LayoutParams(dp(52), dp(48)));

        input = new EditText(this);
        input.setHint("என்ன வேணும் சொல்லுங்க…");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMaxLines(3);
        bar.addView(input, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        micButton = new Button(this);
        micButton.setText("🎤");
        micButton.setAllCaps(false);
        micButton.setOnClickListener(v -> onMic());
        micButton.setOnLongClickListener(v -> {
            toggleVoiceNote();
            return true;
        });
        bar.addView(micButton, new LinearLayout.LayoutParams(dp(56), dp(48)));

        Button send = new Button(this);
        send.setText("➤");
        send.setAllCaps(false);
        send.setOnClickListener(v -> {
            String t = input.getText().toString().trim();
            if (!t.isEmpty()) {
                input.setText("");
                sendText(t);
            }
        });
        bar.addView(send, new LinearLayout.LayoutParams(dp(56), dp(48)));

        root.addView(bar);
        setContentView(root);
        chatView = new ChatView(this, messagesBox, this);
    }

    private void showAccountGate() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(60), dp(24), dp(24));
        box.setBackgroundColor(Color.parseColor("#FBFAF7"));

        TextView title = new TextView(this);
        title.setText("Nooru Editing Agent");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTextColor(Color.parseColor("#111111"));
        box.addView(title);

        TextView sub = new TextView(this);
        sub.setText("உங்க Gmail-ஐ தேர்ந்தெடுங்க. இது உங்க போன்ல மட்டும் சேமிக்கும், எங்கயும் அனுப்பாது.");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sub.setPadding(0, dp(10), 0, dp(20));
        box.addView(sub);

        AccountManager am = AccountManager.get(this);
        Account[] accounts = am.getAccountsByType("com.google");
        for (Account a : accounts) {
            Button b = new Button(this);
            b.setAllCaps(false);
            b.setText(a.name);
            b.setOnClickListener(v -> {
                store.setAccount(a.name);
                showChat();
            });
            box.addView(b);
        }
        if (accounts.length == 0) {
            TextView none = new TextView(this);
            none.setText("போன்ல Google அக்கவுண்ட் இல்ல. கீழே 'தொடர்' தட்டி உள்ளே போங்க.");
            none.setPadding(0, dp(8), 0, dp(12));
            box.addView(none);
        }
        Button skip = new Button(this);
        skip.setAllCaps(false);
        skip.setText("Google இல்லாமல் தொடர்");
        skip.setOnClickListener(v -> {
            store.setAccount("offline");
            showChat();
        });
        box.addView(skip);

        setContentView(box);
    }

    private void showChat() {
        buildUi();
        updateHeader();
        chatView.clear();
        for (Store.Msg m : store.messages()) {
            chatView.add(m);
        }
        if (store.messages().isEmpty()) {
            appSay("வணக்கம். நான் நூறு. நாலு க்ளிப் வரை அனுப்புங்க (+ பட்டன்), அப்புறம் என்ன எடிட் வேணும்னு சொல்லுங்க. "
                    + "நான் ஒரு ஐடியா கொடுப்பேன் - சரின்னா நான் CapCut-ல ஒவ்வொரு தட்டாவே செய்வேன்.");
        }
    }

    private void updateHeader() {
        if (header == null) {
            return;
        }
        boolean driver = CapCutAccessibilityService.get() != null;
        header.setText("நூறு · " + (store.account().isEmpty() ? "" : store.account())
                + " · " + (driver ? "CapCut driver ON" : "CapCut driver OFF")
                + " · clips " + clips.size() + "/4");
        header.setOnLongClickListener(v -> {
            LearnActivity.open(this);
            return true;
        });
    }

    // ---------------- chat ----------------

    private void addMsg(Store.Msg m) {
        List<Store.Msg> all = store.messages();
        all.add(m);
        store.saveMessages(all);
        if (chatView != null) {
            chatView.add(m);
        }
    }

    private void appSay(String text) {
        runOnUiThread(() -> addMsg(new Store.Msg(Store.Msg.FROM_APP, text)));
    }

    private void sendText(String text) {
        addMsg(new Store.Msg(Store.Msg.FROM_HIM, text));
        handle(text);
    }

    private void handleSharedText(Intent intent) {
        String shared = Bridge.sharedText(intent);
        if (shared == null || shared.trim().isEmpty()) {
            return;
        }
        addMsg(new Store.Msg(Store.Msg.FROM_INSTINCT, shared.trim()));
        appSay("Instinct-ல இருந்து வந்தது இதோ. இதை வெச்சு வேலை செய்யணும்னா \"ok\" சொல்லுங்க.");
        handle(shared);
    }

    private void handle(String text) {
        ParsedRequest r = IntentParser.parse(text);

        if (r.reject) {
            newIdea(lastRequest.items.isEmpty() ? new ParsedRequest("") : lastRequest);
            return;
        }
        if (!r.items.isEmpty()) {
            if (r.keepOnly && currentPlan != null) {
                EditPlan narrowed = currentPlan.withOnly(r.items);
                currentPlan = narrowed;
                showPlan(narrowed, true);
                lastRequest = r;
                return;
            }
            lastRequest = r;
            newIdea(r);
            return;
        }
        if (r.approve) {
            if (currentPlan != null) {
                startRun();
            } else {
                newIdea(new ParsedRequest(""));
            }
            return;
        }
        if (r.targetSeconds > 0 && currentPlan != null) {
            ParsedRequest p = lastRequest;
            p.targetSeconds = r.targetSeconds;
            newIdea(p);
            return;
        }
        appSay(IntentParser.clarifyLine());
    }

    private void newIdea(ParsedRequest req) {
        int variant = store.variant();
        EditPlan plan = IdeaEngine.generate(req, clips, variant);
        store.setVariant(variant + 1);
        currentPlan = plan;
        showPlan(plan, false);
    }

    private void showPlan(EditPlan plan, boolean narrowed) {
        if (!plan.items.isEmpty()) {
            appSay((narrowed ? "இந்த ஐடியால இதெல்லாம் மட்டும்: " : "") + plan.title);
        }
        Store.Msg m = new Store.Msg(Store.Msg.FROM_APP, plan.renderForChat());
        m.isPlan = true;
        addMsg(m);
        speaker.speak(plan.renderForSpeech(), null);
    }

    private void startRun() {
        if (currentPlan == null) {
            appSay("முதல்ல ஒரு ஐடியா கொடுக்கணும்.");
            return;
        }
        if (CapCutAccessibilityService.get() == null) {
            appSay("CapCut driver ஆஃப்-ல இருக்கு. மேல உள்ள தலைப்பைத் தட்டி ஆன் பண்ணுங்க, அப்புறம் \"செய்\" சொல்லுங்க.");
            openDriverSettings();
            return;
        }
        List<EditStep> steps = new ArrayList<>(currentPlan.steps);
        CapCutAccessibilityService.startPlan(steps);
        appSay("சரி, ஆரம்பிக்கிறேன். CapCut-ஐ முன்னாடி வையுங்க. ஒவ்வொரு தட்டையும் நீங்க பாக்கலாம். நிறுத்தணும்னா \"நிறுத்து\" தட்டுங்க.");
    }

    // ---------------- chat buttons ----------------

    @Override
    public void onDoIt() {
        startRun();
    }

    @Override
    public void onAnotherIdea() {
        newIdea(lastRequest.items.isEmpty() ? new ParsedRequest("") : lastRequest);
    }

    @Override
    public void onSharePlan() {
        if (currentPlan == null) {
            return;
        }
        List<String> names = new ArrayList<>();
        for (ClipInfo c : clips) {
            names.add(c.displayName);
        }
        String brief = Bridge.briefFor(currentPlan.renderForChat(), clips.size(), names);
        boolean ok = Bridge.shareBrief(this, brief, clipUris);
        if (!ok) {
            appSay("ஷேர் மெனு திறக்கல. மெசேஜை காப்பி பண்ணி அனுப்புங்க.");
        }
    }

    @Override
    public void onPlayNote(String path) {
        try {
            if (player != null) {
                player.release();
            }
            player = new MediaPlayer();
            player.setDataSource(path);
            player.prepare();
            player.start();
        } catch (Exception e) {
            Toast.makeText(this, "இந்த வாய்ஸ் நோட் ப்ளே ஆகல", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDriverMessage(String text) {
        appSay(text);
    }

    // ---------------- mic ----------------

    private void onMic() {
        if (!VoiceInput.hasMic(this)) {
            VoiceInput.askMic(this);
            return;
        }
        VoiceInput.listen(this);
    }

    private void toggleVoiceNote() {
        if (!VoiceInput.hasMic(this)) {
            VoiceInput.askMic(this);
            return;
        }
        if (voice.isRecording()) {
            java.io.File f = voice.stopNote();
            micButton.setText("🎤");
            if (f != null) {
                Store.Msg m = new Store.Msg(Store.Msg.FROM_HIM, "வாய்ஸ் நோட்");
                m.audioPath = f.getAbsolutePath();
                addMsg(m);
                appSay("வாய்ஸ் நோட் சேமிச்சிட்டேன். இதை Instinct-க்கு அனுப்பணும்னா Instinct பட்டனைத் தட்டுங்க. "
                        + "என்ன செய்யணும்னு இங்க டைப் பண்ணியோ பேசியோ சொல்லுங்க.");
            }
        } else {
            try {
                if (voice.startNote(this) != null) {
                    micButton.setText("⏹");
                    Toast.makeText(this, "பேசுங்க… முடிஞ்சதும் mic-ஐ அழுத்துங்க", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "ரெக்கார்ட் ஆகல: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VoiceInput.REQ_SPEECH) {
            String text = VoiceInput.bestText(resultCode, data);
            if (!text.isEmpty()) {
                input.setText(text);
                sendText(text);
            }
            return;
        }
        if (resultCode != RESULT_OK || data == null) {
            return;
        }
        if (requestCode == REQ_PICK_CLIPS) {
            List<Uri> picked = new ArrayList<>();
            if (data.getClipData() != null) {
                for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                    picked.add(data.getClipData().getItemAt(i).getUri());
                }
            } else if (data.getData() != null) {
                picked.add(data.getData());
            }
            addClips(picked);
        } else if (requestCode == REQ_PICK_PHOTO && data.getData() != null) {
            appSay("போட்டோ சேமிச்சிட்டேன்: " + data.getData().getLastPathSegment()
                    + ". ஓவர்லேயா எங்க வரணும்னு சொல்லுங்க.");
        } else if (requestCode == REQ_CAMERA && data.getData() != null) {
            addClips(java.util.Collections.singletonList(data.getData()));
        }
    }

    private void addClips(List<Uri> picked) {
        for (Uri u : picked) {
            if (clipUris.size() >= 4) {
                appSay("நாலு க்ளிப் தான் போட முடியும். இதுக்கு மேல வேணும்னா முதல்ல ஒண்ணை நீக்குங்க.");
                break;
            }
            clipUris.add(u);
            try {
                getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {
            }
            clips.add(readClip(u));
        }
        updateHeader();
        appSay("இப்போ " + clips.size() + " க்ளிப் இருக்கு. என்ன எடிட் வேணும்னு சொல்லுங்க.");
    }

    private ClipInfo readClip(Uri uri) {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(this, uri);
            String dur = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            String w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
            String h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
            long ms = dur == null ? 0 : Long.parseLong(dur);
            int width = w == null ? 0 : Integer.parseInt(w);
            int height = h == null ? 0 : Integer.parseInt(h);
            String name = uri.getLastPathSegment() == null ? "clip" : uri.getLastPathSegment();
            return new ClipInfo(name, ms, width, height, 0);
        } catch (Exception e) {
            return ClipInfo.unknown("clip");
        } finally {
            try {
                r.release();
            } catch (Exception ignored) {
            }
        }
    }

    // ---------------- plus menu ----------------

    private void showPlusMenu() {
        String[] items = {"வீடியோ க்ளிப்ஸ் (4 வரை)", "போட்டோ", "கேமரா", "Instinct-க்கு அனுப்பு",
                "கற்றுக்கொள் (கோர்ஸ்)", "CapCut driver ஆன்", "க்ளிப்ஸ் நிர்வாகம் (" + clips.size() + ")"};
        new AlertDialog.Builder(this)
                .setTitle("என்ன சேர்க்கணும்?")
                .setItems(items, (d, which) -> {
                    if (which == 0) {
                        pickClips();
                    } else if (which == 1) {
                        pickPhoto();
                    } else if (which == 2) {
                        openCamera();
                    } else if (which == 3) {
                        onSharePlan();
                    } else if (which == 4) {
                        LearnActivity.open(this);
                    } else if (which == 5) {
                        openDriverSettings();
                    } else {
                        manageClips();
                    }
                })
                .show();
    }

    private void manageClips() {
        if (clips.isEmpty()) {
            appSay("இப்போ க்ளிப் எதுவும் இல்ல. + தட்டி சேர்க்கலாம்.");
            return;
        }
        String[] names = new String[clips.size() + 1];
        for (int i = 0; i < clips.size(); i++) {
            names[i] = (i + 1) + ". " + clips.get(i).displayName + "  (" + Math.round(clips.get(i).seconds()) + "s)";
        }
        names[clips.size()] = "எல்லாத்தையும் நீக்கு";
        new AlertDialog.Builder(this)
                .setTitle("க்ளிப்ஸ்")
                .setItems(names, (d, which) -> {
                    if (which == clips.size()) {
                        clipUris.clear();
                        clips.clear();
                    } else {
                        clipUris.remove(which);
                        clips.remove(which);
                    }
                    updateHeader();
                    appSay("இப்போ " + clips.size() + " க்ளிப் இருக்கு.");
                })
                .show();
    }

    private void pickClips() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("video/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(i, REQ_PICK_CLIPS);
        } catch (Exception e) {
            Toast.makeText(this, "ஃபைல் பிக்கர் திறக்கல", Toast.LENGTH_SHORT).show();
        }
    }

    private void pickPhoto() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(i, REQ_PICK_PHOTO);
        } catch (Exception e) {
            Toast.makeText(this, "போட்டோ பிக்கர் திறக்கல", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        Intent i = new Intent(android.provider.MediaStore.ACTION_VIDEO_CAPTURE);
        try {
            startActivityForResult(i, REQ_CAMERA);
        } catch (Exception e) {
            Toast.makeText(this, "கேமரா திறக்கல", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------------- settings ----------------

    private void openDriverSettings() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            try {
                startActivity(i);
                appSay("முதல்ல 'மற்ற ஆப்கள் மேல காட்டு' அனுமதி கொடுங்க, அப்புறம் CapCut driver ஆன் பண்ணுங்க.");
                return;
            } catch (Exception ignored) {
            }
        }
        try {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            appSay("Accessibility-ல 'Nooru editing driver'-ஐ ஆன் பண்ணுங்க. அப்புறம் இங்க திரும்பி வாங்க.");
        } catch (Exception e) {
            appSay("செட்டிங்ஸ் திறக்கல. Settings → Accessibility → Nooru editing driver.");
        }
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }
}
