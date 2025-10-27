package gg.game.findacouple.di;

import android.content.Context;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import gg.game.findacouple.data.repository.AudioManagerImpl;
import gg.game.findacouple.data.repository.MusicManagerImpl;
import gg.game.findacouple.data.repository.SoundManagerImpl;
import gg.game.findacouple.domain.logic.MusicLogic;
import gg.game.findacouple.domain.logic.SoundLogic;
import gg.game.findacouple.domain.repository.AudioManager;
import gg.game.findacouple.domain.repository.MusicManager;
import gg.game.findacouple.domain.repository.SoundManager;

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
