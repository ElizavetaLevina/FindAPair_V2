package gg.game.findacouple.di;

import android.content.Context;
import android.util.Log;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import gg.game.findacouple.data.repository.AudioManagerImpl;
import gg.game.findacouple.data.repository.GameLevelRepositoryImpl;
import gg.game.findacouple.data.repository.GameProgressRepositoryImpl;
import gg.game.findacouple.data.repository.MusicRepositoryImpl;
import gg.game.findacouple.data.repository.SoundRepositoryImpl;
import gg.game.findacouple.data.repository.MusicManagerImpl;
import gg.game.findacouple.data.repository.SoundManagerImpl;
import gg.game.findacouple.domain.logic.MusicLogic;
import gg.game.findacouple.domain.logic.SoundLogic;
import gg.game.findacouple.domain.repository.AudioManager;
import gg.game.findacouple.domain.repository.AudioPreferencesRepository;
import gg.game.findacouple.domain.repository.GameLevelRepository;
import gg.game.findacouple.domain.repository.GameProgressRepository;
import gg.game.findacouple.domain.repository.MusicManager;
import gg.game.findacouple.domain.repository.SoundManager;
import gg.game.findacouple.domain.utils.Constants;

@Module
@InstallIn(SingletonComponent.class)
public class RepositoryModule {

    @Provides
    @Singleton
    @MusicPrefs
    public AudioPreferencesRepository provideMusicRepository(@ApplicationContext Context context) {
        return new MusicRepositoryImpl(context);
    }

    @Provides
    @Singleton
    @SoundPrefs
    public AudioPreferencesRepository provideSoundRepository(@ApplicationContext Context context) {
        return new SoundRepositoryImpl(context);
    }

    @Provides
    @Singleton
    public GameProgressRepository provideGameProgressRepository(@ApplicationContext Context context) {
        return new GameProgressRepositoryImpl(context);
    }

    @Provides
    @Singleton
    public GameLevelRepository provideGameLevelRepository(@ApplicationContext Context context) {
        return new GameLevelRepositoryImpl(context);
    }
}
