package com.nooru.editingagent.capcut;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Where the buttons are, by the words CapCut shows on them. CapCut renames things between versions, so
 * every entry carries several possible labels and he can teach the app the right one on his build.
 */
public final class LabelMap {

    public static final Map<String, String[]> LABELS = new LinkedHashMap<>();
    public static final Map<String, String> TITLES = new LinkedHashMap<>();

    static {
        put("new_project", "New project", "New project", "New Project", "Start creating");
        put("ratio_9_16", "9:16", "Ratio", "Format", "9:16");
        put("timeline_zoom", "Split", "Trim");
        put("split", "Split");
        put("delete", "Delete");
        put("speed_curve", "Speed", "Curve", "Normal");
        put("smooth_slowmo", "Smooth slow mo", "Smooth slow-mo");
        put("transition_square", "Transitions", "Dissolve");
        put("text_add", "Text", "Add text");
        put("text_type", "Add text", "Text");
        put("auto_captions", "Auto captions", "Captions", "Auto caption");
        put("audio_sounds", "Audio", "Sounds", "Sound effects");
        put("audio_extract", "Extract audio", "Audio");
        put("volume", "Volume");
        put("adjust", "Adjust");
        put("effects_blur", "Effects", "Video effects", "Blur");
        put("overlay_add", "Overlay", "Add overlay");
        put("remove_bg", "Remove BG", "Remove background", "Auto cutout");
        put("mask_circle", "Mask", "Circle");
        put("keyframe_diamond", "Add keyframe", "Keyframe");
        put("export_open", "Export", "Export settings");
        put("export_start", "Export");
        put("1080p", "1080P", "1080p", "1080");
        put("fps", "30", "30fps", "30 fps", "60", "60fps");
        put("bitrate", "Higher", "Recommended", "Bitrate");
        put("codec", "H.264", "H264", "Codec");
    }

    private static void put(String key, String title, String... labels) {
        LABELS.put(key, labels);
        TITLES.put(key, title);
    }

    private LabelMap() {
    }

    public static String[] labelsFor(String key) {
        String[] l = LABELS.get(key);
        return l == null ? new String[0] : l;
    }

    public static String titleFor(String key) {
        String t = TITLES.get(key);
        return t == null ? key : t;
    }

    /** Keys that only open a panel; the choosing inside is his to do. */
    public static boolean isPanelOpener(String key) {
        return "text_add".equals(key) || "audio_sounds".equals(key) || "adjust".equals(key)
                || "export_open".equals(key) || "effects_blur".equals(key) || "overlay_add".equals(key);
    }
}
