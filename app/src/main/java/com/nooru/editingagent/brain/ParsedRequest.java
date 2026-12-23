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
            b.append("Purinchadhu: ").append(EditPlan.describe(items));
        }
        if (targetSeconds > 0) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append(targetSeconds).append(" seconds");
        }
        if (keepOnly) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append("Indha idea-la idhu mattum");
        }
        if (approve) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append("sari-nu solliteenga");
        }
        if (reject) {
            if (b.length() > 0) {
                b.append(" · ");
            }
            b.append("vera idea kekkureenga");
        }
        return b.toString();
    }
}
