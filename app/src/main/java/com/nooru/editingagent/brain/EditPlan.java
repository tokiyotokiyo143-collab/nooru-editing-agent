package com.nooru.editingagent.brain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/** A complete editing idea: what to do, in which order, with the numbers filled in. */
public final class EditPlan {
    public final int index;
    public final String title;
    public final String summary;
    public final List<EditStep> steps;
    public final int estimatedSeconds;
    public final EnumSet<Item> items;
    public final String signature;

    public EditPlan(int index, String title, String summary, List<EditStep> steps, int estimatedSeconds) {
        this.index = index;
        this.title = title;
        this.summary = summary;
        this.steps = Collections.unmodifiableList(new ArrayList<>(steps));
        this.estimatedSeconds = estimatedSeconds;
        EnumSet<Item> set = EnumSet.noneOf(Item.class);
        StringBuilder sig = new StringBuilder();
        sig.append(title).append('#');
        for (EditStep s : steps) {
            set.add(s.item);
            sig.append(s.signature()).append(';');
        }
        this.items = set;
        this.signature = sig.toString();
    }

    public String renderForChat() {
        StringBuilder b = new StringBuilder();
        b.append("Idea ").append(index).append(": ").append(title).append('\n');
        b.append(summary).append('\n');
        b.append("Mothama sumara ").append(estimatedSeconds).append(" seconds\n\n");
        int n = 1;
        for (EditStep s : steps) {
            b.append(s.render(n++)).append('\n');
        }
        b.append("\nIdhu sari-nu sollunga (\"ok\"), naan CapCut-la pannu aarambikiren. Vera idea venumna \"another\" sollunga.");
        return b.toString();
    }

    public String renderForSpeech() {
        StringBuilder b = new StringBuilder();
        b.append("Idea ").append(index).append(". ").append(title).append(". ");
        b.append(summary).append(". ");
        int n = 1;
        for (EditStep s : steps) {
            b.append(n++).append(". ").append(s.spoken).append(". ");
        }
        b.append("Idhu sari-nu sollunga.");
        return b.toString();
    }

    public EditPlan withOnly(EnumSet<Item> keep) {
        List<EditStep> kept = new ArrayList<>();
        for (EditStep s : steps) {
            if (keep.contains(s.item)) {
                kept.add(s);
            }
        }
        if (kept.isEmpty()) {
            return this;
        }
        String t = title + " (sirukkam)";
        return new EditPlan(index, t, "Neenga sonna velai mattum: " + describe(keep), kept, estimatedSeconds);
    }

    public static String describe(EnumSet<Item> items) {
        StringBuilder b = new StringBuilder();
        for (Item i : items) {
            if (b.length() > 0) {
                b.append(", ");
            }
            b.append(i.tanglish);
        }
        return b.toString();
    }

    public String stepCountLine() {
        return String.format(Locale.US, "%d steps", steps.size());
    }
}
