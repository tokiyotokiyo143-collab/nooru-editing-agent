# Nooru Editing Agent (நூறு)

His own Android app for CapCut editing. Chat in, editing plan out, then the app drives CapCut's buttons
one step at a time while he watches. Built from the free CapCut knowledge base; the paid course's modules
are listed in the app's Learn section and fill in as their steps arrive.

## What it is

- Native Android, Java, **no third-party libraries at all** (platform widgets only). No network code in the
  app: the only network user is the phone's own speech recogniser, for his voice. Videos never leave the phone.
- Chat screen: text, voice input (Tamil first, English fallback), spoken replies (Tamil TTS when the phone
  has it), a `+` button for clips (max 4), photo and camera.
- **Brain** (`app/src/main/java/com/nooru/editingagent/brain/`): rules only, no model. His message is parsed
  against a Tamil / Tanglish / English vocabulary, then an ordered plan is built from the knowledge base
  with real numbers. `IdeaEngine` varies pacing, text place, text animation, colour, sound, music style,
  captions and zoom: 2916 combinations before anything repeats, so "another idea" keeps giving new ones.
- **CapCut driver** (`capcut/`): an accessibility service that taps only controls it can see, highlights each
  one for a moment before tapping, re-reads the screen after every tap, and stops with a plain message
  instead of tapping something it has not identified. Missing label -> "teach me this button": he taps it
  once and the app remembers the label for his build.
- **Export**: the app opens the export panel and reads it back (1080p / fps / bitrate / H.264) and says what
  it actually sees.
- **Instinct bridge**: no API exists, so the share sheet does it both ways. "Instinct-க்கு" shares the brief
  with the clips; sharing Instinct's reply into the app feeds it back in as a message.
- **Learn**: `assets/kb.json` holds the course modules and lessons. Lessons that carry steps open them; the
  rest say plainly that their steps are still to come. Adding course content is a data change, not a code change.

## What it cannot do

- Real Google sign-in needs an OAuth client registered for this package and signing key in a Google Cloud
  project. Today the app shows the phone's Google accounts and stores the pick locally.
- It cannot think like a teacher. Outside its vocabulary it asks instead of guessing.
- It cannot call Instinct: the share sheet is two taps each way.
- The driver cannot know every CapCut build's labels in advance; the first run needs one short calibration.
- Gestures (dragging trim handles, pinching to zoom, dragging a speed curve) are his to do: the app points
  at them and waits for "முடிஞ்சது".

## Build

GitHub Actions builds a signed release APK on every push to `main` and attaches it to the `latest` release.
Signing key lives in repo secrets, never in the repo. `gradle :app:testDebugUnitTest` runs the brain tests.
