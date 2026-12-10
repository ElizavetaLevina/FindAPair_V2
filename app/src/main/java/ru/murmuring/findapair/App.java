package ru.murmuring.findapair;

import android.app.Application;
import android.util.Log;

import javax.inject.Inject;

import dagger.hilt.android.HiltAndroidApp;
import ru.murmuring.findapair.domain.repository.AudioManager;
import ru.murmuring.findapair.domain.utils.Constants;

@HiltAndroidApp
public class App extends Application {
    @Inject
    AudioManager audioManager;

    public void onCreate() {
        super.onCreate();
        audioManager.initialize();
    }
}