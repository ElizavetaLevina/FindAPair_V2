package gg.game.findacouple.presenter.activities;

import android.os.Bundle;
import android.widget.TextView;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import gg.game.findacouple.R;
import gg.game.findacouple.data.enums.NameSoundEnum;
import gg.game.findacouple.domain.logic.GameProgressLogic;
import gg.game.findacouple.domain.managers.DialogManager;

/**
 * Активити главного меню
 * Позволяет перейти к экрану выбора игры и настройкам
 */
@AndroidEntryPoint
public class MainActivity extends BaseActivity {
    @Inject
    GameProgressLogic gameProgress;
    @Inject
    DialogManager dialogManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupNavigationButtons();
    }

    @Override
    void navigateToBackActivity() {
    }

    @Override
    void navigateToNextActivity() {
        navigateTo(LevelChoiceActivity.class);
    }

    /**
     * Настройка обработчиков кнопок и отображения счёта:
     * - Отображение общего счёта игрока
     * - Кнопка "Начать"
     * - Кнопка "Настройки"
     */
    private void setupNavigationButtons() {
        ((TextView) findViewById(R.id.totalScore)).setText(String.valueOf(gameProgress.getScore()));

        findViewById(R.id.btn_start).setOnClickListener(view -> {
            playButtonSound();
            navigateToNextActivity();
        });

        findViewById(R.id.btn_setting).setOnClickListener(view -> {
            playButtonSound();
            createAndShowDialogSettings();
        });
    }

    /**
     * Создаёт и отображает диалоговое окно настроек
     * Передаёт в DialogManager колбэки для управления звуком и музыкой
     */
    private void createAndShowDialogSettings() {
        dialogManager.createSettingsDialog(
                audioManager::getMusicResId,
                audioManager::getSoundResId,
                audioManager::setMusicEnabled,
                audioManager::setSoundEnabled,
                () -> audioManager.playSound(NameSoundEnum.BUTTON_BACK)
        ).show();
    }
}