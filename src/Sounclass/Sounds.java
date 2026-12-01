package Sounclass;

import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Clip-backed audio with reuse.
 *
 * The old version opened a brand new {@link Clip} for every sound effect and
 * never closed it, so the mixer ran out of lines after a few minutes of play
 * and the game appeared to freeze. Clips are now opened once and reused.
 *
 * Music instances ({@code cacheAll == false}) keep a single track resident;
 * sound-effect instances cache every effect so different effects can overlap.
 */
public class Sounds {
    private static final int SLOT_COUNT = 34;

    // Named short sound-effect slots (never overlap with long BGM tracks 0..7, 16..19)
    public static final int SFX_SELECT = 8;
    public static final int SFX_SPEECH = 10;
    public static final int SFX_IMPACT = 11;
    public static final int SFX_DAMAGE = 12;
    public static final int SFX_COIN = 13;
    public static final int SFX_FANFARE = 14;
    public static final int SFX_HIT_SWING = 20;
    public static final int SFX_ACTION_POP = 21;
    public static final int SFX_LEVEL_UP = 22;
    public static final int SFX_BOMB_FUSE = 23;
    public static final int SFX_BOMB_EXPLODE = 24;
    public static final int SFX_RING_CHIME = 25;
    public static final int SFX_ANIMAL_CHICK = 26;
    public static final int SFX_ANIMAL_COW = 27;
    public static final int SFX_PET_HAPPY = 28;
    public static final int SFX_STARDROP = 29;
    public static final int SFX_CROW_CAW = 30;
    public static final int SFX_CRAB_POT = 31;

    /** Returns true if slot holds a full-length background music track (must never play on the SE channel). */
    public static boolean isMusicSlot(int slot) {
        return (slot >= 0 && slot <= 7) || (slot >= 16 && slot <= 19);
    }

    Clip clip;
    URL soundURL[] = new URL[SLOT_COUNT];
    FloatControl fc;
    public int volumeScale = 3;
    float volume;
    private int pauseFramePosition = 0;
    private boolean isPaused = false;

    private final Clip[] cache = new Clip[SLOT_COUNT];
    private final boolean cacheAll;
    private volatile int generation = 0;

    public Sounds() {
        this(true);
    }

    public Sounds(boolean cacheAll) {
        this.cacheAll = cacheAll;

        //intro sounds
        soundURL[0] = getClass().getResource("/Sound/Zelda.wav"); //main map

        //map ost
        soundURL[1] = getClass().getResource("/Sound/Hometown.wav"); //main map
        soundURL[2] = getClass().getResource("/Sound/secondmap.wav"); // second map
        soundURL[3] = getClass().getResource("/Sound/Forest.wav"); // forest map
        soundURL[4] = getClass().getResource("/Sound/winter.wav"); // winter map
        soundURL[5] = getClass().getResource("/Sound/cave-bg music.wav"); //cave map
        soundURL[6] = getClass().getResource("/Sound/Bridge.wav"); // bridge map
        soundURL[7] = getClass().getResource("/Sound/Desert.wav"); // desert map

        // for navigation
        soundURL[8] = getClass().getResource("/Sound/Select.wav"); // navigate
        soundURL[9] = getClass().getResource("/Sound/Select.wav"); // enter

        soundURL[10] = getClass().getResource("/Sound/rpg-text-speech-sound-131477.wav"); // speech
        soundURL[11] = getClass().getResource("/Sound/chipwall.wav");
        soundURL[12] = getClass().getResource("/Sound/receivedamage.wav");
        soundURL[13] = getClass().getResource("/Sound/coin.wav");
        soundURL[14] = getClass().getResource("/Sound/07 - Obtained a Key Item!.wav");

        //Forest
        soundURL[15] = getClass().getResource("/Sound/07 - Obtained a Key Item!.wav");

        //Battle Sound effects
        soundURL[16] = getClass().getResource("/Sound/Battle Theme.wav");

        soundURL[17] = getClass().getResource("/Sound/Boss Winter.wav"); //winter
        soundURL[18] = getClass().getResource("/Sound/Forest Boss.wav"); //forest
        soundURL[19] = getClass().getResource("/Sound/Cave Boss.wav"); //cave

        // Short combat / tool / gathering / bomb / ring sound effects
        soundURL[SFX_HIT_SWING] = getClass().getResource("/Sound/hitmonster.wav");
        soundURL[SFX_ACTION_POP] = getClass().getResource("/Sound/140.wav");
        soundURL[SFX_LEVEL_UP] = getClass().getResource("/Sound/11 - Level Up!.wav");
        soundURL[SFX_BOMB_FUSE] = getClass().getResource("/Sound/bomb_fuse.wav");
        soundURL[SFX_BOMB_EXPLODE] = getClass().getResource("/Sound/bomb_explode.wav");
        soundURL[SFX_RING_CHIME] = getClass().getResource("/Sound/ring_equip.wav");
        soundURL[SFX_ANIMAL_CHICK] = getClass().getResource("/Sound/animal_chick.wav");
        soundURL[SFX_ANIMAL_COW] = getClass().getResource("/Sound/animal_cow.wav");
        soundURL[SFX_PET_HAPPY] = getClass().getResource("/Sound/pet_happy.wav");
        soundURL[SFX_STARDROP] = getClass().getResource("/Sound/stardrop_fanfare.wav");
        soundURL[SFX_CROW_CAW] = getClass().getResource("/Sound/crow_caw.wav");
        soundURL[SFX_CRAB_POT] = getClass().getResource("/Sound/crab_pot.wav");
    }

    public synchronized void setFile(int i) {
        generation++;
        isPaused = false;
        pauseFramePosition = 0;

        if (i < 0 || i >= soundURL.length || soundURL[i] == null) {
            System.err.println("[Sounds] missing sound slot " + i);
            clip = null;
            fc = null;
            return;
        }

        try {
            if (!cacheAll) {
                // Music: keep only the requested track open.
                for (int slot = 0; slot < cache.length; slot++) {
                    if (slot != i && cache[slot] != null) {
                        closeQuietly(cache[slot]);
                        cache[slot] = null;
                    }
                }
            }

            Clip target = cache[i];
            if (target == null || !target.isOpen()) {
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i])) {
                    target = AudioSystem.getClip();
                    target.open(ais);
                }
                cache[i] = target;
            } else {
                target.stop();
                target.setFramePosition(0);
            }

            clip = target;
            fc = gainControl(target);
            checkVolume();
        } catch (Exception e) {
            System.err.println("[Sounds] cannot load slot " + i + ": " + e);
            clip = null;
            fc = null;
        }
    }

    public synchronized void play() {
        if (clip == null) {
            return;
        }
        try {
            if (clip.isRunning()) {
                clip.stop();
                clip.setFramePosition(0);
            }
            clip.start();
        } catch (Exception e) {
            System.err.println("[Sounds] play failed: " + e);
        }
    }

    public synchronized void loop() {
        if (clip == null) {
            return;
        }
        try {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            System.err.println("[Sounds] loop failed: " + e);
        }
    }

    public synchronized void stop() {
        generation++;
        if (clip != null) {
            try {
                clip.stop();
                clip.setFramePosition(0);
            } catch (Exception ignored) {
                // A closed clip simply has nothing to stop.
            }
        }
        if (!cacheAll) {
            for (int slot = 0; slot < cache.length; slot++) {
                if (cache[slot] != null && cache[slot] != clip) {
                    closeQuietly(cache[slot]);
                    cache[slot] = null;
                }
            }
        }
        isPaused = false;
    }

    public void checkVolume() {
        FloatControl control = fc;
        if (control == null) {
            return;
        }
        switch (volumeScale) {
            case 0:
                volume = -80f;
                break;
            case 1:
                volume = -20f;
                break;
            case 2:
                volume = -12f;
                break;
            case 3:
                volume = -5f;
                break;
            case 4:
                volume = 1f;
                break;
            case 5:
                volume = 6f;
                break;
            default:
                volume = -5f;
                break;
        }

        try {
            float min = control.getMinimum();
            float max = control.getMaximum();
            control.setValue(Math.max(min, Math.min(max, volume)));
        } catch (Exception e) {
            System.err.println("[Sounds] volume control failed: " + e);
        }
    }

    public synchronized void fadeOutAndStop(int durationMillis) {
        final int myGeneration = ++generation;
        final Clip target = clip;
        if (target == null || durationMillis <= 0) {
            stop();
            return;
        }

        new Thread(() -> {
            try {
                FloatControl gainControl = gainControl(target);
                if (gainControl == null) {
                    return;
                }

                float initialVolume = gainControl.getValue();
                float targetVolume = gainControl.getMinimum();
                int fadeSteps = 50;
                long sleepTime = Math.max(1L, durationMillis / fadeSteps);

                for (int i = 0; i <= fadeSteps; i++) {
                    if (myGeneration != generation) {
                        return; // A new track started while fading.
                    }
                    float progress = (float) i / fadeSteps;
                    float easedProgress = progress * progress;
                    float newVolume = initialVolume + (targetVolume - initialVolume) * easedProgress;
                    gainControl.setValue(Math.max(gainControl.getMinimum(),
                            Math.min(gainControl.getMaximum(), newVolume)));
                    Thread.sleep(sleepTime);
                }

                if (myGeneration == generation) {
                    target.stop();
                    target.setFramePosition(0);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("[Sounds] fade failed: " + e);
            }
        }, "audio-fade").start();
    }

    public synchronized void pause() {
        if (clip != null && clip.isRunning()) {
            pauseFramePosition = clip.getFramePosition();
            clip.stop();
            isPaused = true;
        }
    }

    public synchronized void resume() {
        if (clip != null && isPaused) {
            try {
                clip.setFramePosition(pauseFramePosition);
                clip.start();
            } catch (Exception e) {
                System.err.println("[Sounds] resume failed: " + e);
            }
            isPaused = false;
        }
    }

    private static FloatControl gainControl(Clip target) {
        if (target == null) {
            return null;
        }
        try {
            if (target.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                return (FloatControl) target.getControl(FloatControl.Type.MASTER_GAIN);
            }
        } catch (Exception ignored) {
            // Fall through to no volume control.
        }
        return null;
    }

    private static void closeQuietly(Clip target) {
        try {
            target.stop();
            target.close();
        } catch (Exception ignored) {
            // Already closed.
        }
    }
}
