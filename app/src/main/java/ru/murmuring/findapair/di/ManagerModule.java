package ru.murmuring.findapair.di;

import android.content.Context;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import ru.murmuring.findapair.data.repository.AudioManagerImpl;
import ru.murmuring.findapair.data.repository.MusicManagerImpl;
import ru.murmuring.findapair.data.repository.SoundManagerImpl;
import ru.murmuring.findapair.domain.logic.MusicLogic;
import ru.murmuring.findapair.domain.logic.SoundLogic;
import ru.murmuring.findapair.domain.repository.AudioManager;
import ru.murmuring.findapair.domain.repository.MusicManager;
import ru.murmuring.findapair.domain.repository.SoundManager;

@Module
@InstallIn(SingletonComponent.class)
public class ManagerModule {

    @Provides
    @Singleton
    public AudioManager provideAudioManager(
            MusicManager musicManager,
            SoundManager soundManager,
            MusicLogic musicLogic,
            SoundLogic soundLogic
    ) {
        return new AudioManagerImpl(musicManager, soundManager, musicLogic, soundLogic);
    }

    @Provides
    @Singleton
    public MusicManager provideMusicManager(@ApplicationContext Context context) {
        return new MusicManagerImpl(context);
    }

    @Provides
    @Singleton
    public SoundManager provideSoundManager(@ApplicationContext Context context) {
        return new SoundManagerImpl(context);
    }
}
