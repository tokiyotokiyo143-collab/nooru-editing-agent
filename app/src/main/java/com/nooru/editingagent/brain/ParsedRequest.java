package com.nooru.editingagent.brain;

import java.util.EnumSet;

/** What the app understood from one message from him. */
public final class ParsedRequest {
    public final String raw;
    public final EnumSet<Item> items = EnumSet.noneOf(Item.class);
    public boolean approve;
    public boolean reject;
    public boolean keepOnly;
    public boolean tamil;
    public int targetSeconds;
    public boolean mentionsShop;

    public ParsedRequest(String raw) {
        this.raw = raw == null ? "" : raw;
    }

    public boolean understoodSomething() {
        return !items.isEmpty() || approve || reject || keepOnly || targetSeconds > 0;
    }

    /** A short line the app shows so he can see what it took from his message. */
    public String understoodLine() {
        StringBuilder b = new StringBuilder();
        if (!items.isEmpty()) {
            b.append("புரிஞ்சது: ").append(EditPlan.describe(items));
        }
        if (targetSeconds > 0) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append(targetSeconds).append(" செகண்ட்");
        }
        if (keepOnly) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append("இந்த ஐடியால இதெல்லாம் மட்டும்");
        }
        if (approve) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append("சரின்னு சொல்லிட்டீங்க");
        }
        if (reject) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append("வேற ஐடியா கேக்குறீங்க");
        }
        return b.toString();
    }
}
