package ru.murmuring.findapair.di;

import android.content.Context;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.components.ActivityComponent;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.android.scopes.ActivityScoped;
import ru.murmuring.findapair.domain.repository.AudioManager;
import ru.murmuring.findapair.domain.repository.GameLevelRepository;
import ru.murmuring.findapair.presenter.controllers.GameController;

@Module
@InstallIn(ActivityComponent.class)
public class ControllerModule {
    @Provides
    @ActivityScoped
    public GameController provideGameController(
            @ApplicationContext Context context,
            GameLevelRepository gameLevelRepository,
            AudioManager audioManager
    ) {
        return new GameController(context, gameLevelRepository, audioManager);
    }
}
