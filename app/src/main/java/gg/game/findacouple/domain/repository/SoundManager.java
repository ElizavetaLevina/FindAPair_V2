package gg.game.findacouple.domain.repository;

import gg.game.findacouple.data.enums.NameSoundEnum;

public interface SoundManager extends AudioSettings {
    void loadSounds();
    void playSoundIfEnabled(NameSoundEnum nameSoundEnum);
    void release();
}
