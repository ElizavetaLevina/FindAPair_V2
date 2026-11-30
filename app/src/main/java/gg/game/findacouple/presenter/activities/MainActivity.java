package gg.game.findacouple.presenter.activities;

import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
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
    private static final float MARGIN_RATIO = 0.02f;
    private static final float PADDING_RATIO = 0.02f;
    private static final float DIALOG_TEXT_SIZE_RATIO = 0.5f;
    private static final float BTN_TEXT_SIZE_RATIO = 0.45f;
    private static final float SCORE_TEXT_SIZE_RATIO = 0.9f;
    @Inject
    GameProgressLogic gameProgress;
    @Inject
    DialogManager dialogManager;
    private TextView btn_start, btn_setting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupNavigationButtons();
        applyLayoutWhenMeasured();
    }

    @Override
    void navigateToBackActivity() {
    }

    @Override
    void navigateToNextActivity() {
        navigateTo(LevelChoiceActivity.class);
    }

    private void applyLayoutWhenMeasured() {
        View root = findViewById(android.R.id.content);
        root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                applyLayoutCalculations();
                return true;
            }
        });
    }

    private void applyLayoutCalculations() {
        updateBottomMargin(MARGIN_RATIO, btn_start, btn_setting);
        updateHorizontalPadding(PADDING_RATIO, btn_start, btn_setting);
        updateTextSize(BTN_TEXT_SIZE_RATIO, btn_start, btn_setting);
        updateTextSizeFixed(btn_start.getTextSize() * SCORE_TEXT_SIZE_RATIO,
                findViewById(R.id.text_score), findViewById(R.id.total_score));
        updateRightMargin(MARGIN_RATIO, findViewById(R.id.text_score));
        findViewById(R.id.bottom_container).setVisibility(View.VISIBLE);
    }

    /**
     * Настройка обработчиков кнопок и отображения счёта:
     * - Отображение общего счёта игрока
     * - Кнопка "Начать"
     * - Кнопка "Настройки"
     */
    private void setupNavigationButtons() {
        ((TextView) findViewById(R.id.total_score)).setText(String.valueOf(gameProgress.getScore()));

        btn_start = findViewById(R.id.btn_start);
        btn_start.setOnClickListener(view -> {
            playButtonSound();
            navigateToNextActivity();
        });

        btn_setting = findViewById(R.id.btn_setting);
        btn_setting.setOnClickListener(view -> {
            playButtonSound();
            createAndShowDialogSettings();
        });
    }

    /**
     * Создаёт диалоговое окно настроек, настраивает размеры текста, отступов и отображает его
     * Передаёт в DialogManager колбэки для управления звуком и музыкой
     */
    private void createAndShowDialogSettings() {
        var dialog = dialogManager.createSettingsDialog(
                audioManager::getMusicResId,
                audioManager::getSoundResId,
                audioManager::setMusicEnabled,
                audioManager::setSoundEnabled,
                () -> audioManager.playSound(NameSoundEnum.BUTTON_BACK)
        );

        dialog.findViewById(R.id.container).post(() -> {
            updateTopRightMargin(MARGIN_RATIO, dialog.findViewById(R.id.btn_close));
            updateTextSize(DIALOG_TEXT_SIZE_RATIO, dialog.findViewById(R.id.text_soundEffect), dialog.findViewById(R.id.text_music));
        });

        dialog.show();
    }
}