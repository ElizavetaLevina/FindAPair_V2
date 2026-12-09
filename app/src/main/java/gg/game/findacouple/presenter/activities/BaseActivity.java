package gg.game.findacouple.presenter.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

//import com.yandex.mobile.ads.banner.BannerAdView;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.inject.Inject;

import gg.game.findacouple.R;
import gg.game.findacouple.data.enums.NameSoundEnum;
import gg.game.findacouple.domain.managers.AdManager;
import gg.game.findacouple.domain.repository.AudioManager;
import gg.game.findacouple.domain.utils.ViewSpacingHelper;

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
    protected ViewSpacingHelper viewSpacingHelper;
    protected boolean isStartingNewActivity = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupFullScreen();
        initializeHelper();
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

    private void initializeHelper() {
        viewSpacingHelper = new ViewSpacingHelper(getApplicationContext());
    }

    protected void initializeApplication() {
        setupNavigateButtons();
        //initializeBanner();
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
   /* private void initializeBanner() {
        BannerAdView banner = findViewById(R.id.banner);
        adManager.initializeBanner(banner);
    }*/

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
     *
     * @param prefixFirst  первый префикс для имени ресурса
     * @param prefixSecond второй префикс для имени ресурса
     * @param id           числовой идентификатор (может быть null)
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
    protected void navigateTo(Class<?> cls) {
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

    /**
     * Фильтрует список элементов по заданному предикату, применяемому к индексам
     * @param views список элементов для фильтрации
     * @param filter предикат, который возвращает true для индексов, которые должны быть включены
     * @return новый список, содержащий элементы, чьи индексы удовлетворяют предикату
     * @param <T> тип элементов в списке
     */
    protected <T> List<T> filterByIndex(List<T> views, Predicate<Integer> filter) {
        return IntStream.range(0, views.size())
                .filter(filter::test)
                .mapToObj(views::get)
                .collect(Collectors.toList());
    }

    /**
     * Обновление внешних отступов снизу у массива view
     * @param marginRatio процент от высоты экрана
     * @param views массив view
     */
    protected void updateBottomMargin(float marginRatio, View... views) {
        for (View view : views) {
            var layoutParam = (ConstraintLayout.LayoutParams) view.getLayoutParams();
            var margins = viewSpacingHelper.bottomMargin(marginRatio);

            layoutParam.bottomMargin = margins.bottom;
            view.setLayoutParams(layoutParam);
        }
    }

    /**
     * Обновление внешних отступов слева у списка ImageView
     * @param margin отступ
     * @param views список ImageView
     */
    protected void updateLeftMarginForTextViews(int margin, List<ImageView> views) {
        for (View view : views) {
            var layoutParam = (ConstraintLayout.LayoutParams) view.getLayoutParams();

            layoutParam.leftMargin = margin;
            view.setLayoutParams(layoutParam);
        }
    }

    /**
     * Обновление внешних отступов сверху и справа
     * @param marginRatio процент от высоты экрана
     * @param views массив view
     */
    protected void updateTopRightMargin(float marginRatio, View... views) {
        for (View view : views) {
            var layoutParam = (ConstraintLayout.LayoutParams) view.getLayoutParams();
            var margins = viewSpacingHelper.topRightMargin(marginRatio);

            layoutParam.topMargin = margins.top;
            layoutParam.rightMargin = margins.right;
            view.setLayoutParams(layoutParam);
        }
    }

    /**
     * Обновление внешнего отступа сверху у списка TextView
     * @param margin отступ
     * @param views список TextView
     */
    protected void updateTopMarginForTextViews(int margin, List<TextView> views) {
        for (View view : views) {
            var layoutParam = (ConstraintLayout.LayoutParams) view.getLayoutParams();

            layoutParam.topMargin = margin;
            view.setLayoutParams(layoutParam);
        }
    }

    /**
     * Обновление внешних отступов справа у массива view
     * @param marginRatio процент от высоты экрана
     * @param views массив view
     */
    protected void updateRightMargin(float marginRatio, View... views) {
        for (View view : views) {
            var layoutParam = (ConstraintLayout.LayoutParams) view.getLayoutParams();
            var margin = viewSpacingHelper.rightMargin(marginRatio);

            layoutParam.rightMargin = margin.right;
            view.setLayoutParams(layoutParam);
        }
    }

    /**
     * Обновление внутренних горизонтальных отступов у массива view
     * @param paddingRatio процент от высоты экрана
     * @param views массив view
     */
    protected void updateHorizontalPadding(float paddingRatio, View... views) {
        for (View view : views) {
            var horizontalPadding = viewSpacingHelper.horizontalPadding(paddingRatio);
            view.setPadding(horizontalPadding.left, 0, horizontalPadding.right, 0);
        }
    }

    /**
     * Обновление размера текста у массива textView
     * @param textSizeRatio процент от высоты textView
     * @param textViews массив textView
     */
    protected void updateTextSize(float textSizeRatio, TextView... textViews) {
        for (TextView view : textViews) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, view.getHeight() * textSizeRatio);
        }
    }

    /**
     * Обновление размера текста у массива textView
     * @param textSize новый размер текста
     * @param textViews массив textView
     */
    protected void updateTextSizeFixed(float textSize, TextView... textViews) {
        for (TextView view : textViews) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
        }
    }

    /**
     * Обновление размера текста у списка textView
     * @param textSize новый размер текста
     * @param textViews массив textView
     */
    protected void updateTextSizeFixed(float textSize, Collection<TextView> textViews) {
        for (TextView view : textViews) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
        }
    }

    protected void fitScoreText(float maxTextSizePx) {
        TextView score = findViewById(R.id.score);
        score.setAutoSizeTextTypeUniformWithConfiguration(
                1, Math.max(2, Math.round(maxTextSizePx)), 1, TypedValue.COMPLEX_UNIT_PX);
    }
}