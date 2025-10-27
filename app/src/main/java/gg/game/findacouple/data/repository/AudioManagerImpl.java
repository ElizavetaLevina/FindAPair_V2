package gg.game.findacouple.data.repository;

import android.util.Log;

import gg.game.findacouple.data.enums.NameSoundEnum;
import gg.game.findacouple.domain.logic.MusicLogic;
import gg.game.findacouple.domain.logic.SoundLogic;
import gg.game.findacouple.domain.repository.AudioManager;
import gg.game.findacouple.domain.repository.MusicManager;
import gg.game.findacouple.domain.repository.SoundManager;
import gg.game.findacouple.domain.utils.Constants;

public class AudioManagerImpl implements AudioManager {
    private final MusicManager musicManager;
    private final SoundManager soundManager;
    private final MusicLogic musicLogic;
    private final SoundLogic soundLogic;

    /**
     * Флаг, отслеживающий было ли воспроизведение музыки до паузы
     */
    private boolean wasMusicPlaying = false;

    /**
     * Флаг инициализации с volatile для гарантии видимости изменений между потоками
     */
    private volatile boolean isInitialized = false;

    /**
     * Объект-блокировка для синхронизации для предотвращения одновременной инициализации в нескольких потоках
     */
    private final Object initLock = new Object();

    /**
     * Конструктор аудио менеджера
     * @param musicManager менеджер музыки
     * @param soundManager менеджер звуковых эффектов
     * @param musicLogic класс логики для музыки
     * @param soundLogic класс логики для звуковых эффектов
     */
    public AudioManagerImpl(
            MusicManager musicManager,
            SoundManager soundManager,
            MusicLogic musicLogic,
            SoundLogic soundLogic
    ) {
        this.musicManager = musicManager;
        this.soundManager = soundManager;
        this.musicLogic = musicLogic;
        this.soundLogic = soundLogic;
    }

    /**
     * Инициализация аудио менеджера:
     *  - Установка/сброс флага музыки
     *  - Установка/сброс флага звуковых эффектов
     *  - Запуск сервиса, если музыка включена
     *  @throws RuntimeException если инициализация аудио менеджера завершилась ошибкой
     *
     */
    @Override
    public void initialize() {
        if (isInitialized)
            return;

        synchronized (initLock) {
            if (isInitialized)
                return;
            try {
                this.musicManager.setEnabled(musicLogic.getMusic());
                this.soundManager.setEnabled(soundLogic.getSound());
                if (this.musicManager.isEnabled()) this.musicManager.bindService();
            } catch (Exception e) {
                Log.e(Constants.TAG, "Error during audio manager initialization", e);
                throw new RuntimeException("Audio manager init failed", e);
            }
            isInitialized = true;
        }
    }

    /**
     * Возвращает текущее состояние фоновой музыки
     */
    @Override
    public boolean isMusicEnabled() {
        return musicManager.isEnabled();
    }

    /**
     * Возвращает текущее состояние звуковых эффектов
     */
    @Override
    public boolean isSoundEnabled() {
        return soundManager.isEnabled();
    }

    /**
     * Возвращает ресурс фона для кнопки музыки
     */
    @Override
    public int getMusicResId() {
        return musicManager.getResId();
    }

    /**
     * Возвращает ресурс фона для кнопки звуковых эффектов
     */
    @Override
    public int getSoundResId() {
        return soundManager.getResId();
    }


    /**
     * Устанавливает состояние фоновой музыки (включено/выключено)
     * Логика работы:
     * 1. Если музыка была включена и была на паузе:
     * - возобновляет воспроизведение музыки
     * 2. Если музыка была выключена:
     * - инициализирует сервис музыки
     * - устанавливает флаг воспроизведения
     * 3. Если музыка была включена:
     * - ставит музыку на паузу
     * После выполнения сохраняет новое состояние в настройках
     */
    @Override
    public void setMusicEnabled() {
        boolean enabled = !isMusicEnabled();
        if (enabled && wasMusicPlaying) musicManager.resumeMusic();
        else if (enabled) {
            musicManager.bindService();
            wasMusicPlaying = true;
        } else {
            musicManager.pauseMusic();
            wasMusicPlaying = false;
        }

        musicManager.setEnabled(enabled);
        playSound(NameSoundEnum.BUTTON);
        musicLogic.setMusic(enabled);
    }

    /**
     * Устанавливает состояние звуковых эффектов (включено/выключено) и сохраняет новое состояние в настройках
     */
    @Override
    public void setSoundEnabled() {
        boolean enabled = !isSoundEnabled();
        soundManager.setEnabled(enabled);
        playSound(NameSoundEnum.BUTTON);
        soundLogic.setSound(enabled);
    }

    /** Воспроизводит звуковой эффект, если звуковые эффекты включены */
    @Override
    public void playSound(NameSoundEnum sound) {
        soundManager.playSoundIfEnabled(sound);
    }

    /**
     * Ставит фоновую музыку на паузу
     * Запоминает состояние воспроизведения для возможного возобновления
     */
    @Override
    public void pauseMusic() {
        if (musicManager.isEnabled()) {
            musicManager.pauseMusic();
            wasMusicPlaying = true;
        }
    }

    /**
     * Возобновляет воспроизведение фоновой музыки, если она была включена
     */
    @Override
    public void resumeMusic() {
        if (musicManager.isEnabled()) {
            musicManager.resumeMusic();
        }
    }

    /**
     * Отключает сервис воспроизведения музыки
     */
    @Override
    public void unbindService() {
        musicManager.unbindService();
    }

    /**
     * Освобождает ресурсы звуковой системы
     */
    @Override
    public void release() {
        soundManager.release();
    }
}
