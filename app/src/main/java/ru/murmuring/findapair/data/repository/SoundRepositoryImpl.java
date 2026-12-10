package ru.murmuring.findapair.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import dagger.hilt.android.qualifiers.ApplicationContext;
import ru.murmuring.findapair.data.enums.SaveEnum;
import ru.murmuring.findapair.domain.repository.AudioPreferencesRepository;
import ru.murmuring.findapair.domain.utils.Constants;

/**
 * Репозиторий для управления настройками звуковых эффектов
 */
public class SoundRepositoryImpl implements AudioPreferencesRepository {
    private final SharedPreferences sharedPreferences;

    public SoundRepositoryImpl(@ApplicationContext Context context) {
        this.sharedPreferences = context.getSharedPreferences(Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Сохраняет состояние звуковых эффектов (включены/выключены)
     * @param value состояние звуковых эффектов
     */
    @Override
    public void set(boolean value) {
        sharedPreferences.edit().putBoolean(SaveEnum.SOUND_EFFECT.getKey(), value).apply();
    }

    /**
     * Возвращает состояние звуковых эффектов
     * @return состояние звуковых эффектов
     */
    @Override
    public boolean get() {
        return sharedPreferences.getBoolean(SaveEnum.SOUND_EFFECT.getKey(), true);
    }

    /**
     * Удаляет настройку звуковых эффектов из файла сохранения
     * Используется при ошибке чтения
     */
    @Override
    public void remove() {
        sharedPreferences.edit().remove(SaveEnum.SOUND_EFFECT.getKey()).apply();
    }
}
