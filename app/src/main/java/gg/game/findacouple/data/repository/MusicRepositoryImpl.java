package gg.game.findacouple.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import dagger.hilt.android.qualifiers.ApplicationContext;
import gg.game.findacouple.data.enums.SaveEnum;
import gg.game.findacouple.domain.repository.AudioPreferencesRepository;
import gg.game.findacouple.domain.utils.Constants;

/**
 * Репозиторий для управления настройками музыки
 */
public class MusicRepositoryImpl implements AudioPreferencesRepository {
    public SharedPreferences sharedPreferences;
    public MusicRepositoryImpl(@ApplicationContext Context context) {
        this.sharedPreferences = context.getSharedPreferences(Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Сохраняет состояние музыки (включена/выключена)
     * @param value состояние музыки
     */
    @Override
    public void set(boolean value) {
        sharedPreferences.edit().putBoolean(SaveEnum.MUSIC.getKey(), value).apply();
    }

    /**
     * Возвращает состояние музыки
     * @return состояние музыки
     */
    @Override
    public boolean get() {
        return sharedPreferences.getBoolean(SaveEnum.MUSIC.getKey(), true);
    }

    /**
     * Удаляет настройку музыки из файла сохранения
     * Используется при ошибке чтения
     */
    @Override
    public void remove() {
        sharedPreferences.edit().remove(SaveEnum.MUSIC.getKey()).apply();
    }
}