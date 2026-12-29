package view;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * The music played in a loop from the welcome screen until the window is closed.
 * Without a sound card or a sound file, the game stays silent but works.
 */
public class BackgroundMusic {
    private final String path;
    private Clip clip;
    private boolean started;
    private boolean muted;

    public BackgroundMusic(String path) {
        this.path = path;
    }

    /**
     * Starts the music once. The file is large: it is loaded in the
     * background so that the window does not wait for it.
     */
    public synchronized void start() {
        if (started) {
            return;
        }
        started = true;
        Thread loader = new Thread(this::load, "music-loader");
        loader.setDaemon(true);
        loader.start();
    }

    public synchronized boolean isMuted() {
        return muted;
    }

    /**
     * Pauses the music, or resumes it where it was paused.
     */
    public synchronized void setMuted(boolean muted) {
        this.muted = muted;
        if (clip == null) {
            return;
        }
        if (muted) {
            clip.stop();
        } else {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    private void load() {
        try (InputStream in = BackgroundMusic.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                System.err.println("Son introuvable : " + path);
                return;
            }
            Clip loaded = AudioSystem.getClip();
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(in))) {
                loaded.open(audio);
            }
            ready(loaded);
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                 | IllegalArgumentException ex) {
            System.err.println("Son indisponible : " + ex.getMessage());
        }
    }

    private synchronized void ready(Clip loaded) {
        clip = loaded;
        setMuted(muted);
    }
}
