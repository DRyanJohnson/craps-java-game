package view;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Loads and plays audio clips for die rolls and round outcomes.
 *
 * @author Dakota Johnson
 * @version Fall 2026
 */
public final class SoundPlayer
{

    /** Logger for reporting missing or invalid audio files. */
    private static final Logger LOGGER = Logger.getLogger(SoundPlayer.class.getName());

    /** Audio clip played when the dice are rolled. */
    private final Clip myRollClip;

    /** Audio clip played when the player wins a round. */
    private final Clip myWinClip;

    /** Audio clip played when the house wins a round. */
    private final Clip myLoseClip;

    /**
     * Constructs a SoundPlayer and preloads the game sound effects.
     */
    public SoundPlayer()
    {
        myRollClip = loadClip("sounds/roll.wav");
        myWinClip = loadClip("sounds/win.wav");
        myLoseClip = loadClip("sounds/lose.wav");
    }

    /**
     * Loads a WAV audio clip from the specified file path.
     *
     * @param theFilePath relative path to the sound file
     * @return the loaded Clip, or null if the file could not be loaded
     */
    private Clip loadClip(final String theFilePath)
    {
        Clip clip = null;
        final File soundFile = new File(theFilePath);
        if (soundFile.exists())
        {
            try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile))
            {
                clip = AudioSystem.getClip();
                clip.open(audioIn);
            }
            catch (final UnsupportedAudioFileException | IOException
                         | LineUnavailableException ex)
            {
                LOGGER.log(Level.FINE, "Could not load sound file", ex);
            }
        }
        return clip;
    }

    /**
     * Plays the die roll sound effect.
     */
    public void playRoll()
    {
        playClip(myRollClip);
    }

    /**
     * Plays the player win sound effect.
     */
    public void playWin()
    {
        playClip(myWinClip);
    }

    /**
     * Plays the house win sound effect.
     */
    public void playLose()
    {
        playClip(myLoseClip);
    }

    /**
     * Restarts and plays the given audio clip if it was loaded.
     *
     * @param theClip the audio clip to play
     */
    private void playClip(final Clip theClip)
    {
        if (theClip != null)
        {
            if (theClip.isRunning())
            {
                theClip.stop();
            }
            theClip.setFramePosition(0);
            theClip.start();
        }
    }
}