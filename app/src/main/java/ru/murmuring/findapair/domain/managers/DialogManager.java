package ru.murmuring.findapair.domain.managers;

import android.app.Activity;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.function.BooleanSupplier;

import javax.inject.Inject;

import dagger.hilt.android.scopes.ActivityScoped;
import ru.murmuring.findapair.R;

/**
 * Менеджер для создания и управления диалоговыми окнами
 */
@ActivityScoped
public class DialogManager {
    private final Activity activity;

    @Inject
    public DialogManager(Activity activity) {
        this.activity = activity;
    }
    /**
     * Создаёт базовый диалог с общими настройками
     * @param layoutResId id ресурса макета
     * @param gravity расположение диалога на экране
     * @return настроенное диалоговое окно
     */
    public Dialog createBaseDialog(int layoutResId, int gravity, int resIdStyle) {
        Dialog dialog = new Dialog(activity, resIdStyle);
        configureDialogWindow(dialog, gravity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(layoutResId);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(true);
        return dialog;
    }

    /**
     * Настраивает параметры окна диалога
     * @param dialog диалоговое окно
     * @param gravity расположение диалога на экране
     */
    private void configureDialogWindow(Dialog dialog, int gravity) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setGravity(gravity);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    /**
     * Создаёт диалоговое окно настроек приложения
     * @param musicEnabled текущее состояние музыки
     * @param soundEnabled текущее состояние звуковых эффектов
     * @param onMusicClick колбэк для кнопки музыки
     * @param onSoundClick колбэк для кнопки звуковых эффектов
     * @param onCloseClick колбэк для закрытия диалога
     * @return диалоговое окно настроек приложения
     */
    public Dialog createSettingsDialog(
            BooleanSupplier musicEnabled,
            BooleanSupplier soundEnabled,
            Runnable onMusicClick,
            Runnable onSoundClick,
            Runnable onCloseClick
    ) {
        Dialog dialog = createBaseDialog(R.layout.dialog_settings, Gravity.CENTER, R.style.FullScreenDialog);
        setupSettingButton(dialog.findViewById(R.id.btn_music), R.string.music, musicEnabled,
                R.drawable.settings_music_on, R.drawable.settings_music_off, onMusicClick);
        setupSettingButton(dialog.findViewById(R.id.btn_soundEffect), R.string.soundEffect, soundEnabled,
                R.drawable.settings_sound_on, R.drawable.settings_sound_off, onSoundClick);
        setupCloseButton(dialog, onCloseClick);
        return dialog;
    }

    private void setupSettingButton(View row, int labelId, BooleanSupplier isEnabled,
                                    int iconOn, int iconOff, Runnable onClick) {
        TextView label = row.findViewById(R.id.audio_label);
        TextView state = row.findViewById(R.id.audio_state);
        ImageView icon = row.findViewById(R.id.audio_icon);
        ImageView gem = row.findViewById(R.id.audio_gem);
        label.setText(labelId);
        Runnable refresh = () -> {
            boolean enabled = isEnabled.getAsBoolean();
            icon.setImageResource(enabled ? iconOn : iconOff);
            state.setText(enabled ? R.string.audio_on : R.string.audio_off);
            row.setActivated(enabled);
            gem.setImageAlpha(enabled ? 255 : 110);
            row.setContentDescription(label.getText() + ", " + state.getText());
        };
        refresh.run();
        row.setOnClickListener(view -> {
            onClick.run();
            refresh.run();
        });
    }

    /**
     * Настраивает кнопку закрытия диалога
     * @param dialog диалоговое окно
     * @param onClick колбэк для кнопки
     */
    private void setupCloseButton(Dialog dialog, Runnable onClick) {
        dialog.findViewById(R.id.btn_close).setOnClickListener(view -> {
            onClick.run();
            dialog.dismiss();
        });
    }

    /**
     * Создаёт диалоговое окно завершения уровня
     * @param levelName название пройденного уровня
     * @param score количество очков игрока
     * @param onContinueClick колбэк для кнопки продолжить
     * @param onCloseClick колбэк для кнопки выхода
     * @return диалоговое окно завершения уровня
     */
    public Dialog createEndLevelDialog(
            String levelName,
            int score,
            Runnable onContinueClick,
            Runnable onCloseClick
    ) {
        Dialog dialog = createBaseDialog(R.layout.dialog_end, Gravity.CENTER, R.style.FullScreenDialog);
        // Процентные направляющие макета рассчитываются от размеров окна.
        dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT);
        TextView level = dialog.findViewById(R.id.end_level_name);
        level.setText(levelName);
        setupScore(dialog, score);
        setupContinueButton(dialog, onContinueClick);
        setupCloseButton(dialog, onCloseClick);
        return dialog;
    }

    /**
     * Настраивает кнопку продолжения игры
     * @param dialog диалоговое окно
     * @param onClick колбэк для кнопки
     */
    private void setupContinueButton(Dialog dialog, Runnable onClick) {
        TextView button = dialog.findViewById(R.id.btn_continue);
        button.addOnLayoutChangeListener((view, left, top, right, bottom,
                                          oldLeft, oldTop, oldRight, oldBottom) -> {
            int width = right - left;
            int height = bottom - top;
            if (width != oldRight - oldLeft || height != oldBottom - oldTop) {
                int horizontalPadding = Math.round(width * 0.04f);
                int verticalPadding = Math.round(height * 0.12f);
                view.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);
            }
        });
        float restingRadius = button.getShadowRadius();
        int glowColor = button.getShadowColor();
        ValueAnimator glow = ValueAnimator.ofFloat(restingRadius, restingRadius * 2.5f, restingRadius);
        glow.setDuration(1000);
        glow.addUpdateListener(animation ->
                button.setShadowLayer((float) animation.getAnimatedValue(), 0, 0, glowColor));
        dialog.setOnShowListener(ignored -> glow.start());
        dialog.setOnDismissListener(ignored -> glow.cancel());
        button.setOnClickListener(view -> {
            onClick.run();
            dialog.dismiss();
        });
    }

    /**
     * Устанавливает значение счёта в диалоге
     * @param dialog диалоговое окно
     * @param score количество очков
     */
    private void setupScore(Dialog dialog, int score) {
        TextView textView = dialog.findViewById(R.id.score);
        textView.setText(String.valueOf(score));
    }
}
