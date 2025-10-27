package gg.game.findacouple.presenter.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.yandex.mobile.ads.banner.BannerAdView;

import javax.inject.Inject;

import gg.game.findacouple.R;
import gg.game.findacouple.data.enums.NameSoundEnum;
import gg.game.findacouple.domain.managers.AdManager;
import gg.game.findacouple.domain.repository.AudioManager;

/**
 * Базовый класс для всех активити приложения
 * Предоставляет общую функциональность: полноэкранный режим, навигацию, управление аудио при
 * остановке и перезапуске активити, работа с рекламным баннером
 */
public abstract class BaseActivity extends AppCompatActivity {
    @Inject
    AudioManager audioManager;
    @Inject
    AdManager adManager;
    protected boolean isStartingNewActivity = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupFullScreen();
    }

    /**
     * При остановке активности приостанавливает музыку,
     * если остановка не вызвана переходом на новую активити
     */
    @Override
    protected void onStop() {
        if (!isStartingNewActivity) audioManager.pauseMusic();
        super.onStop();
    }

    /**
     * При перезапуске активити возобновляет воспроизведение музыки
     */
    @Override
    protected void onRestart() {
        audioManager.resumeMusic();
        super.onRestart();
    }

    @Override
    protected void onDestroy() {
        adManager.destroy();
        super.onDestroy();
    }

    /**
     * Устанавливает полноэкранный режим для активности
     * Скрывает статусную панель и системную навигацию
     */
    @SuppressLint("SourceLockedOrientationActivity")
    protected void setupFullScreen() {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
    }

    protected void initializeApplication() {
        setupNavigateButtons();
        initializeBanner();
    }

    /**
     * Настройка обработчиков кнопок навигации
     */
    private void setupNavigateButtons() {
        findViewById(R.id.btn_back).setOnClickListener(view -> {
            playBackSound();
            navigateToBackActivity();
        });
        getOnBackPressedDispatcher().addCallback(this, getOnBackPressedCallback());
    }

    /**
     * Инициализация рекламного баннера
     */
    private void initializeBanner() {
        BannerAdView banner = findViewById(R.id.banner);
        adManager.initializeBanner(banner);
    }

    /**
     * Создаёт обработчик нажатия системной кнопки "Назад"
     *
     * @return callback для обработки нажатия кнопки "Назад"
     */
    @NonNull
    protected OnBackPressedCallback getOnBackPressedCallback() {
        return new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                playBackSound();
                navigateToBackActivity();
            }
        };
    }

    /**
     * Инициализирует идентификатор View по его имени
     * Генерирует имя ресурса по шаблону: префикс1 + ID + префикс2
     * @param prefixFirst первый префикс для имени ресурса
     * @param prefixSecond второй префикс для имени ресурса
     * @param id числовой идентификатор (может быть null)
     * @return идентификатор ресурса View или 0 если ресурс не найден
     */
    @SuppressLint("DiscouragedApi")
    protected int initializeView(
            String prefixFirst,
            String prefixSecond,
            Integer id
    ) {
        return getResources().getIdentifier(
                String.format("%s%s%s", prefixFirst, id == null ? "" : id, prefixSecond),
                "id",
                getPackageName()
        );
    }

    /**
     * Выполняет переход другую активити
     * Унифицированный метод для перехода между активностями
     *
     * @param cls класс для Intent
     */
    protected void navigateTo(Class <?> cls) {
        isStartingNewActivity = true;
        startActivity(new Intent(this, cls));
        finish();
    }

    /**
     * Переход на предыдущий экран
     */
    abstract void navigateToBackActivity();

    /**
     * Переход на следующий экран
     */
    abstract void navigateToNextActivity();

    /**
     * Воспроизведение звукового эффекта для навигационной кнопки
     */
    protected void playButtonSound() {
        if (!isDestroyed() && !isFinishing())
            audioManager.playSound(NameSoundEnum.BUTTON);
    }

    /**
     * Воспроизведение звукового эффекта для кнопки "Назад"
     */
    protected void playBackSound() {
        if (!isDestroyed() && !isFinishing())
            audioManager.playSound(NameSoundEnum.BUTTON_BACK);
    }
}