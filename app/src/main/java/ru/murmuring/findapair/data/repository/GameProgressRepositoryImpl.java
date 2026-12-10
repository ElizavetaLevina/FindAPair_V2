package ru.murmuring.findapair.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import dagger.hilt.android.qualifiers.ApplicationContext;
import ru.murmuring.findapair.data.enums.SaveEnum;
import ru.murmuring.findapair.domain.repository.GameProgressRepository;
import ru.murmuring.findapair.domain.utils.Constants;

public class GameProgressRepositoryImpl implements GameProgressRepository {
    private final SharedPreferences save;
    public GameProgressRepositoryImpl(@ApplicationContext Context context) {
        this.save = context.getSharedPreferences(Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Возвращает номер уровня для запуска
     * @return номер уровня
     */
    @Override
    public int getLaunchLevel() {
        return save.getInt(SaveEnum.LEVEL_OPEN.getKey(), 1);
    }

    /**
     * Сохраняет номер уровня для запуска
     * @param value номер уровня
     */
    @Override
    public void setLaunchLevel(int value) {
        save.edit().putInt(SaveEnum.LEVEL_OPEN.getKey(), value).apply();
    }

    /**
     * Возвращает номер максимально достигнутого уровня
     * @return номер уровня
     */
    @Override
    public int getMaxReachedLevel() {
        return save.getInt(SaveEnum.LEVEL.getKey(), 1);
    }

    /**
     * Возвращает счёт игрока
     * @return счёт
     */
    @Override
    public int getScore() {
        return save.getInt(SaveEnum.TOTAL_SCORE.getKey(), 0);
    }

    @Override
    public synchronized void saveVictory(int launchLevel, int unlockedLevel, int earnedScore) {
        save.edit()
                .putInt(SaveEnum.LEVEL_OPEN.getKey(), launchLevel)
                .putInt(SaveEnum.LEVEL.getKey(), Math.max(getMaxReachedLevel(), unlockedLevel))
                .putInt(SaveEnum.TOTAL_SCORE.getKey(), getScore() + earnedScore)
                .apply();
    }
}
