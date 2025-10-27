package gg.game.findacouple.di;

import android.content.Context;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.components.ActivityComponent;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.android.scopes.ActivityScoped;
import gg.game.findacouple.domain.repository.AudioManager;
import gg.game.findacouple.domain.repository.GameLevelRepository;
import gg.game.findacouple.presenter.controllers.GameController;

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
