package ru.murmuring.findapair.di;

import android.content.Context;
import android.util.Log;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import ru.murmuring.findapair.data.repository.AudioManagerImpl;
import ru.murmuring.findapair.data.repository.GameLevelRepositoryImpl;
import ru.murmuring.findapair.data.repository.GameProgressRepositoryImpl;
import ru.murmuring.findapair.data.repository.MusicRepositoryImpl;
import ru.murmuring.findapair.data.repository.SoundRepositoryImpl;
import ru.murmuring.findapair.data.repository.MusicManagerImpl;
import ru.murmuring.findapair.data.repository.SoundManagerImpl;
import ru.murmuring.findapair.domain.logic.MusicLogic;
import ru.murmuring.findapair.domain.logic.SoundLogic;
import ru.murmuring.findapair.domain.repository.AudioManager;
import ru.murmuring.findapair.domain.repository.AudioPreferencesRepository;
import ru.murmuring.findapair.domain.repository.GameLevelRepository;
import ru.murmuring.findapair.domain.repository.GameProgressRepository;
import ru.murmuring.findapair.domain.repository.MusicManager;
import ru.murmuring.findapair.domain.repository.SoundManager;
import ru.murmuring.findapair.domain.utils.Constants;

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
