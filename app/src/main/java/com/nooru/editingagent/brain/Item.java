package com.nooru.editingagent.brain;

/** One kind of editing work the app knows how to do, straight from the knowledge base. */
public enum Item {
    SETUP("Setup", "செட்டப்", "0"),
    TRIM("Trim and cut", "கட் பண்ணுவது", "1"),
    JCUT("J-cut / L-cut", "சவுண்ட் ஜாயின்", "2"),
    SPEED("Speed ramp", "ஸ்பீடு", "3"),
    TRANSITION("Transition", "டிரான்சிஷன்", "4"),
    TEXT("Text", "டெக்ஸ்ட்", "5"),
    CAPTIONS("Captions", "கேப்ஷன்", "5"),
    SFX("Sound effect", "சவுண்ட் எஃபெக்ட்", "6"),
    MUSIC("Background music", "பேக்ரவுண்ட் மியூசிக்", "7"),
    COLOUR("Colour and clarity", "கலர் தெளிவு", "8"),
    EXPORT("Export", "எக்ஸ்போர்ட்", "9"),
    KEYFRAME("Keyframe zoom", "ஜூம் கீஃப்ரேம்", "10"),
    BLUR_BG("Blurred background", "பின்னணி ப்ளர்", "10"),
    OVERLAY("Overlay photo", "ஓவர்லே போட்டோ", "10"),
    MAGNIFIER("Circle magnifier", "வட்ட ஜூம்", "10");

    public final String english;
    public final String tamil;
    public final String section;

    Item(String english, String tamil, String section) {
        this.english = english;
        this.tamil = tamil;
        this.section = section;
    }

    public String label() {
        return english + " / " + tamil;
    }
}
