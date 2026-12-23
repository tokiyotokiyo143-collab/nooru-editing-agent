package com.nooru.editingagent.brain;

import java.util.Locale;

/** One instruction in a plan: what to do, in tap order, and whether the app can tap it itself. */
public final class EditStep {
    public final Item item;
    public final String title;
    public final String detail;
    public final String spoken;
    public final String actionKey;
    public final boolean guided;

    public EditStep(Item item, String title, String detail, String spoken, String actionKey, boolean guided) {
        this.item = item;
        this.title = title;
        this.detail = detail;
        this.spoken = spoken;
        this.actionKey = actionKey;
        this.guided = guided;
    }

    public String render(int number) {
        String mark = guided ? " (நீங்க செய்யணும்)" : "";
        return String.format(Locale.US, "%d. %s%s%n   %s", number, title, mark, detail);
    }

    public String signature() {
        return item.name() + "|" + title + "|" + detail;
    }
}
