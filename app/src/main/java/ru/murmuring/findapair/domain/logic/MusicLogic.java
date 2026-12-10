package ru.murmuring.findapair.domain.logic;

import android.util.Log;

import java.util.Objects;

import ru.murmuring.findapair.di.MusicPrefs;
import ru.murmuring.findapair.domain.repository.AudioPreferencesRepository;
import ru.murmuring.findapair.domain.utils.Constants;
import jakarta.inject.Inject;

public class MusicLogic {
    private final AudioPreferencesRepository audioRepository;

    @Inject
    public MusicLogic(@MusicPrefs AudioPreferencesRepository audioRepository) {
        this.audioRepository = audioRepository;
    }

    /**
     * Сохраняет состояние музыки (включена/выключена)
     */
    public void setMusic(boolean value) {
        audioRepository.set(value);
    }

    /**
     * Возвращает текущее состояние музыки
     * В случае ошибки чтения удаляет некорректные данные и возвращает значение по умолчанию
     */
    public boolean getMusic() {
        try {
            audioRepository.get();
        } catch (Exception ex) {
            Log.e(Constants.TAG, Objects.requireNonNull(ex.getMessage()));
            remove();
        }
        return audioRepository.get();
    }

    /**
     * Удаляет сохраненные настройки музыки (сбрасывает к значению по умолчанию)
     */
    private void remove() {
        audioRepository.remove();
    }
}
