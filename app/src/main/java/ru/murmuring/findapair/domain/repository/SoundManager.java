package ru.murmuring.findapair.domain.repository;

import ru.murmuring.findapair.data.enums.NameSoundEnum;

public interface SoundManager extends AudioSettings {
    void loadSounds();
    void playSoundIfEnabled(NameSoundEnum nameSoundEnum);
    void release();
}
