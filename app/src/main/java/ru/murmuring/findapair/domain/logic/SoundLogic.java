package ru.murmuring.findapair.domain.logic;

import android.util.Log;

import java.util.Objects;

import ru.murmuring.findapair.di.SoundPrefs;
import ru.murmuring.findapair.domain.repository.AudioPreferencesRepository;
import ru.murmuring.findapair.domain.utils.Constants;
import jakarta.inject.Inject;

public class SoundLogic {
    private final AudioPreferencesRepository audioRepository;

    @Inject
    public SoundLogic(@SoundPrefs AudioPreferencesRepository audioRepository) {
        this.audioRepository = audioRepository;
    }

    /**
     * Сохраняет состояние звуковых эффектов (включена/выключена)
     */
    public void setSound(boolean value) {
        audioRepository.set(value);
    }

    /**
     * Возвращает текущее состояние звуковых эффектов
     * В случае ошибки чтения удаляет некорректные данные и возвращает значение по умолчанию
     */
    public boolean getSound() {
        try {
            audioRepository.get();
        } catch (Exception ex) {
            Log.e(Constants.TAG, Objects.requireNonNull(ex.getMessage()));
            remove();
        }
        return audioRepository.get();
    }

    /**
     * Удаляет сохраненные настройки звуковых эффектов (сбрасывает к значению по умолчанию)
     */
    private void remove() {
        audioRepository.remove();
    }
}
