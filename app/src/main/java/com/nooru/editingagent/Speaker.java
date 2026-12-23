package com.nooru.editingagent;

import android.content.Context;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;

/** Speaks the plan back to him in Tamil when the phone has a Tamil voice, otherwise in English. */
public final class Speaker {

    public interface Done {
        void onDone();
    }

    private TextToSpeech tts;
    private boolean ready;
    private boolean tamil;
    private String pending;
    private Done pendingDone;

    public Speaker(Context ctx) {
        tts = new TextToSpeech(ctx.getApplicationContext(), status -> {
            if (status != TextToSpeech.SUCCESS || tts == null) {
                return;
            }
            Locale ta = new Locale("ta", "IN");
            int res = tts.setLanguage(ta);
            tamil = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED;
            if (!tamil) {
                tts.setLanguage(Locale.ENGLISH);
            }
            tts.setSpeechRate(0.98f);
            ready = true;
            if (pending != null) {
                String say = pending;
                Done done = pendingDone;
                pending = null;
                pendingDone = null;
                speak(say, done);
            }
        });
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
            }

            @Override
            public void onDone(String utteranceId) {
                Done d = pendingDone;
                pendingDone = null;
                if (d != null) {
                    d.onDone();
                }
            }

            @Override
            public void onError(String utteranceId) {
                onDone(utteranceId);
            }
        });
    }

    public boolean hasTamil() {
        return tamil;
    }

    public void speak(String text, Done done) {
        if (text == null || text.trim().isEmpty()) {
            if (done != null) {
                done.onDone();
            }
            return;
        }
        if (!ready) {
            pending = text;
            pendingDone = done;
            return;
        }
        pendingDone = done;
        Bundle params = new Bundle();
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "nooru-" + System.currentTimeMillis());
    }

    public void stop() {
        if (tts != null) {
            tts.stop();
        }
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }
}
