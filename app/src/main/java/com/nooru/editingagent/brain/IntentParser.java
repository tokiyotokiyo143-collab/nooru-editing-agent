package com.nooru.editingagent.brain;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads one message from him and says what the app understood. Never guesses past the vocabulary. */
public final class IntentParser {

    private static final Pattern SECONDS = Pattern.compile("(\\d{1,3})\\s*(s|sec|secs|second|seconds|செகண்ட்|செக்)");
    private static final Pattern MINUTES = Pattern.compile("(\\d{1,2})\\s*(m|min|mins|minute|minutes|நிமிஷம்|நிமிஷ)");

    private IntentParser() {
    }

    public static ParsedRequest parse(String raw) {
        ParsedRequest r = new ParsedRequest(raw);
        String t = Vocab.normalize(raw);
        r.tamil = raw != null && raw.matches("(?s).*[\\u0B80-\\u0BFF].*");
        r.items.addAll(Vocab.itemsIn(t));
        r.targetSeconds = parseSeconds(t);
        r.mentionsShop = Vocab.isShop(t);

        boolean yesWord = Vocab.isYes(t);
        boolean rejectWord = Vocab.isReject(t);
        boolean onlyWord = Vocab.isOnly(t);

        if (!r.items.isEmpty()) {
            // He named work. With a yes or "only" in the same breath, he is narrowing the idea on screen.
            r.keepOnly = onlyWord || yesWord;
            return r;
        }
        if (rejectWord) {
            r.reject = true;
            return r;
        }
        if (yesWord || Vocab.isActionVerb(t)) {
            r.approve = true;
            return r;
        }
        return r;
    }

    static int parseSeconds(String t) {
        Matcher s = SECONDS.matcher(t);
        if (s.find()) {
            int v = Integer.parseInt(s.group(1));
            if (v >= 5 && v <= 300) {
                return v;
            }
        }
        Matcher m = MINUTES.matcher(t);
        if (m.find()) {
            int v = Integer.parseInt(m.group(1));
            if (v >= 1 && v <= 10) {
                return v * 60;
            }
        }
        if (t.contains("half minute") || t.contains("அரை நிமிஷ")) {
            return 30;
        }
        return 0;
    }

    /** Words that mean "I did not understand you" should be answered with a question, not a plan. */
    public static String clarifyLine() {
        return String.format(Locale.US,
                "என்ன பண்ணணும்னு சரியா புரியல. சின்னதா சொல்லுங்க: கட், டெக்ஸ்ட், சவுண்ட், மியூசிக், கலர், ஜூம், எக்ஸ்போர்ட் - இதுல என்ன வேணும்?");
    }
}
