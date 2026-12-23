package com.nooru.editingagent.brain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The app's brain: every rule here comes from the CapCut knowledge base (sections 0 to 10) plus his own
 * standing instructions about how his reels should look. Nothing is invented outside those two sources.
 * All of it is written the way he talks: Tamil in English letters, mixed with English editing words.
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
        public final String colour;    // clean | warm | cool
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
        s.add(new EditStep(Item.SETUP, "Pudhu project",
                "CapCut → New project → " + c.clipCount() + " clips tick pannunga → Add.",
                "Modhalla CapCut-la new project, clips tick panni Add pannunga.", "new_project", false));
        String ratio = "Ratio → 9:16 (clip edhuvum select aagaama irukanum).";
        if (!c.clips.isEmpty() && !c.clips.get(0).isPortrait()) {
            ratio += " Indha clip neelama irukku, 9:16-la vettum - frame sariya irukka paarunga.";
        }
        s.add(new EditStep(Item.SETUP, "9:16 ratio",
                ratio, "Ratio 9:16 set pannunga. Reel neraa, vertical-a irukanum.", "ratio_9_16", false));
        return s;
    }

    private static List<EditStep> trim(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        int i = 1;
        for (ClipInfo clip : c.clips) {
            s.add(new EditStep(Item.TRIM, "Clip " + i + " trim",
                    "clip " + i + ": " + ts(c.inPoint(clip)) + " → " + ts(c.outPoint(clip))
                            + " (rendu orathayum iluthu vettunga).",
                    "Clip " + i + "-ai " + ts(c.inPoint(clip)) + "-la irundhu " + ts(c.outPoint(clip))
                            + " varaikkum vettunga.", "timeline_zoom", true));
            i++;
        }
        if (c.clips.isEmpty()) {
            s.add(new EditStep(Item.TRIM, "Ovvoru clip-um trim",
                    "Ovvoru clip-oda rendu orathayum iluthu, thevai illaadha modhal-kadaisi paagutha vettunga.",
                    "Ovvoru clip-um orathula irundhu vettunga.", "timeline_zoom", true));
        }
        if ("tight".equals(c.pace)) {
            s.add(new EditStep(Item.TRIM, "Naduvula thevai illaadhathu",
                    "Playhead → Split → nadu paagutha thatti → Delete. Kai maraiyura maadhiri irundha konjam adhigama vidunga.",
                    "Naduvula thevai illaadha paagutha split panni delete pannunga.", "split", true));
        }
        return s;
    }

    private static List<EditStep> jcut(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.JCUT, "Sound modhala varanum",
                "Rendu clip naduvula gap irukakoodadhu. Adutha clip-oda sound-a 0.3-0.5s idathu pakkam ilunga (J-cut).",
                "Adutha clip sound konjam modhala varanum. Adha idathu pakkam ilunga.", "audio_extract", true));
        s.add(new EditStep(Item.JCUT, "Double sound varama paarunga",
                "Double sound ketta: clip → Volume → 0.",
                "Ore sound rendu thadava ketta, oru clip volume-a zero pannunga.", "volume", true));
        return s;
    }

    private static List<EditStep> speed(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String rate = "tight".equals(c.pace) ? "1.8x" : ("relaxed".equals(c.pace) ? "1.2x" : "1.5x");
        s.add(new EditStep(Item.SPEED, "Speed " + rate,
                "Pechu illaadha movement-la mattum: clip → Speed → Curve → " + rate + ". Pechu irukura idathula ramp pannaadhinga.",
                "Pechu illaadha idathula mattum speed " + rate + " aakunga.", "speed_curve", true));
        s.add(new EditStep(Item.SPEED, "Smooth slow mo",
                "Slow mo thatti thattina Smooth slow mo on pannunga.",
                "Slow mo thatti thattina smooth slow mo on pannunga.", "smooth_slowmo", false));
        return s;
    }

    private static List<EditStep> transition(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.TRANSITION, "Oru transition mattum",
                "Rendu clip naduvula irukura chinna vella chathuratha thattunga → Fade → 0.3s → ✓. Pro badge irukaradha thavirkunga.",
                "Clip naduvula oru transition mattum podunga. Pro badge irundha vendaam.", "transition_square", true));
        return s;
    }

    private static List<EditStep> text(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String place;
        if ("top".equals(c.textStyle)) {
            place = "mela rendu paagula, clean-a irukura idathula";
        } else if ("centre".equals(c.textStyle)) {
            place = "naduvula, clean-a irukura idathula (mugathula padaama)";
        } else {
            place = "keezha moonu-la oru paagula, clean-a irukura idathula";
        }
        String anim = "pop".equals(c.textAnim) ? "Animation → In → Pop (chinna pop)"
                : ("fade".equals(c.textAnim) ? "Animation → In → Fade (medhuva varum)" : "Animation → In → Typewriter");
        if (c.shop) {
            s.add(new EditStep(Item.TEXT, "AN-NOOR ezhuthu",
                    "Text → Add text → AN-NOOR (rose/pink) → chinna font → " + place + " → 3s → " + anim
                            + ". Mobile number podakoodadhu.",
                    "AN-NOOR-a rose colour-la chinna-a " + place + " podunga. Number poda vendaam.",
                    "text_add", false));
            s.add(new EditStep(Item.TEXT, "Mobile Service Point",
                    "Adutha line: Mobile Service Point (blue), adhe idathula chinna-a.",
                    "Keezha Mobile Service Point-a blue colour-la podunga.", "text_type", true));
        } else {
            s.add(new EditStep(Item.TEXT, "Chinna text",
                    "Text → Add text → chinna font → " + place + " → 3s → " + anim
                            + ". Mugam, kai, product mela ezhuthu vizhakoodadhu.",
                    "Chinna ezhuthu, " + place + " mattum podunga. Mugathula vizhakoodadhu.", "text_add", false));
        }
        return s;
    }

    private static List<EditStep> captions(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.CAPTIONS, "Auto caption",
                "Text → Auto captions → Tamil → Generate → Edit captions (thappa vandha vaarthaiya sari pannunga) → Done.",
                "Auto caption pottu, thappa vandha vaarthaiya sari pannunga.", "auto_captions", false));
        s.add(new EditStep(Item.CAPTIONS, "Caption idam",
                "Caption block-a oru thadava mattum nagarthunga; ovvoru scene-layum mugathoda sari paarunga.",
                "Caption mugathula vizhaama paarunga.", null, true));
        return s;
    }

    private static List<EditStep> sfx(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        double at = c.targetSeconds * 0.3;
        s.add(new EditStep(Item.SFX, "Oru sound, sariyaana idathula",
                "Playhead-a " + ts(at) + "-la vaiyunga → Audio → Sounds → whoosh → + → adhoda peak-a andha movement-la vaiyunga → Volume 40%.",
                ts(at) + "-la oru whoosh sound podunga, 40% volume.", "audio_sounds", true));
        if ("bold".equals(c.sound)) {
            double hit = c.targetSeconds * 0.65;
            s.add(new EditStep(Item.SFX, "Oru impact",
                    ts(hit) + "-la (text pop illa part click) oru hit → Volume 60%. Romba sathama irundha kuraikunga.",
                    ts(hit) + "-la oru impact sound, 60%.", "audio_sounds", true));
        }
        s.add(new EditStep(Item.SFX, "Sound-a trim pannunga",
                "Sound clip-oda vaal paagutha iluthu, andha movement-ku aprama odaama vettunga.",
                "Sound andha movement-ku aprama odaama vettunga.", null, true));
        return s;
    }

    private static List<EditStep> music(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String track = "soft".equals(c.musicStyle) ? "medhuvaana instrumental"
                : ("lofi".equals(c.musicStyle) ? "lofi / chill track" : "light beat irukura track");
        s.add(new EditStep(Item.MUSIC, "Background music",
                "Audio → Sounds (illa From device) → " + track + " therndheduthu + → rendaavathu audio track-a varum.",
                "Background music podunga. Silent-a vida koodadhu.", "audio_sounds", true));
        String level = "bold".equals(c.sound) ? "20-25%" : "15-18%";
        s.add(new EditStep(Item.MUSIC, "Voice keezha music",
                "Audio ducking irundha: 6-12 dB. Illaina Volume " + level + " + keyframes. Pechu mudinjadhukku apram music medhuva mela varanum.",
                "Pechu nerathula music " + level + " a kuraiyanum.", "volume", true));
        return s;
    }

    private static List<EditStep> colour(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String look;
        if ("warm".equals(c.colour)) {
            look = "Temperature +3 (konjam vethuvethuppa)";
        } else if ("cool".equals(c.colour)) {
            look = "Temperature -5 (cool tone)";
        } else {
            look = "Temperature -2 (shop manjal velicham poganum)";
        }
        s.add(new EditStep(Item.COLOUR, "Colour correction",
                "clip → Adjust → Brightness +3 → Contrast +5 → " + look + " → Saturation +4 → Sharpen +8 → Apply to all.",
                "Clip-a adjust panni brightness, contrast, colour, sharpen konjam ethunga.", "adjust", true));
        s.add(new EditStep(Item.COLOUR, "Sharpen alavu",
                "Sharpen adhigama irundha mudhi, ezhuthu orathula vella rekai varum - apdi vandha kuraikunga. Focus thappana clip-a sharpen sari pannaadhu.",
                "Sharpen romba ethaadhinga. Focus thappa irundha adhu sariyaagaadhu.", null, true));
        return s;
    }

    private static List<EditStep> export(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        int fps = c.fps >= 50 ? 60 : 30;
        s.add(new EditStep(Item.EXPORT, "Export settings",
                "Export → resolution label-a thatti → 1080p → " + fps + " fps → Bitrate Higher → MP4 / H.264.",
                "Export-la 1080p, " + fps + " fps, bitrate Higher, H.264.", "export_open", false));
        s.add(new EditStep(Item.EXPORT, "Export-ku munnaadi check",
                "9:16-a irukka, mugamum ezhuthum vettalaiya paarunga. Export aanadhum phone-la oru thadava play panni paarunga.",
                "Export aanadhum oru thadava paarunga.", "export_start", false));
        return s;
    }

    private static List<EditStep> keyframe(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        String move = "pan".equals(c.zoom) ? "padatha iluthu nagarthunga (pan)" : "rendu viralala zoom pannunga (push-in 1.2x)";
        s.add(new EditStep(Item.KEYFRAME, "Keyframe zoom",
                "clip select → playhead modhal idathula diamond (+) → kadaisi idathula diamond → anga " + move + ".",
                "Zoom venumna rendu keyframe vaithu " + move + ".", "keyframe_diamond", true));
        return s;
    }

    private static List<EditStep> blurBg(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.BLUR_BG, "Background blur - base",
                "Effects → Video effects → Blur → adippadai clip muzhuvathum apply.",
                "Background blur panna, modhalla base clip-la blur effect podunga.", "effects_blur", true));
        s.add(new EditStep(Item.BLUR_BG, "Mela oru clip",
                "Overlay → Add overlay → adhe clip → adhe thodakkam, crop, scale, duration.",
                "Adhe clip-a overlay-a mela podunga.", "overlay_add", true));
        s.add(new EditStep(Item.BLUR_BG, "Neenga sharp, shop blur",
                "overlay select → Remove BG → oru movement-la oratha check pannunga → oru clip sound-a mute pannunga.",
                "Overlay-la Remove BG podunga. Neenga sharp-a, shop blur-a irukum.", "remove_bg", true));
        return s;
    }

    private static List<EditStep> overlay(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.OVERLAY, "Overlay photo",
                "timeline kaali idatha thatti → Overlay → Add overlay → photo/clip → Add.",
                "Photo-a overlay-a podunga.", "overlay_add", true));
        s.add(new EditStep(Item.OVERLAY, "Chinna-a, mugam thavira",
                "Preview-la rendu viralala chinna-a aaki, mugathukku pakkathula thavirttu vaiyunga; neratha sari pannunga.",
                "Chinna-a, mugathula vizhaama vaiyunga.", null, true));
        return s;
    }

    private static List<EditStep> magnifier(Ctx c) {
        List<EditStep> s = new ArrayList<>();
        s.add(new EditStep(Item.MAGNIFIER, "Circle zoom - overlay",
                "Overlay → Add overlay → adhe clip → base-ku align → 1.5-2x perisakunga.",
                "Circle zoom venumna, adhe clip-a overlay-a pottu perisakunga.", "overlay_add", true));
        s.add(new EditStep(Item.MAGNIFIER, "Circle mask + feather",
                "Mask → Circle → vattatha andha idathula vaiyunga → konjam Feather.",
                "Mask-la Circle pottu, andha idathula vaiyunga.", "mask_circle", true));
        s.add(new EditStep(Item.MAGNIFIER, "Lens nagaranum",
                "mask position + overlay position rendayum serthu keyframe pannunga → overlay sound-a mute.",
                "Lens andha idathoda nagaranum. Overlay sound-a mute pannunga.", "keyframe_diamond", true));
        return s;
    }
}
