package gg.game.findacouple.domain.repository;

public interface GameProgressRepository {
    int getLaunchLevel();
    void setLaunchLevel(int value);
    int getMaxReachedLevel();
    void setMaxReachedLevel(int value);
    int getScore();
    void setScore(int value);
}
