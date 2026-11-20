package entity;

/**
 * Frame-index animation driven by elapsed seconds, not tick counts.
 *
 * Frames are plain ints (the existing 1..4 sprite numbering), so draw code can
 * keep using {@code spriteNum}. Call {@link #update(double)} with the fixed
 * simulation step; the animation speed then stays correct even if the update
 * rate changes later (for example when moving to a variable-timestep port).
 */
public class Animation {
    private int[] frames;
    private boolean loop;
    private double frameDuration;
    private double elapsed;
    private int index;
    private boolean finished;

    public Animation(int[] frames, double fps, boolean loop) {
        play(frames, fps, loop);
    }

    public void play(int[] frames, double fps, boolean loop) {
        if (frames == null || frames.length == 0) {
            throw new IllegalArgumentException("animation needs at least one frame");
        }
        this.frames = frames;
        this.loop = loop;
        this.frameDuration = 1.0 / Math.max(0.001, fps);
        this.elapsed = 0;
        this.index = 0;
        this.finished = false;
    }

    public void update(double deltaSeconds) {
        if (finished || frames.length < 2 || deltaSeconds <= 0) {
            return;
        }
        elapsed += deltaSeconds;
        while (elapsed >= frameDuration) {
            elapsed -= frameDuration;
            index++;
            if (index >= frames.length) {
                if (loop) {
                    index = 0;
                } else {
                    index = frames.length - 1;
                    finished = true;
                    break;
                }
            }
        }
    }

    public int frame() {
        return frames[index];
    }

    public boolean isFinished() {
        return finished;
    }

    public int getIndex() {
        return index;
    }

    public void reset() {
        elapsed = 0;
        index = 0;
        finished = false;
    }
}
