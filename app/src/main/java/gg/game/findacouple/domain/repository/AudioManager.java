package gg.game.findacouple.domain.repository;

import gg.game.findacouple.data.enums.NameSoundEnum;

public interface AudioManager {
    void initialize();
    boolean isMusicEnabled();
    boolean isSoundEnabled();
    int getMusicResId();
    int getSoundResId();
    void setMusicEnabled();
    void setSoundEnabled();
    void playSound(NameSoundEnum sound);
    void pauseMusic();
    void resumeMusic();
    void unbindService();
    void release();
}
