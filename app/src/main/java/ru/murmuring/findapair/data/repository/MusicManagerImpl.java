package ru.murmuring.findapair.data.repository;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;

import dagger.hilt.android.qualifiers.ApplicationContext;
import ru.murmuring.findapair.R;
import ru.murmuring.findapair.domain.repository.MusicManager;
import ru.murmuring.findapair.domain.utils.Constants;

public class MusicManagerImpl implements MusicManager {
    private final Context context;
    private boolean isMusicEnabled = true;
    private MediaPlayer mediaPlayer;
    private int positionMs;

    public MusicManagerImpl(@ApplicationContext Context context) {
        this.context = context;
    }

    @Override
    public boolean isEnabled() {
        return isMusicEnabled;
    }

    @Override
    public void setEnabled(boolean value) {
        isMusicEnabled = value;
    }

    @Override
    public void resumeMusic() {
        if (!isMusicEnabled || mediaPlayer != null) return;

        mediaPlayer = MediaPlayer.create(context, R.raw.one);
        if (mediaPlayer == null) {
            Log.e(Constants.TAG, "Failed to create music player");
            return;
        }

        try {
            mediaPlayer.setOnErrorListener((player, what, extra) -> {
                if (player == mediaPlayer) releasePlayer();
                Log.e(Constants.TAG, "Music playback error: " + what + ", " + extra);
                return true;
            });
            mediaPlayer.setLooping(true);
            mediaPlayer.setVolume(0.3f, 0.3f);
            if (positionMs > 0) mediaPlayer.seekTo(positionMs);
            mediaPlayer.start();
        } catch (IllegalStateException e) {
            releasePlayer();
            Log.e(Constants.TAG, "Failed to start music", e);
        }
    }

    @Override
    public void pauseMusic() {
        if (mediaPlayer == null) return;

        try {
            positionMs = mediaPlayer.getCurrentPosition();
        } catch (IllegalStateException e) {
            Log.e(Constants.TAG, "Failed to read music position", e);
        } finally {
            releasePlayer();
        }
    }

    private void releasePlayer() {
        mediaPlayer.release();
        mediaPlayer = null;
    }
}
