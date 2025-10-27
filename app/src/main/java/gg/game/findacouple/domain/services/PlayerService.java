package gg.game.findacouple.domain.services;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import gg.game.findacouple.R;
import gg.game.findacouple.domain.utils.Constants;

public class PlayerService extends Service {

    private final IBinder mBinder = new ServiceBinder();
    MediaPlayer mediaPlayer;

    public PlayerService() {
    }

    public class ServiceBinder extends Binder {
        public PlayerService getService() {
            return PlayerService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = MediaPlayer.create(this, R.raw.one);

        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
            mediaPlayer.setVolume(0.3f, 0.3f);
        } else
            throw new IllegalStateException("Music resource not found");
    }

    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            mediaPlayer.start();
        } catch (Exception e) {
            Log.e(Constants.TAG, "Failed to start music playback", e);
        }
        return START_STICKY;
    }

    public void pauseMusic() {
        try {
            if (mediaPlayer.isPlaying())
                mediaPlayer.pause();
        } catch (Exception e) {
            Log.e(Constants.TAG, "Failed to pause music", e);
        }
    }

    public void resumeMusic() {
        try {
            if (!mediaPlayer.isPlaying())
                mediaPlayer.start();
        } catch (Exception e) {
            Log.e(Constants.TAG, "Failed to resume music", e);
        }
    }

    public void onDestroy() {
        try {
            if (!mediaPlayer.isPlaying())
                mediaPlayer.stop();
            mediaPlayer.release();
        } catch (Exception e) {
            Log.e(Constants.TAG, String.format("Failed to release media player: %s", e.getMessage()), e);
        }
        super.onDestroy();
    }
}

