package com.nooru.editingagent;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;

import java.util.ArrayList;
import java.util.List;

/**
 * The handoff to Instinct. There is no API from an app into the chat, so this uses the phone's own
 * share sheet both ways: out with the brief and the clips, and back in when he shares Instinct's reply
 * to the app.
 */
public final class Bridge {

    private Bridge() {
    }

    /** Opens the share sheet with the brief and the clips attached, so he can send it to Instinct. */
    public static boolean shareBrief(Activity a, String brief, List<Uri> clips) {
        Intent send = new Intent(clips.isEmpty() ? Intent.ACTION_SEND : Intent.ACTION_SEND_MULTIPLE);
        send.setType(clips.isEmpty() ? "text/plain" : "video/*");
        send.putExtra(Intent.EXTRA_TEXT, brief);
        if (!clips.isEmpty()) {
            send.putParcelableArrayListExtra(Intent.EXTRA_STREAM, new ArrayList<>(clips));
        }
        if (clips.isEmpty()) {
            send.putExtra(Intent.EXTRA_SUBJECT, "Nooru brief");
        }
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        Intent chooser = Intent.createChooser(send, "Instinct-க்கு அனுப்பு");
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            a.startActivity(chooser);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Text he shared into the app from another app (WhatsApp, Gmail and so on). */
    public static String sharedText(Intent intent) {
        if (intent == null) {
            return "";
        }
        String action = intent.getAction();
        if (Intent.ACTION_SEND.equals(action)) {
            CharSequence t = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            return t == null ? "" : t.toString();
        }
        if (Intent.ACTION_VIEW.equals(action) && intent.getData() != null) {
            return intent.getDataString() == null ? "" : intent.getDataString();
        }
        ClipData clip = intent.getClipData();
        if (clip != null && clip.getItemCount() > 0) {
            CharSequence t = clip.getItemAt(0).coerceToText(null);
            return t == null ? "" : t.toString();
        }
        return "";
    }

    public static String briefFor(String planText, int clipCount, List<String> clipNames) {
        StringBuilder b = new StringBuilder();
        b.append("Nooru brief. Clips: ").append(clipCount).append('\n');
        for (String n : clipNames) {
            b.append("- ").append(n).append('\n');
        }
        b.append('\n').append(planText);
        return b.toString();
    }
}
