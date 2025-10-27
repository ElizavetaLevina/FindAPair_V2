package gg.game.findacouple.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import dagger.hilt.android.qualifiers.ApplicationContext;
import gg.game.findacouple.data.enums.SaveEnum;
import gg.game.findacouple.domain.repository.GameProgressRepository;
import gg.game.findacouple.domain.utils.Constants;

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
     * Сохраняет номер максимально достигнутого уровня
     * @param value номер уровня
     */
    @Override
    public void setMaxReachedLevel(int value) {
        save.edit().putInt(SaveEnum.LEVEL.getKey(),value).apply();
    }

    /**
     * Возвращает счёт игрока
     * @return счёт
     */
    @Override
    public int getScore() {
        return save.getInt(SaveEnum.TOTAL_SCORE.getKey(), 0);
    }

    /**
     * Сохраняет счёт игрока
     * @param value счёт
     */
    @Override
    public void setScore(int value) {
        save.edit().putInt(SaveEnum.TOTAL_SCORE.getKey(), value).apply();
    }
}
