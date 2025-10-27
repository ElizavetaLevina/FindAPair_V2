package gg.game.findacouple.data.repository;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.Log;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import dagger.hilt.android.qualifiers.ApplicationContext;
import gg.game.findacouple.R;
import gg.game.findacouple.data.dto.SoundConfigDTO;
import gg.game.findacouple.data.enums.NameSoundEnum;
import gg.game.findacouple.domain.repository.SoundManager;
import gg.game.findacouple.domain.utils.Constants;


public class SoundManagerImpl implements SoundManager {
    private final int MAX_CONCURRENT_STREAMS = 20;
    /**
     * Флаг, указывающий включены ли звуковые эффекты в настройках приложения
     */
    private boolean isSoundEnabled = true;

    public SoundManagerImpl(@ApplicationContext Context context) {
        loadSounds(context);
    }

    /**
     * Конфигурации всех звуковых эффектов приложения
     */
    private final Map<NameSoundEnum, SoundConfigDTO> soundConfigs = Map.of(
            NameSoundEnum.BUTTON, new SoundConfigDTO(R.raw.btn, NameSoundEnum.BUTTON.getVolume()),
            NameSoundEnum.BUTTON_BACK, new SoundConfigDTO(R.raw.back, NameSoundEnum.BUTTON_BACK.getVolume()),
            NameSoundEnum.CORRECT_PAIR, new SoundConfigDTO(R.raw.yes, NameSoundEnum.CORRECT_PAIR.getVolume()),
            NameSoundEnum.INCORRECT_PAIR, new SoundConfigDTO(R.raw.no, NameSoundEnum.INCORRECT_PAIR.getVolume())
    );

    private final Map<NameSoundEnum, Integer> soundIds = new ConcurrentHashMap<>();

    private final AtomicBoolean isReleased = new AtomicBoolean(false);

    /**
     * Атрибуты аудио
     */
    private final AudioAttributes attributes = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build();

    /**
     * Пул звуков для эффективного управления звуковыми эффектами
     */
    private final SoundPool soundPool = new SoundPool.Builder()
            .setAudioAttributes(attributes)
            .setMaxStreams(MAX_CONCURRENT_STREAMS)
            .build();


    /**
     * Загружает все звуковые эффекты в SoundPool
     */
    private void loadSounds(Context context) {
        soundConfigs.forEach((soundEnum, config) -> {
                    int soundId = soundPool.load(context, config.getResId(), config.getPriority());
                    if (soundId != 0) soundIds.put(soundEnum, soundId);
                    else Log.d(Constants.TAG, "Error load sound");
                }
        );
    }

    /**
     * Возвращает флаг, указывающий включены ли звуковые эффекты в настройках приложения
     */
    @Override
    public boolean isEnabled() {
        return isSoundEnabled;
    }

    /**
     * Устанавливает флаг, указывающий включены ли звуковые эффекты в настройках приложения
     *
     * @param value новое значение
     */
    @Override
    public void setEnabled(boolean value) {
        isSoundEnabled = value;
    }

    /**
     * Возвращает ресурс фона для кнопки звуковых эффектов
     */
    @Override
    public int getResId() {
        return isSoundEnabled ? R.drawable.sound_on : R.drawable.sound_off;
    }

    /**
     * Воспроизводит звуковой эффект, если звук включён и ресурсы не освобождены
     *
     * @param nameSoundEnum идентификатор звукового эффекта для воспроизведения
     */
    @Override
    public void playSoundIfEnabled(NameSoundEnum nameSoundEnum) {
        final int DEFAULT_PRIORITY = 0;
        final int DEFAULT_LOOP = 0;
        final float DEFAULT_RATE = 1.0f;
        final float DEFAULT_VOLUME = 1.0f;

        if (!isSoundEnabled || isReleased.get()) return;

        Integer soundId = soundIds.get(nameSoundEnum);
        if (soundId == null) return;

        SoundConfigDTO soundConfig = soundConfigs.get(nameSoundEnum);
        float volume = soundConfig != null ? soundConfig.getVolume() : DEFAULT_VOLUME;

        soundPool.play(soundId, volume, volume, DEFAULT_PRIORITY, DEFAULT_LOOP, DEFAULT_RATE);
    }

    /**
     * Освобождает ресурсы SoundPool
     * Гарантирует однократное выполнение операции даже при многократных вызовах
     */
    @Override
    public void release() {
        if (isReleased.compareAndSet(false, true)) {
            soundPool.release();
        } else {
            Log.d(Constants.TAG, "SoundPool already released");
        }
    }
}
