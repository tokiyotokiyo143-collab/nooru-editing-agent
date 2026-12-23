package com.nooru.editingagent.brain;

/** What the app knows about one clip he picked. No file bytes, only facts read on the phone. */
public final class ClipInfo {
    public final String displayName;
    public final long durationMs;
    public final int width;
    public final int height;
    public final int fps;

    public ClipInfo(String displayName, long durationMs, int width, int height, int fps) {
        this.displayName = displayName;
        this.durationMs = Math.max(0, durationMs);
        this.width = width;
        this.height = height;
        this.fps = fps;
    }

    public double seconds() {
        return durationMs / 1000.0;
    }

    public boolean isPortrait() {
        return height >= width && height > 0;
    }

    public boolean isHighFrameRate() {
        return fps >= 50;
    }

    public static ClipInfo unknown(String name) {
        return new ClipInfo(name, 0, 0, 0, 0);
    }
}
