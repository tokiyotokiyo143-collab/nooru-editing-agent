package com.nooru.editingagent.brain;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * Turns what he asked for into several different editing ideas. No model, no cloud: the ideas are the
 * knowledge base's rules, arranged by the few things that change how a reel feels (pacing, sound, text
 * place, colour, captions, zoom). Same request plus the same counter always gives the same idea, and
 * consecutive ideas are always different.
 */
public final class IdeaEngine {

    private static final String[] PACE = {"tight", "even", "relaxed"};
    private static final String[] TEXT_PLACE = {"lower", "top", "centre"};
    private static final String[] TEXT_ANIM = {"pop", "fade", "type"};
    private static final String[] COLOUR = {"clean", "warm", "cool"};
    private static final String[] SOUND = {"subtle", "bold"};
    private static final String[] MUSIC_STYLE = {"soft", "lofi", "beat"};
    private static final String[] ZOOM = {"none", "push", "pan"};

    /** 3 x 3 x 3 x 3 x 2 x 3 x 2 x 3 = 2916 different ideas before anything repeats. */
    public static final int VARIANTS = 2916;

    /** The order the knowledge base says to work in, with export last. */
    private static final Item[] ORDER = {
            Item.SETUP, Item.TRIM, Item.JCUT, Item.SPEED, Item.COLOUR, Item.SFX, Item.MUSIC,
            Item.TEXT, Item.CAPTIONS, Item.TRANSITION, Item.KEYFRAME, Item.BLUR_BG, Item.OVERLAY,
            Item.MAGNIFIER, Item.EXPORT
    };

    private static final EnumSet<Item> DEFAULTS = EnumSet.of(
            Item.SETUP, Item.TRIM, Item.COLOUR, Item.TEXT, Item.MUSIC, Item.EXPORT);

    private IdeaEngine() {
    }

    /** The plan for one variant counter. Counter 0, 1, 2 are the first three ideas he sees. */
    public static EditPlan generate(ParsedRequest req, List<ClipInfo> clips, int variant) {
        int idx = Math.floorMod(variant * 41, VARIANTS);

        String pace = PACE[idx % 3];
        idx /= 3;
        String textPlace = TEXT_PLACE[idx % 3];
        idx /= 3;
        String textAnim = TEXT_ANIM[idx % 3];
        idx /= 3;
        String colour = COLOUR[idx % 3];
        idx /= 3;
        String sound = SOUND[idx % 2];
        idx /= 2;
        String musicStyle = MUSIC_STYLE[idx % 3];
        idx /= 3;
        boolean captions = (idx % 2) == 1;
        idx /= 2;
        String zoom = ZOOM[idx % 3];

        EnumSet<Item> items = EnumSet.noneOf(Item.class);
        if (req.items.isEmpty()) {
            items.addAll(DEFAULTS);
        } else {
            items.addAll(req.items);
        }
        // A project always needs its shape set and an export, whatever he asked for.
        items.add(Item.SETUP);
        items.add(Item.EXPORT);
        if (captions && (items.contains(Item.TEXT) || req.items.isEmpty())) {
            items.add(Item.CAPTIONS);
        }

        int fps = 0;
        for (ClipInfo c : clips) {
            fps = Math.max(fps, c.fps);
        }
        int target = req.targetSeconds > 0 ? req.targetSeconds : suggestLength(clips, pace);

        KnowledgeBase.Ctx ctx = new KnowledgeBase.Ctx(clips, target, pace, sound, textPlace, textAnim,
                musicStyle, zoom, colour, captions, true, req.mentionsShop, fps);

        List<EditStep> steps = new ArrayList<>();
        for (Item item : ORDER) {
            if (items.contains(item)) {
                steps.addAll(KnowledgeBase.steps(item, ctx));
            }
        }

        String title = title(req, pace, sound, captions);
        String summary = summary(req, clips, target, steps.size(), pace, colour, zoom);
        return new EditPlan(variant + 1, title, summary, steps, target);
    }

    public static List<EditPlan> ideas(ParsedRequest req, List<ClipInfo> clips, int fromVariant, int count) {
        List<EditPlan> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            out.add(generate(req, clips, fromVariant + i));
        }
        return out;
    }

    static int suggestLength(List<ClipInfo> clips, String pace) {
        double total = 0;
        for (ClipInfo c : clips) {
            total += c.seconds();
        }
        if (total <= 0) {
            total = 15.0 * Math.max(1, clips.size());
        }
        double keep = "tight".equals(pace) ? 0.55 : ("relaxed".equals(pace) ? 0.8 : 0.68);
        int secs = (int) Math.round(total * keep);
        if (secs < 12) {
            secs = 12;
        }
        if (secs > 60) {
            secs = 60;
        }
        return secs;
    }

    private static String title(ParsedRequest req, String pace, String sound, boolean captions) {
        String subject = req.mentionsShop ? "Service reel" : "Product reel";
        String paceWord = "tight".equals(pace) ? "fast cut"
                : ("relaxed".equals(pace) ? "slow shot" : "clean cutting");
        String soundWord = "bold".equals(sound) ? "beat-sync" : "light sound";
        String tail = captions ? " · captions" : "";
        return subject + " · " + paceWord + " · " + soundWord + tail;
    }

    private static String summary(ParsedRequest req, List<ClipInfo> clips, int target, int steps,
                                  String pace, String colour, String zoom) {
        String colourWord = "warm".equals(colour) ? "warm colour"
                : ("cool".equals(colour) ? "cool tone" : "natural colour");
        String zoomWord = "push".equals(zoom) ? "medhuva zoom-in"
                : ("pan".equals(zoom) ? "side-a nagaruvom" : "zoom illama");
        String paceWord = "tight".equals(pace) ? "vegama pogum"
                : ("relaxed".equals(pace) ? "nidhanama pogum" : "normal speed");
        return String.format(Locale.US,
                "%d clips · sumara %d seconds · %d steps. %s, %s, %s.",
                Math.max(1, clips.size()), target, steps, paceWord, colourWord, zoomWord);
    }
}
