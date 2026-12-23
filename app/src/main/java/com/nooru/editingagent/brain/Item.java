package com.nooru.editingagent.brain;

/** One kind of editing work the app knows how to do, straight from the knowledge base. */
public enum Item {
    SETUP("Setup", "Setup", "0"),
    TRIM("Trim and cut", "Cut pandradhu", "1"),
    JCUT("J-cut / L-cut", "Sound join", "2"),
    SPEED("Speed ramp", "Speed", "3"),
    TRANSITION("Transition", "Transition", "4"),
    TEXT("Text", "Text", "5"),
    CAPTIONS("Captions", "Captions", "5"),
    SFX("Sound effect", "Sound effect", "6"),
    MUSIC("Background music", "Background music", "7"),
    COLOUR("Colour and clarity", "Colour clarity", "8"),
    EXPORT("Export", "Export", "9"),
    KEYFRAME("Keyframe zoom", "Zoom keyframe", "10"),
    BLUR_BG("Blurred background", "Background blur", "10"),
    OVERLAY("Overlay photo", "Overlay photo", "10"),
    MAGNIFIER("Circle magnifier", "Circle zoom", "10");

    public final String english;
    /** How he talks: Tamil in English letters, the way he types it. */
    public final String tanglish;
    /** Knowledge base section number, used to keep steps in the order the guide teaches. */
    public final String section;

    Item(String english, String tanglish, String section) {
        this.english = english;
        this.tanglish = tanglish;
        this.section = section;
    }

    public String label() {
        return english + " / " + tanglish;
    }
}
