package gg.game.findacouple;

import android.app.Application;
import android.util.Log;

import javax.inject.Inject;

import dagger.hilt.android.HiltAndroidApp;
import gg.game.findacouple.domain.repository.AudioManager;
import gg.game.findacouple.domain.utils.Constants;

@HiltAndroidApp
public class App extends Application {
    @Inject
    AudioManager audioManager;

    public void onCreate() {
        super.onCreate();
        audioManager.initialize();
    }
}