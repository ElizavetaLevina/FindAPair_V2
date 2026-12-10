package ru.murmuring.findapair.domain.repository;

public interface GameProgressRepository {
    int getLaunchLevel();
    void setLaunchLevel(int value);
    int getMaxReachedLevel();
    int getScore();
    void saveVictory(int launchLevel, int unlockedLevel, int earnedScore);
}
