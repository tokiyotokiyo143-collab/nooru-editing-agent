package com.nooru.editingagent.brain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;

/** The words the app listens for: Tamil script, romanised Tamil and English, the way he talks. */
public final class Vocab {

    private static final Map<Item, String[]> WORDS = new EnumMap<>(Item.class);

    static {
        WORDS.put(Item.TRIM, new String[]{
                "trim", "cut", "katt", "kathu", "mudhalla", "mudhal", "dead air", "remove", "neeku",
                "கட்", "வெட்டு", "நீக்கு", "ஆரம்ப", "முடிவு", "கத்தரி", "ட்ரிம்"
        });
        WORDS.put(Item.SPEED, new String[]{
                "speed", "slow", "fast", "ramp", "curve", "vegam", "nidhanam",
                "ஸ்லோ", "வேகம்", "வேகமா", "மெதுவா", "ஸ்பீடு"
        });
        WORDS.put(Item.TRANSITION, new String[]{
                "transition", "fade", "டிரான்சிஷன்", "ஃபேட்"
        });
        WORDS.put(Item.TEXT, new String[]{
                "text", "title", "ezhuthu", "eluthu", "பேர்", "எழுத்து", "டெக்ஸ்ட்", "டைட்டில்",
                "watermark", "வாட்டர் மார்க்"
        });
        WORDS.put(Item.CAPTIONS, new String[]{
                "caption", "captions", "subtitle", "subtitles", "சப்டைட்டில்", "கேப்ஷன்"
        });
        WORDS.put(Item.SFX, new String[]{
                "sfx", "sound effect", "sound effects", "satham", "சத்தம்", "ஒலி", "சவுண்ட்"
        });
        WORDS.put(Item.MUSIC, new String[]{
                "music", "bgm", "song", "paatu", "பாடல்", "மியூசிக்", "பேக்ரவுண்ட்", "இசை"
        });
        WORDS.put(Item.COLOUR, new String[]{
                "colour", "color", "brightness", "contrast", "clarity", "clear", "grade", "grading",
                "velicham", "வெளிச்சம்", "தெளிவு", "க்ளாரிட்டி", "கலர்", "அட்ஜஸ்ட்"
        });
        WORDS.put(Item.KEYFRAME, new String[]{
                "keyframe", "zoom", "pan", "ஜூம்", "கீஃப்ரேம்", "நகர்த்து"
        });
        WORDS.put(Item.BLUR_BG, new String[]{
                "blur", "pinnani", "பின்னணி", "ப்ளர்"
        });
        WORDS.put(Item.OVERLAY, new String[]{
                "overlay", "photo", "image", "picture", "போட்டோ", "படம்", "ஓவர்லே", "close up"
        });
        WORDS.put(Item.MAGNIFIER, new String[]{
                "magnifier", "magnify", "lens", "circle", "vattam", "வட்டம்", "வட்ட ஜூம்"
        });
        WORDS.put(Item.EXPORT, new String[]{
                "export", "save", "சேமி", "எக்ஸ்போர்ட்", "1080", "quality", "upload"
        });
        WORDS.put(Item.SETUP, new String[]{
                "9:16", "ratio", "format", "new project", "செட்டப்", "ரேஷியோ"
        });
    }

    /** A clear yes. Doing-words like "pannu" are not a yes; they are an instruction. */
    private static final String[] YES = {
            "ok", "okay", "okey", "sari", "seri", "yes", "aama", "super", "nalla irukku",
            "do it", "go ahead", "fine", "correct", "right", "பரவாயில்ல", "சரி", "ஆமா",
            "நல்லா இருக்கு", "சூப்பர்", "ஓகே"
    };

    /** "Do this now" words. Only a yes when he has not named any work. */
    private static final String[] ACTION = {
            "start", "pannu", "panu", "podu", "podhu", "பண்ணு", "போடு", "ஆரம்பி", "செய்"
    };

    private static final String[] REJECT = {
            "no", "illa", "illai", "venam", "vendaam", "another", "innoru", "vera", "veru", "different",
            "next", "next idea", "change", "maathu", "waste", "porum", "இல்ல", "இல்லை", "வேண்டாம்",
            "இன்னொரு", "வேற", "மாத்து", "வேற ஐடியா"
    };

    private static final String[] ONLY = {
            "only", "mattum", "maatum", "மட்டும்", "keep this", "ithu ok", "idhu ok", "this is ok",
            "இது சரி", "இதுல"
    };

    private static final String[] SHOP = {
            "shop", "service", "repair", "kadai", "கடை", "சர்வீஸ்", "ரிப்பேர்", "product", "cover",
            "glass", "மொபைல்"
    };

    private Vocab() {
    }

    public static boolean hasAny(String text, String[] words) {
        for (String w : words) {
            if (w.isEmpty()) {
                continue;
            }
            if (isAscii(w) ? containsWord(text, w) : text.contains(w)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAscii(String w) {
        for (int i = 0; i < w.length(); i++) {
            if (w.charAt(i) > 127) {
                return false;
            }
        }
        return true;
    }

    /** Whole-word match, so "pan" inside "pannu" is not a zoom. */
    static boolean containsWord(String text, String w) {
        int from = 0;
        while (true) {
            int i = text.indexOf(w, from);
            if (i < 0) {
                return false;
            }
            boolean beforeOk = i == 0 || !Character.isLetterOrDigit(text.charAt(i - 1));
            int end = i + w.length();
            boolean afterOk = end >= text.length() || !Character.isLetterOrDigit(text.charAt(end));
            if (beforeOk && afterOk) {
                return true;
            }
            from = i + 1;
        }
    }

    public static boolean isYes(String text) {
        return hasAny(text, YES);
    }

    public static boolean isActionVerb(String text) {
        return hasAny(text, ACTION);
    }

    public static boolean isReject(String text) {
        return hasAny(text, REJECT);
    }

    public static boolean isOnly(String text) {
        return hasAny(text, ONLY);
    }

    public static boolean isShop(String text) {
        return hasAny(text, SHOP);
    }

    public static EnumSet<Item> itemsIn(String text) {
        EnumSet<Item> found = EnumSet.noneOf(Item.class);
        for (Map.Entry<Item, String[]> e : WORDS.entrySet()) {
            if (hasAny(text, e.getValue())) {
                found.add(e.getKey());
            }
        }
        return found;
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.toLowerCase(Locale.ROOT);
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean tamil = c >= '\u0B80' && c <= '\u0BFF';
            if (Character.isLetterOrDigit(c) || tamil || c == ':' || c == '.') {
                b.append(c);
            } else {
                b.append(' ');
            }
        }
        return b.toString().replaceAll("\\s+", " ").trim();
    }
}
