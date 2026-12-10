package ru.murmuring.findapair.di;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import ru.murmuring.findapair.domain.logic.MusicLogic;
import ru.murmuring.findapair.domain.logic.SoundLogic;
import ru.murmuring.findapair.domain.repository.AudioPreferencesRepository;

@Module
@InstallIn(SingletonComponent.class)
public class LogicModule {
    @Provides
    @Singleton
    @MusicPrefs
    public MusicLogic provideMusicLogic(AudioPreferencesRepository audioPreferencesRepository) {
        return new MusicLogic(audioPreferencesRepository);
    }

    @Provides
    @Singleton
    @SoundPrefs
    public SoundLogic provideSoundLogic(AudioPreferencesRepository audioPreferencesRepository) {
        return new SoundLogic(audioPreferencesRepository);
    }
}
