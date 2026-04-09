package gg.game.findacouple.domain.repository;

public interface MusicManager extends AudioSettings {
    void bindService();
    void unbindService();
    void pauseMusic();
    void resumeMusic();
}
