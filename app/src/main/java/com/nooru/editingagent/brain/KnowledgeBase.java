package com.nooru.editingagent.brain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The app's brain: every rule here comes from the CapCut knowledge base (sections 0 to 10) plus his own
 * standing instructions about how his reels should look. Nothing is invented outside those two sources.
 */
public final class KnowledgeBase {

    /** Everything a plan needs to fill in real numbers. */
    public static final class Ctx {
        public final List<ClipInfo> clips;
        public final int targetSeconds;
        public final String pace;      // tight | even | relaxed
        public final String sound;     // subtle | bold
        public final String textStyle; // lower | top | centre
        public final String textAnim;  // pop | fade | type
        public final String musicStyle; // soft | lofi | beat
        public final String zoom;      // none | push | pan
        public final String colour;    // clean | warm
        public final boolean captions;
        public final boolean transition;
        public final boolean shop;
        public final int fps;

        public Ctx(List<ClipInfo> clips, int targetSeconds, String pace, String sound, String textStyle,
                   String textAnim, String musicStyle, String zoom, String colour, boolean captions,
                   boolean transition, boolean shop, int fps) {
            this.clips = clips;
            this.targetSeconds = targetSeconds;
            this.pace = pace;
            this.sound = sound;
            this.textStyle = textStyle;
            this.textAnim = textAnim;
            this.musicStyle = musicStyle;
            this.zoom = zoom;
            this.colour = colour;
            this.captions = captions;
            this.transition = transition;
            this.shop = shop;
            this.fps = fps;
        }

        public int clipCount() {
            return clips.isEmpty() ? 1 : clips.size();
        }

        public double totalSeconds() {
            double t = 0;
            for (ClipInfo c : clips) {
                t += c.seconds();
            }
            return t > 0 ? t : 15.0 * clipCount();
        }

        public double inPoint(ClipInfo c) {
            return 0.5;
        }

        public double outPoint(ClipInfo c) {
            double d = c.seconds() > 0 ? c.seconds() : 15.0;
            return Math.max(1.5, d - 0.5);
        }
    }

    private KnowledgeBase() {
    }

    public static String ts(double seconds) {
        int m = (int) (seconds / 60);
        double s = seconds - m * 60;
        return String.format(Locale.US, "%d:%04.1f", m, s);
    }

    public static List<EditStep> steps(Item item, Ctx c) {
        switch (item) {
            case SETUP:
                return setup(c);
            case TRIM:
                return trim(c);
            case JCUT:
                return jcut(c);
            case SPEED:
                return speed(c);
            case TRANSITION:
                return transition(c);
            case TEXT:
                return text(c);
            case CAPTIONS:
                return captions(c);
            case SFX:
                return sfx(c);
            case MUSIC:
                return music(c);
            case COLOUR:
                return colour(c);
            case EXPORT:
                return export(c);
            case KEYFRAME:
                return keyframe(c);
            case BLUR_BG:
                return blurBg(c);
            case OVERLAY:
                return overlay(c);
            case MAGNIFIER:
                return magnifier(c);
            default:
                return new ArrayList<>();
        }
    }

    private static List<EditStep> setup(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.SETUP, "புது ப்ராஜெக்ட்",
                "CapCut → New project → " + c.clipCount() + " clips tick → Add.",
                "முதல்ல CapCut-ல new project, க்ளிப்ஸ் டிக் பண்ணி Add பண்ணுங்க.", "new_project", false));
        String ratio = "Ratio → 9:16 (deselect any clip first).";
        if (!c.clips.isEmpty() && !c.clips.get(0).isPortrait()) {
            ratio += " இந்த க்ளிப் நீளமா இருக்கு, 9:16-ல வெட்டும் - ஃப்ரேம் சரியா இருக்கான்னு பாருங்க.";
        }
        s.add(new EditStep(Item.SETUP, "9:16 ரேஷியோ",
                ratio, "ரேஷியோ 9:16 செட் பண்ணுங்க. ரீல் செங்குத்தா தான் இருக்கணும்.", "ratio_9_16", false));
        return s;
    }

    private static List<EditStep> trim(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        int i = 1;
        for (ClipInfo clip : c.clips) {
            s.add(new EditStep(Item.TRIM, "க்ளிப் " + i + " ட்ரிம்",
                    "clip " + i + ": " + ts(c.inPoint(clip)) + " → " + ts(c.outPoint(clip))
                            + " (இரண்டு ஓரத்தையும் இழுத்து வெட்டுங்க).",
                    "க்ளிப் " + i + "-ஐ " + ts(c.inPoint(clip)) + "-ல இருந்து " + ts(c.outPoint(clip)) + " வரை வெட்டுங்க.",
                    "timeline_zoom", true));
            i++;
        }
        if (c.clips.isEmpty()) {
            s.add(new EditStep(Item.TRIM, "ஒவ்வொரு க்ளிப்பும் ட்ரிம்",
                    "ஒவ்வொரு க்ளிப்பின் இரு ஓரத்தையும் இழுத்து, தேவையில்லாத முதல்-கடைசி பகுதியை வெட்டுங்க.",
                    "ஒவ்வொரு க்ளிப்பும் ஓரத்துல இருந்து வெட்டுங்க.", "timeline_zoom", true));
        }
        if ("tight".equals(c.pace)) {
            s.add(new EditStep(Item.TRIM, "நடுவுல தேவையில்லாததை நீக்கு",
                    "playhead → Split → நடுப் பகுதியைத் தட்டி → Delete. கை மறையுற மாதிரி இருந்தா கொஞ்சம் அதிகமா விடுங்க.",
                    "நடுவுல தேவையில்லாத பகுதியை split பண்ணி delete பண்ணுங்க.", "split", true));
        }
        return s;
    }

    private static List<EditStep> jcut(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.JCUT, "சவுண்ட் முன்னாடி வரட்டும்",
                "இரண்டு க்ளிப் இடையில இடைவெளி இல்லாம இருக்கணும். அடுத்த க்ளிப்போட சவுண்டை 0.3-0.5s இடது பக்கம் இழுங்க (J-cut).",
                "அடுத்த க்ளிப்போட சவுண்ட் கொஞ்சம் முன்னாடியே வரணும். அதை இடது பக்கம் இழுங்க.", "audio_extract", true));
        s.add(new EditStep(Item.JCUT, "சவுண்ட் திரும்பாது பாருங்க",
                "டபுள் சவுண்ட் கேட்டா: க்ளிப் → Volume → 0.",
                "ஒரே சவுண்ட் ரெண்டு தடவை கேட்டா ஒரு க்ளிப்போட volume-ஐ சுன்னாக்குங்க.", "volume", true));
        return s;
    }

    private static List<EditStep> speed(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String rate = "tight".equals(c.pace) ? "1.8x" : ("relaxed".equals(c.pace) ? "1.2x" : "1.5x");
        s.add(new EditStep(Item.SPEED, "ஸ்பீடு " + rate,
                "பேச்சு இல்லாத நகர்வுப் பகுதியில மட்டும்: clip → Speed → Curve → " + rate + ". பேச்சு இருக்குற இடத்துல ரேம் பண்ணாதீங்க.",
                "பேச்சு இல்லாத இடத்துல மட்டும் ஸ்பீடு " + rate + " ஆக்குங்க.", "speed_curve", true));
        s.add(new EditStep(Item.SPEED, "ஸ்மூத் ஸ்லோ மோ",
                "ஸ்லோ மோ தட்டுத் தட்டுன்னு இருந்தா Smooth slow mo ஆன் பண்ணுங்க.",
                "ஸ்லோ மோ தட்டுத் தட்டுன்னா smooth slow mo ஆன் பண்ணுங்க.", "smooth_slowmo", false));
        return s;
    }

    private static List<EditStep> transition(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.TRANSITION, "ஒரே டிரான்சிஷன்",
                "இரண்டு க்ளிப் இடையில உள்ள சின்ன வெள்ளை சதுரத்தைத் தட்டி → Fade → 0.3s → ✓. Pro பேட்ஜ் இருக்குறதைத் தவிர்க்கணும்.",
                "க்ளிப் இடையில ஒரே ஒரு டிரான்சிஷன் மட்டும் போடுங்க. Pro பேட்ஜ் இருந்தா வேண்டாம்.", "transition_square", true));
        return s;
    }

    private static List<EditStep> text(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String place;
        if ("top".equals(c.textStyle)) {
            place = "மேல இரண்டு பங்குல, க்ளீனா இருக்குற இடத்துல";
        } else if ("centre".equals(c.textStyle)) {
            place = "நடுவுல, க்ளீனா இருக்குற இடத்துல (முகத்துல படாம)";
        } else {
            place = "கீழ மூண்ல ஒரு பங்குல, க்ளீனா இருக்குற இடத்துல";
        }
        String anim = "pop".equals(c.textAnim) ? "Animation → In → Pop (சின்னதா பாப்)"
                : ("fade".equals(c.textAnim) ? "Animation → In → Fade (மெதுவா வரும்)" : "Animation → In → Typewriter");
        if (c.shop) {
            s.add(new EditStep(Item.TEXT, "AN-NOOR எழுத்து",
                    "Text → Add text → AN-NOOR (rose/pink) → சின்ன ஃபான்ட் → " + place + " → 3s → " + anim + ". மொபைல் நம்பர் போடக்கூடாது.",
                    "AN-NOOR-ஐ ரோஸ் கலர்ல சின்னதா " + place + " போடுங்க. நம்பர் போட வேண்டாம்.",
                    "text_add", false));
            s.add(new EditStep(Item.TEXT, "Mobile Service Point",
                    "அடுத்த வரி: Mobile Service Point (blue), அதே இடத்துல சின்னதா.",
                    "கீழ Mobile Service Point-ஐ நீல கலர்ல போடுங்க.", "text_type", true));
        } else {
            s.add(new EditStep(Item.TEXT, "சின்ன டெக்ஸ்ட்",
                    "Text → Add text → சின்ன ஃபான்ட் → " + place + " → 3s → " + anim + ". முகம், கை, பொருள் மேல எழுத்து விழக்கூடாது.",
                    "சின்ன எழுத்து, " + place + " மட்டும் போடுங்க. முகத்துல விழக்கூடாது.", "text_add", false));
        }
        return s;
    }

    private static List<EditStep> captions(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.CAPTIONS, "ஆட்டோ கேப்ஷன்",
                "Text → Auto captions → Tamil → Generate → Edit captions (தப்பா வந்த வார்த்தைகளைச் சரி பண்ணுங்க) → Done.",
                "ஆட்டோ கேப்ஷன் போட்டு, தப்பா வந்த வார்த்தைகளைச் சரி பண்ணுங்க.", "auto_captions", false));
        s.add(new EditStep(Item.CAPTIONS, "கேப்ஷன் இடம்",
                "கேப்ஷன் பிளாக்கை ஒரு தடவை மட்டும் நகர்த்துங்க; ஒவ்வொரு சீன்லயும் முகத்தோட சரி பாருங்க.",
                "கேப்ஷன் முகத்துல விழாம பாருங்க.", null, true));
        return s;
    }

    private static List<EditStep> sfx(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        double at = c.targetSeconds * 0.3;
        s.add(new EditStep(Item.SFX, "ஒரு சவுண்ட், சரியான இடத்துல",
                "playhead-ஐ " + ts(at) + "-ல வையுங்க → Audio → Sounds → whoosh → + → அதன் peak-ஐ அந்த நகர்வுல வையுங்க → Volume 40%.",
                ts(at) + "-ல ஒரு whoosh சவுண்ட் போடுங்க, 40% volume.", "audio_sounds", true));
        if ("bold".equals(c.sound)) {
            double hit = c.targetSeconds * 0.65;
            s.add(new EditStep(Item.SFX, "ஒரு இம்பாக்ட்",
                    ts(hit) + "-ல (டெக்ஸ்ட் பாப் அல்லது பார்ட் க்ளிக்) ஒரு hit → Volume 60%. ரொம்ப சத்தமா இருந்தா குறைக்கணும்.",
                    ts(hit) + "-ல ஒரு இம்பாக்ட் சவுண்ட், 60%.", "audio_sounds", true));
        }
        s.add(new EditStep(Item.SFX, "சவுண்ட் நீளத்தை ட்ரிம்",
                "சவுண்ட் க்ளிப்பின் வால் பகுதியை இழுத்து, அந்த நகர்வுக்கு அப்புறம் ஓடாம வெட்டுங்க.",
                "சவுண்ட் அந்த நகர்வுக்கு அப்புறம் ஓடாம வெட்டுங்க.", null, true));
        return s;
    }

    private static List<EditStep> music(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String track = "soft".equals(c.musicStyle) ? "மெதுவான இன்ஸ்ட்ருமெண்டல்"
                : ("lofi".equals(c.musicStyle) ? "லோஃபை / சில் ட்ராக்" : "லேசான பீட் உள்ள ட்ராக்");
        s.add(new EditStep(Item.MUSIC, "பேக்ரவுண்ட் மியூசிக்",
                "Audio → Sounds (அல்லது From device) → " + track + " தேர்ந்தெடுத்து + → ரெண்டாவது ஆடியோ ட்ராக்கா வரும்.",
                "பேக்ரவுண்ட் மியூசிக் போடுங்க. சைலன்ட்டா விடக்கூடாது.", "audio_sounds", true));
        String level = "bold".equals(c.sound) ? "20-25%" : "15-18%";
        s.add(new EditStep(Item.MUSIC, "வாய்ஸ் கீழ மியூசிக்",
                "Audio ducking இருந்தா: 6-12 dB. இல்லைனா Volume " + level + " + keyframes. பேச்சு முடிஞ்சதும் மியூசிக் மெதுவா மேல வரணும்.",
                "பேச்சு நேரத்துல மியூசிக் " + level + " ஆ குறையணும்.", "volume", true));
        return s;
    }

    private static List<EditStep> colour(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String look;
        if ("warm".equals(c.colour)) {
            look = "Temperature +3 (கொஞ்சம் வெதுவெதுப்பா)";
        } else if ("cool".equals(c.colour)) {
            look = "Temperature -5 (கூல் டோன்)";
        } else {
            look = "Temperature -2 (ஷாப் மஞ்சள் வெளிச்சம் போகணும்)";
        }
        s.add(new EditStep(Item.COLOUR, "கலர் கரெக்ஷன்",
                "clip → Adjust → Brightness +3 → Contrast +5 → " + look + " → Saturation +4 → Sharpen +8 → Apply to all.",
                "க்ளிப்பை அட்ஜஸ்ட் பண்ணி பிரைட்னஸ், கான்ட்ராஸ்ட், கலர், ஷார்பன் கொஞ்சம் ஏத்துங்க.", "adjust", true));
        s.add(new EditStep(Item.COLOUR, "ஷார்பன் அளவு",
                "ஷார்பன் அதிகமா இருந்தா முடி, எழுத்து ஓரத்துல வெள்ளை ரேகை வரும் - அப்படி வந்தா குறைக்கணும். ஃபோகஸ் தப்பான க்ளிப்பை ஷார்பன் சரி பண்ணாது.",
                "ஷார்பன் ரொம்ப ஏத்தாதீங்க. ஃபோகஸ் தப்பா இருந்தா அது சரியாகாது.", null, true));
        return s;
    }

    private static List<EditStep> export(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        int fps = c.fps >= 50 ? 60 : 30;
        s.add(new EditStep(Item.EXPORT, "எக்ஸ்போர்ட் செட்டிங்ஸ்",
                "Export → resolution லேபலைத் தட்டி → 1080p → " + fps + " fps → Bitrate Higher → MP4 / H.264.",
                "எக்ஸ்போர்ட்ல 1080p, " + fps + " எஃப்எஸ், பிட்ரேட் Higher, H.264.", "export_open", false));
        s.add(new EditStep(Item.EXPORT, "எக்ஸ்போர்ட் முன் செக்",
                "9:16 ஆ இருக்கா, முகமும் எழுத்தும் வெட்டலையா பாருங்க. எக்ஸ்போர்ட் ஆனதும் போன்ல ஒரு தடவை ப்ளே பண்ணி பாருங்க.",
                "எக்ஸ்போர்ட் ஆனதும் ஒரு தடவை பாருங்க.", "export_start", false));
        return s;
    }

    private static List<EditStep> keyframe(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String move = "pan".equals(c.zoom) ? "படத்தை இழுத்து நகர்த்துங்க (pan)" : "இரு விரலால ஜூம் பண்ணுங்க (push-in 1.2x)";
        s.add(new EditStep(Item.KEYFRAME, "கீஃப்ரேம் ஜூம்",
                "clip select → playhead முதல் இடத்துல diamond (+) → இறுதி இடத்துல diamond → அங்க " + move + ".",
                "ஜூம் வேணும்னா ரெண்டு கீஃப்ரேம் வைச்சு " + move + ".", "keyframe_diamond", true));
        return s;
    }

    private static List<EditStep> blurBg(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.BLUR_BG, "பின்னணி ப்ளர் - base",
                "Effects → Video effects → Blur → அடிப்படை க்ளிப் முழுவதும் அப்ளை.",
                "பின்னணி ப்ளர் பண்ண, முதல்ல பேஸ் க்ளிப்புல blur எஃபெக்ட் போடுங்க.", "effects_blur", true));
        s.add(new EditStep(Item.BLUR_BG, "மேல ஒரு க்ளிப்",
                "Overlay → Add overlay → அதே க்ளிப் → அதே தொடக்கம், crop, scale, duration.",
                "அதே க்ளிப்பை ஓவர்லேயா மேல போடுங்க.", "overlay_add", true));
        s.add(new EditStep(Item.BLUR_BG, "நீங்க ஷார்ப், ஷாப் ப்ளர்",
                "overlay select → Remove BG → ஒரு நகர்வுல ஓரத்தைச் செக் பண்ணுங்க → ஒரு க்ளிப்போட சவுண்டை மியூட் பண்ணுங்க.",
                "ஓவர்லேல Remove BG போடுங்க. நீங்க ஷார்ப்பா, ஷாப் ப்ளரா இருக்கும்.", "remove_bg", true));
        return s;
    }

    private static List<EditStep> overlay(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.OVERLAY, "ஓவர்லே போட்டோ",
                "timeline காலி இடத்தைத் தட்டி → Overlay → Add overlay → போட்டோ/க்ளிப் → Add.",
                "போட்டோவை ஓவர்லேயா போடுங்க.", "overlay_add", true));
        s.add(new EditStep(Item.OVERLAY, "சின்னதா, முகம் தவிர",
                "ப்ரிவியூல இரு விரலால சின்னதா ஆக்கி, முகத்துக்கு பக்கத்துல தவிர்த்து வையுங்க; நேரத்தைச் சரி பண்ணுங்க.",
                "சின்னதா, முகத்துல விழாம வையுங்க.", null, true));
        return s;
    }

    private static List<EditStep> magnifier(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.MAGNIFIER, "வட்ட ஜூம் - ஓவர்லே",
                "Overlay → Add overlay → அதே க்ளிப் → base-க்கு align → 1.5-2x பெரிசாக்குங்க.",
                "வட்ட ஜூம் வேணும்னா, அதே க்ளிப்பை ஓவர்லேயா போட்டு பெரிசாக்குங்க.", "overlay_add", true));
        s.add(new EditStep(Item.MAGNIFIER, "Circle mask + feather",
                "Mask → Circle → வட்டத்தை அந்த இடத்துல வையுங்க → கொஞ்சம் Feather.",
                "மாஸ்க்ல Circle போட்டு, அந்த இடத்துல வையுங்க.", "mask_circle", true));
        s.add(new EditStep(Item.MAGNIFIER, "லென்ஸ் நகரணும்",
                "mask position + overlay position ரெண்டையும் சேர்த்து keyframe பண்ணுங்க → overlay சவுண்டை மியூட்.",
                "லென்ஸ் அந்த இடத்தோட நகரணும். ஓவர்லே சவுண்டை மியூட் பண்ணுங்க.", "keyframe_diamond", true));
        return s;
    }
}
