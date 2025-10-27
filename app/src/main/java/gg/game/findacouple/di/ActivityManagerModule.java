package gg.game.findacouple.di;

import android.app.Activity;
import android.content.Context;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.components.ActivityComponent;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.android.scopes.ActivityScoped;
import gg.game.findacouple.domain.managers.AdManager;
import gg.game.findacouple.domain.managers.AnimationManager;
import gg.game.findacouple.domain.managers.DialogManager;

@Module
@InstallIn(ActivityComponent.class)
public class ActivityManagerModule {
    @Provides
    @ActivityScoped
    public AdManager provideAdManager(@ApplicationContext Context context) {
        return new AdManager(context);
    }

    @Provides
    @ActivityScoped
    public DialogManager provideDialogManager(Activity activity) {
        return new DialogManager(activity);
    }

    @Provides
    @ActivityScoped
    public AnimationManager provideAnimationManager(@ApplicationContext Context context) {
        return new AnimationManager(context);
    }
}
