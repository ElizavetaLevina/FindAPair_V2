package gg.game.findacouple.domain.managers;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.function.Supplier;

import gg.game.findacouple.R;

/**
 * Менеджер для создания и управления диалоговыми окнами
 */
public class DialogManager {
    private final Activity activity;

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
     * @param idResMusic поставщик id ресурса фона для кнопки музыки
     * @param idResSound поставщик id ресурса фона для кнопки звуковых эффектов
     * @param onMusicClick колбэк для кнопки музыки
     * @param onSoundClick колбэк для кнопки звуковых эффектов
     * @param onCloseClick колбэк для закрытия диалога
     * @return диалоговое окно настроек приложения
     */
    public Dialog createSettingsDialog(
            Supplier<Integer> idResMusic,
            Supplier<Integer> idResSound,
            Runnable onMusicClick,
            Runnable onSoundClick,
            Runnable onCloseClick
    ) {
        Dialog dialog = createBaseDialog(R.layout.dialog_settings, Gravity.BOTTOM, R.style.FullScreenDialog);
        setupSettingButton(dialog, R.id.btn_music, idResMusic, onMusicClick);
        setupSettingButton(dialog, R.id.btn_soundEffect, idResSound, onSoundClick);
        setupCloseButton(dialog, onCloseClick);
        return dialog;
    }

    /**
     * Настраивает кнопку в диалоге настроек
     * @param dialog диалоговое окно
     * @param idButton id кнопки
     * @param idRes поставщик id ресурса фона
     * @param onClick колбэк для кнопки
     */
    private void setupSettingButton(Dialog dialog, int idButton, Supplier<Integer> idRes, Runnable onClick) {
        ImageView button = dialog.findViewById(idButton);
        button.setImageResource(idRes.get());
        button.setOnClickListener(view -> {
            onClick.run();
            button.setImageResource(idRes.get());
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
     * @param score количество очков игрока
     * @param onContinueClick колбэк для кнопки продолжить
     * @param onCloseClick колбэк для кнопки выхода
     * @return диалоговое окно завершения уровня
     */
    public Dialog createEndLevelDialog(
            int score,
            Runnable onContinueClick,
            Runnable onCloseClick
    ) {
        Dialog dialog = createBaseDialog(R.layout.dialog_end, Gravity.CENTER, R.style.NotFullScreenDialog);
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
        dialog.findViewById(R.id.btn_continue).setOnClickListener(view -> {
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
        TextView textView = dialog.findViewById(R.id.level_score);
        textView.setText(String.valueOf(score));
    }
}