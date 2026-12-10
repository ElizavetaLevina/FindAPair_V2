package ru.murmuring.findapair.data.repository;

import ru.murmuring.findapair.data.enums.NameSoundEnum;
import ru.murmuring.findapair.domain.logic.MusicLogic;
import ru.murmuring.findapair.domain.logic.SoundLogic;
import ru.murmuring.findapair.domain.repository.AudioManager;
import ru.murmuring.findapair.domain.repository.MusicManager;
import ru.murmuring.findapair.domain.repository.SoundManager;

public class AudioManagerImpl implements AudioManager {
    private final MusicManager musicManager;
    private final SoundManager soundManager;
    private final MusicLogic musicLogic;
    private final SoundLogic soundLogic;
    private int startedScreens;

    public AudioManagerImpl(
            MusicManager musicManager,
            SoundManager soundManager,
            MusicLogic musicLogic,
            SoundLogic soundLogic
    ) {
        this.musicManager = musicManager;
        this.soundManager = soundManager;
        this.musicLogic = musicLogic;
        this.soundLogic = soundLogic;
    }

    @Override
    public void initialize() {
        musicManager.setEnabled(musicLogic.getMusic());
        soundManager.setEnabled(soundLogic.getSound());
    }

    @Override
    public boolean isMusicEnabled() {
        return musicManager.isEnabled();
    }

    @Override
    public boolean isSoundEnabled() {
        return soundManager.isEnabled();
    }

    @Override
    public void setMusicEnabled() {
        boolean enabled = !isMusicEnabled();
        musicManager.setEnabled(enabled);
        updateMusicPlayback();
        playSound(NameSoundEnum.BUTTON);
        musicLogic.setMusic(enabled);
    }

    @Override
    public void setSoundEnabled() {
        boolean enabled = !isSoundEnabled();
        soundManager.setEnabled(enabled);
        updateSoundPool();
        playSound(NameSoundEnum.BUTTON);
        soundLogic.setSound(enabled);
    }

    @Override
    public void playSound(NameSoundEnum sound) {
        if (startedScreens > 0) soundManager.playSoundIfEnabled(sound);
    }

    @Override
    public void onScreenStarted() {
        startedScreens++;
        if (startedScreens == 1) {
            updateMusicPlayback();
            updateSoundPool();
        }
    }

    @Override
    public void onScreenStopped() {
        startedScreens--;
        if (startedScreens == 0) {
            musicManager.pauseMusic();
            soundManager.release();
        }
    }

    private void updateMusicPlayback() {
        if (startedScreens > 0 && isMusicEnabled()) musicManager.resumeMusic();
        else musicManager.pauseMusic();
    }

    private void updateSoundPool() {
        if (startedScreens > 0 && isSoundEnabled()) soundManager.loadSounds();
        else soundManager.release();
    }
}
