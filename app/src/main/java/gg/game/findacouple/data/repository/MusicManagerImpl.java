package gg.game.findacouple.data.repository;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.util.Log;
import java.util.Objects;
import dagger.hilt.android.qualifiers.ApplicationContext;
import gg.game.findacouple.R;
import gg.game.findacouple.domain.repository.MusicManager;
import gg.game.findacouple.domain.services.PlayerService;
import gg.game.findacouple.domain.utils.Constants;

public class MusicManagerImpl implements MusicManager {
    /** Флаг, указывающий включена ли музыка в настройках приложения */
    private boolean isMusicEnabled = true;
    private final Context context;
    private PlayerService playerService = new PlayerService();
    private boolean mBound = false;
    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            PlayerService.ServiceBinder binder = (PlayerService.ServiceBinder) iBinder;
            playerService = binder.getService();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            serviceConnection = null;
        }
    };

    public MusicManagerImpl(@ApplicationContext Context context) {
        this.context = context;
    }

    /** Возвращает флаг, указывающий включена ли музыка в настройках приложения */
    @Override
    public boolean isEnabled() {
        return isMusicEnabled;
    }

    /**
     * Устанавливает флаг, указывающий включена ли музыка в настройках приложения
     * @param value новое значение
     */
    @Override
    public void setEnabled(boolean value) {
        isMusicEnabled = value;
    }

    /** Возвращает ресурс фона для кнопки музыки */
    @Override
    public int getResId() {
        return isMusicEnabled ? R.drawable.music_on : R.drawable.music_off;
    }

    /**
     * Привязывает и запускает сервис воспроизведения музыки
     * В случае ошибки логирует исключение
     */
    @Override
    public void bindService() {
        try {
            context.bindService(new Intent(context, PlayerService.class),
                    serviceConnection, Context.BIND_AUTO_CREATE);
            context.startService(new Intent(context, PlayerService.class));
            mBound = true;
        } catch (Exception e) {
            Log.d(Constants.TAG, Objects.requireNonNull(e.getMessage()));
        }
    }

    /**
     * Отвязывает сервис воспроизведения музыки
     * Выполняется только если сервис был привязан
     */
    @Override
    public void unbindService() {
        try {
            if (mBound) {
                context.unbindService(serviceConnection);
                mBound = false;
            }
        } catch (Exception e) {
            Log.d(Constants.TAG, Objects.requireNonNull(e.getMessage()));
        }
    }

    /** Ставит музыку на паузу, если сервис привязан */
    @Override
    public void pauseMusic() {
        if (mBound) playerService.pauseMusic();
    }

    /** Возобновляет воспроизведение музыки, если сервис привязан */
    @Override
    public void resumeMusic() {
        if (mBound) playerService.resumeMusic();
    }
}
