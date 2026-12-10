package ru.murmuring.findapair.data.repository;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.Log;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import dagger.hilt.android.qualifiers.ApplicationContext;
import ru.murmuring.findapair.R;
import ru.murmuring.findapair.data.dto.SoundConfigDTO;
import ru.murmuring.findapair.data.enums.NameSoundEnum;
import ru.murmuring.findapair.domain.repository.SoundManager;
import ru.murmuring.findapair.domain.utils.Constants;

public class SoundManagerImpl implements SoundManager {
    private static final int MAX_CONCURRENT_STREAMS = 20;
    private final Context context;
    private boolean isSoundEnabled = true;
    private SoundPool soundPool;

    private final Map<NameSoundEnum, SoundConfigDTO> soundConfigs = new EnumMap<>(NameSoundEnum.class);
    private final Map<NameSoundEnum, Integer> soundIds = new EnumMap<>(NameSoundEnum.class);
    private final Set<Integer> loadedSoundIds = new HashSet<>();
    private final Map<Integer, NameSoundEnum> pendingSounds = new HashMap<>();

    private final AudioAttributes attributes = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build();

    public SoundManagerImpl(@ApplicationContext Context context) {
        this.context = context;
        soundConfigs.put(NameSoundEnum.BUTTON, new SoundConfigDTO(R.raw.btn, NameSoundEnum.BUTTON.getVolume()));
        soundConfigs.put(NameSoundEnum.BUTTON_BACK, new SoundConfigDTO(R.raw.back, NameSoundEnum.BUTTON_BACK.getVolume()));
        soundConfigs.put(NameSoundEnum.CORRECT_PAIR, new SoundConfigDTO(R.raw.yes, NameSoundEnum.CORRECT_PAIR.getVolume()));
        soundConfigs.put(NameSoundEnum.INCORRECT_PAIR, new SoundConfigDTO(R.raw.no, NameSoundEnum.INCORRECT_PAIR.getVolume()));
    }

    @Override
    public void loadSounds() {
        if (!isSoundEnabled || soundPool != null) return;

        soundPool = new SoundPool.Builder()
                .setAudioAttributes(attributes)
                .setMaxStreams(MAX_CONCURRENT_STREAMS)
                .build();
        soundPool.setOnLoadCompleteListener(this::onSoundLoaded);
        soundConfigs.forEach((sound, config) -> {
            int id = soundPool.load(context, config.getResId(), config.getPriority());
            if (id != 0) soundIds.put(sound, id);
            else Log.e(Constants.TAG, "Failed to load sound: " + sound);
        });
    }

    private void onSoundLoaded(SoundPool pool, int id, int status) {
        if (pool != soundPool) return;

        NameSoundEnum pendingSound = pendingSounds.remove(id);
        if (status != 0) {
            soundIds.values().remove(id);
            Log.e(Constants.TAG, "Failed to load sound " + id + ": " + status);
            return;
        }
        loadedSoundIds.add(id);
        if (pendingSound != null) playSoundIfEnabled(pendingSound);
    }

    @Override
    public boolean isEnabled() {
        return isSoundEnabled;
    }

    @Override
    public void setEnabled(boolean value) {
        isSoundEnabled = value;
    }

    @Override
    public void playSoundIfEnabled(NameSoundEnum sound) {
        if (!isSoundEnabled || soundPool == null) return;

        Integer id = soundIds.get(sound);
        if (id == null) return;
        if (loadedSoundIds.contains(id)) {
            float volume = soundConfigs.get(sound).getVolume();
            soundPool.play(id, volume, volume, 0, 0, 1.0f);
        } else {
            pendingSounds.put(id, sound);
        }
    }

    @Override
    public void release() {
        if (soundPool == null) return;

        soundPool.setOnLoadCompleteListener(null);
        soundPool.release();
        soundPool = null;
        soundIds.clear();
        loadedSoundIds.clear();
        pendingSounds.clear();
    }
}
