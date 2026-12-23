package com.nooru.editingagent;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Build;
import android.speech.RecognizerIntent;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

/** Listening to him, and keeping a voice note as a file on the phone. */
public final class VoiceInput {

    public static final int REQ_SPEECH = 4201;
    public static final int REQ_AUDIO_PERMISSION = 4202;

    private MediaRecorder recorder;
    private File currentFile;

    public static boolean hasMic(Activity a) {
        return a.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    public static void askMic(Activity a) {
        a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO_PERMISSION);
    }

    /** Opens the phone's own speech recogniser. Tamil first, English if Tamil is not installed. */
    public static void listen(Activity a) {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ta-IN");
        i.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false);
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "பேசுங்க");
        i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        try {
            a.startActivityForResult(i, REQ_SPEECH);
        } catch (Exception e) {
            i.removeExtra(RecognizerIntent.EXTRA_LANGUAGE);
            try {
                a.startActivityForResult(i, REQ_SPEECH);
            } catch (Exception ignored) {
            }
        }
    }

    public static String bestText(int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null) {
            return "";
        }
        ArrayList<String> list = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (list == null || list.isEmpty()) {
            return "";
        }
        return list.get(0);
    }

    /** A real voice note, kept as an audio file in the app's own folder. */
    public File startNote(Activity a) throws IOException {
        if (!hasMic(a)) {
            return null;
        }
        File dir = new File(a.getFilesDir(), "notes");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        currentFile = new File(dir, "note-" + System.currentTimeMillis() + ".m4a");
        recorder = Build.VERSION.SDK_INT >= 31 ? new MediaRecorder(a) : newMediaRecorder();
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        recorder.setAudioEncodingBitRate(96000);
        recorder.setAudioSamplingRate(44100);
        recorder.setOutputFile(currentFile.getAbsolutePath());
        recorder.prepare();
        recorder.start();
        return currentFile;
    }

    @SuppressWarnings("deprecation")
    private static MediaRecorder newMediaRecorder() {
        return new MediaRecorder();
    }

    public File stopNote() {
        if (recorder == null) {
            return null;
        }
        File out = currentFile;
        try {
            recorder.stop();
        } catch (RuntimeException e) {
            out = null;
        }
        try {
            recorder.release();
        } catch (RuntimeException ignored) {
        }
        recorder = null;
        currentFile = null;
        return out;
    }

    public boolean isRecording() {
        return recorder != null;
    }

    public static String languageHint(Locale l) {
        return l == null ? "ta-IN" : l.toLanguageTag();
    }
}
