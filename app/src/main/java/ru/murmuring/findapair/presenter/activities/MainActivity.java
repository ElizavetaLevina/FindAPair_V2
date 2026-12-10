package ru.murmuring.findapair.presenter.activities;

import android.os.Bundle;
import android.text.Layout;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import ru.murmuring.findapair.R;
import ru.murmuring.findapair.data.enums.NameSoundEnum;
import ru.murmuring.findapair.domain.logic.GameProgressLogic;
import ru.murmuring.findapair.domain.managers.DialogManager;

/**
 * Активити главного меню
 * Позволяет перейти к экрану выбора игры и настройкам
 */
@AndroidEntryPoint
public class MainActivity extends BaseActivity {
    private static final float MARGIN_RATIO = 0.02f;
    private static final float PADDING_RATIO = 0.02f;
    private static final float BTN_TEXT_SIZE_RATIO = 0.45f;
    private static final float SCORE_TEXT_SIZE_RATIO = 0.9f;
    private static final float SCORE_ROW_WIDTH_RATIO = 0.92f;
    private static final float MIN_DIVIDER_WIDTH_RATIO = 0.14f;
    private static final float MAX_DIVIDER_WIDTH_RATIO = 0.20f;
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
                return false;
            }
        });
    }

    private void applyLayoutCalculations() {
        updateBottomMargin(MARGIN_RATIO, btn_start, btn_setting);
        updateHorizontalPadding(PADDING_RATIO, btn_start, btn_setting);
        updateTextSize(BTN_TEXT_SIZE_RATIO, btn_start, btn_setting);
        updateScoreLayout();
        findViewById(R.id.bottom_container).setVisibility(View.VISIBLE);
    }

    private void updateScoreLayout() {
        View row = findViewById(R.id.score_row);
        TextView score = row.findViewById(R.id.score);
        int rowWidth = row.getWidth();
        int gapsWidth = row.findViewById(R.id.score_gap_start).getWidth()
                + row.findViewById(R.id.score_gap_end).getWidth();
        int availableWidth = Math.round(rowWidth * SCORE_ROW_WIDTH_RATIO) - gapsWidth;

        int maxTextSize = Math.max(2, Math.round(btn_start.getTextSize() * SCORE_TEXT_SIZE_RATIO));
        TextPaint paint = new TextPaint(score.getPaint());
        paint.setTextSize(maxTextSize);
        int textWidth = (int) Math.ceil(Layout.getDesiredWidth(score.getText(), paint))
                + score.getTotalPaddingLeft() + score.getTotalPaddingRight();

        int minDividerWidth = Math.round(rowWidth * MIN_DIVIDER_WIDTH_RATIO);
        int maxDividerWidth = Math.round(rowWidth * MAX_DIVIDER_WIDTH_RATIO);
        int dividerWidth = Math.max(minDividerWidth, Math.min(maxDividerWidth, (availableWidth - textWidth) / 2));
        setWidth(row.findViewById(R.id.divider_left), dividerWidth);
        setWidth(row.findViewById(R.id.divider_right), dividerWidth);
        setWidth(score, Math.min(textWidth, availableWidth - 2 * dividerWidth));
        fitScoreText(maxTextSize);
    }

    private void setWidth(View view, int width) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        params.width = width;
        view.setLayoutParams(params);
    }

    /**
     * Настройка обработчиков кнопок и отображения счёта:
     * - Отображение общего счёта игрока
     * - Кнопка "Начать"
     * - Кнопка "Настройки"
     */
    private void setupNavigationButtons() {
        ((TextView) findViewById(R.id.score)).setText(getString(R.string.totalScore, gameProgress.getScore()));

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
                audioManager::isMusicEnabled,
                audioManager::isSoundEnabled,
                audioManager::setMusicEnabled,
                audioManager::setSoundEnabled,
                () -> audioManager.playSound(NameSoundEnum.BUTTON_BACK)
        );

        dialog.show();
    }
}
