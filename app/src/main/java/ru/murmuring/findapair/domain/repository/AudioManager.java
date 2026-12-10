package ru.murmuring.findapair.domain.repository;

import ru.murmuring.findapair.data.enums.NameSoundEnum;

public interface AudioManager {
    void initialize();
    boolean isMusicEnabled();
    boolean isSoundEnabled();
    void setMusicEnabled();
    void setSoundEnabled();
    void playSound(NameSoundEnum sound);
    void onScreenStarted();
    void onScreenStopped();
}
