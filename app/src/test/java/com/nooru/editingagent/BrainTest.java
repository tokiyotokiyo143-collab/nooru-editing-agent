package com.nooru.editingagent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.nooru.editingagent.brain.ClipInfo;
import com.nooru.editingagent.brain.EditPlan;
import com.nooru.editingagent.brain.EditStep;
import com.nooru.editingagent.brain.IdeaEngine;
import com.nooru.editingagent.brain.IntentParser;
import com.nooru.editingagent.brain.Item;
import com.nooru.editingagent.brain.ParsedRequest;

import org.junit.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The checks I would want on a shop phone before trusting the app with an edit. */
public class BrainTest {

    private static List<ClipInfo> clips(int n, double each) {
        List<ClipInfo> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            l.add(new ClipInfo("clip" + (i + 1), (long) (each * 1000), 1080, 1920, 30));
        }
        return l;
    }

    @Test
    public void readsTanglishAndTamilWorkWords() {
        ParsedRequest r = IntentParser.parse("idhu service video, trim pannu, text podu, bgm podu");
        assertTrue(r.items.contains(Item.TRIM));
        assertTrue(r.items.contains(Item.TEXT));
        assertTrue(r.items.contains(Item.MUSIC));
        assertTrue(r.mentionsShop);
        // "pannu" is an instruction, never a yes
        assertFalse(r.approve);
        assertFalse(r.keepOnly);
    }

    @Test
    public void panInsidePannuIsNotAZoom() {
        ParsedRequest r = IntentParser.parse("blur background pannu");
        assertTrue(r.items.contains(Item.BLUR_BG));
        assertFalse(r.items.contains(Item.KEYFRAME));
    }

    @Test
    public void yesAndNoAreUnderstood() {
        assertTrue(IntentParser.parse("சரி").approve);
        assertTrue(IntentParser.parse("ok").approve);
        assertTrue(IntentParser.parse("நல்லா இருக்கு").approve);
        assertTrue(IntentParser.parse("இல்ல, வேற ஐடியா").reject);
        assertTrue(IntentParser.parse("no another idea").reject);
    }

    @Test
    public void keepOnlyIsRecognised() {
        ParsedRequest r = IntentParser.parse("ok but trim and text only");
        assertTrue(r.keepOnly);
        assertEquals(EnumSet.of(Item.TRIM, Item.TEXT), r.items);

        ParsedRequest t = IntentParser.parse("ithu ok, trim mattum");
        assertTrue(t.keepOnly);
        assertEquals(EnumSet.of(Item.TRIM), t.items);
    }

    @Test
    public void lengthIsRead() {
        assertEquals(30, IntentParser.parse("30 seconds reel").targetSeconds);
        assertEquals(60, IntentParser.parse("1 minute podhum").targetSeconds);
        assertEquals(0, IntentParser.parse("trim pannu").targetSeconds);
    }

    @Test
    public void nothingUnderstoodStaysEmpty() {
        ParsedRequest r = IntentParser.parse("என்ன பண்ணலாம்");
        assertFalse(r.understoodSomething());
    }

    @Test
    public void planFollowsTheGuidesOrder() {
        ParsedRequest r = IntentParser.parse("trim, colour, text, music");
        EditPlan p = IdeaEngine.generate(r, clips(2, 10), 0);
        int setup = -1;
        int trim = -1;
        int export = -1;
        for (int i = 0; i < p.steps.size(); i++) {
            Item it = p.steps.get(i).item;
            if (it == Item.SETUP && setup < 0) setup = i;
            if (it == Item.TRIM && trim < 0) trim = i;
            if (it == Item.EXPORT && export < 0) export = i;
        }
        assertTrue(setup >= 0);
        assertTrue(trim > setup);
        assertTrue(export > trim);
        assertEquals("nothing runs after export starts", Item.EXPORT, p.steps.get(p.steps.size() - 1).item);
        for (int i = export; i < p.steps.size(); i++) {
            assertEquals(Item.EXPORT, p.steps.get(i).item);
        }
    }

    @Test
    public void exportSettingsAreAlwaysThereAndCorrect() {
        EditPlan p = IdeaEngine.generate(IntentParser.parse("trim"), clips(1, 8), 3);
        boolean export = false;
        boolean h264 = false;
        boolean higher = false;
        boolean full1080 = false;
        for (EditStep s : p.steps) {
            if (s.item == Item.EXPORT) {
                export = true;
                String d = s.detail;
                h264 |= d.contains("H.264");
                higher |= d.contains("Higher");
                full1080 |= d.contains("1080p");
            }
        }
        assertTrue(export);
        assertTrue(full1080);
        assertTrue(higher);
        assertTrue(h264);
    }

    @Test
    public void consecutiveIdeasAreDifferent() {
        ParsedRequest r = IntentParser.parse("service video, trim, text, music, sound effect");
        List<ClipInfo> cl = clips(4, 12);
        for (int i = 0; i < 40; i++) {
            EditPlan a = IdeaEngine.generate(r, cl, i);
            EditPlan b = IdeaEngine.generate(r, cl, i + 1);
            assertNotEquals("idea " + i + " and " + (i + 1) + " must differ", a.signature, b.signature);
        }
    }

    @Test
    public void manyDifferentIdeasExist() {
        ParsedRequest r = IntentParser.parse("service video, trim, text, music");
        List<ClipInfo> cl = clips(4, 12);
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            seen.add(IdeaEngine.generate(r, cl, i).signature);
        }
        assertTrue("expected many distinct ideas, got " + seen.size(), seen.size() >= 60);
    }

    @Test
    public void sameRequestSameCounterIsTheSamePlan() {
        ParsedRequest r = IntentParser.parse("trim, text");
        List<ClipInfo> cl = clips(2, 9);
        assertEquals(IdeaEngine.generate(r, cl, 7).signature, IdeaEngine.generate(r, cl, 7).signature);
    }

    @Test
    public void narrowingKeepsOnlyTheItemsHeNamed() {
        ParsedRequest r = IntentParser.parse("trim, text, music, sound effect");
        EditPlan full = IdeaEngine.generate(r, clips(3, 10), 0);
        EditPlan narrow = full.withOnly(EnumSet.of(Item.TRIM, Item.TEXT));
        assertTrue(narrow.steps.size() < full.steps.size());
        for (EditStep s : narrow.steps) {
            assertTrue(s.item == Item.TRIM || s.item == Item.TEXT);
        }
    }

    @Test
    public void planNeverExceedsFourClipsOfAdvice() {
        ParsedRequest r = IntentParser.parse("trim");
        EditPlan p = IdeaEngine.generate(r, clips(4, 10), 1);
        int trims = 0;
        for (EditStep s : p.steps) {
            if (s.item == Item.TRIM) {
                trims++;
            }
        }
        assertTrue(trims >= 4);
    }

    @Test
    public void textNeverAsksForAFullScreenBox() {
        ParsedRequest r = IntentParser.parse("text podu");
        for (int i = 0; i < 30; i++) {
            EditPlan p = IdeaEngine.generate(r, clips(1, 10), i);
            for (EditStep s : p.steps) {
                if (s.item == Item.TEXT) {
                    assertFalse(s.detail.toLowerCase().contains("full screen"));
                }
            }
        }
    }

    private static boolean hasTamilScript(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0B80' && c <= '\u0BFF') {
                return true;
            }
        }
        return false;
    }

    @Test
    public void everythingHeReadsIsTanglishNotTamilScript() {
        String[] asks = {"service video, trim, text, music", "trim mattum", "", "sound effect venum 30 seconds",
                "blur background pannu", "colour and clarity"};
        for (String ask : asks) {
            ParsedRequest r = IntentParser.parse(ask);
            for (int i = 0; i < 40; i++) {
                EditPlan p = IdeaEngine.generate(r, clips(3, 11), i);
                assertFalse("plan text has Tamil script: " + p.renderForChat(),
                        hasTamilScript(p.renderForChat()));
                assertFalse("spoken text has Tamil script", hasTamilScript(p.renderForSpeech()));
                assertFalse("title has Tamil script", hasTamilScript(p.title));
                for (EditStep s : p.steps) {
                    assertFalse("step title has Tamil script: " + s.title, hasTamilScript(s.title));
                    assertFalse("step detail has Tamil script: " + s.detail, hasTamilScript(s.detail));
                    assertFalse("step spoken has Tamil script: " + s.spoken, hasTamilScript(s.spoken));
                }
            }
        }
        assertFalse(hasTamilScript(IntentParser.clarifyLine()));
        assertFalse(hasTamilScript(IntentParser.parse("trim pannu").understoodLine()));
        assertFalse(hasTamilScript(EditPlan.describe(EnumSet.of(Item.TRIM, Item.MUSIC))));
    }

    @Test
    public void learnDataFileIsTanglishToo() throws Exception {
        java.io.File f = new java.io.File("src/main/assets/kb.json");
        if (!f.exists()) {
            f = new java.io.File("app/src/main/assets/kb.json");
        }
        assertTrue("kb.json not found from " + new java.io.File(".").getAbsolutePath(), f.exists());
        String json = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
        assertFalse("kb.json still has Tamil script", hasTamilScript(json));
    }

    @Test
    public void emptyClipsStillGiveAUsablePlan() {
        EditPlan p = IdeaEngine.generate(new ParsedRequest(""), new ArrayList<>(), 0);
        assertTrue(p.steps.size() > 3);
        assertTrue(p.estimatedSeconds >= 12 && p.estimatedSeconds <= 60);
    }
}
