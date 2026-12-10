package gg.game.findacouple.presenter.activities;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import gg.game.findacouple.R;
import gg.game.findacouple.domain.logic.GameProgressLogic;
import gg.game.findacouple.domain.managers.AdManager;
import gg.game.findacouple.domain.repository.GameLevelRepository;
import gg.game.findacouple.domain.utils.Constants;

/**
 * Активити выбора уровня игры
 * Позовляет выбрать только достигнутый уровень (пройденные и следующий доступный)
 */
@AndroidEntryPoint
public class LevelChoiceActivity extends BaseActivity {
    @Inject
    AdManager adManager;
    @Inject
    GameProgressLogic gameProgressLogic;
    @Inject
    GameLevelRepository gameLevelRepository;
    private List<TextView> btnLevels;
    private boolean startActivity = true;
    private static final float PADDING_RATIO = 0.02f;
    private static final float LEVEL_NUMBER_TOP_PADDING_RATIO = 0.10f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.level_choice);
        initializeApplication();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus || !startActivity) return;

        updateHorizontalPadding(PADDING_RATIO, findViewById(R.id.btn_back));
        updateTextSizeButtons();
        updateMarginsForButtons();
        showLayout();
    }

    @Override
    public void onDestroy() {
        adManager.destroy();
        super.onDestroy();
    }

    @Override
    void navigateToBackActivity() {
        navigateTo(MainActivity.class);
    }

    @Override
    void navigateToNextActivity() {
        navigateTo(GameActivity.class);
    }

    @Override
    protected void initializeApplication() {
        super.initializeApplication();
        setupLevelButtons();
    }

    /**
     * Настраивает кнопки уровней:
     * - Отображает только достигнутые уровни
     * - Устанавливает номера и стили для доступных уровней
     * - Блокирует недоступные уровни
     */
    @SuppressLint("ResourceAsColor")
    private void setupLevelButtons() {
        btnLevels = initializeTextViewList();
        final int lastAvailableLevel = gameProgressLogic.getMaxReachedLevel();

        IntStream.range(0, Math.min(lastAvailableLevel, btnLevels.size()))
                .forEach(item -> {
                    int colorRes = (item == lastAvailableLevel - 1) ? R.color.yellow : R.color.blue;
                    btnLevels.get(item).setTextColor(ContextCompat.getColor(this, colorRes));
                    btnLevels.get(item).setText(String.format(Locale.getDefault(), "%d", item + 1));
                    btnLevels.get(item).setBackgroundResource(R.drawable.level_choice_btn);
                    btnLevels.get(item).addOnLayoutChangeListener((button, left, top, right, bottom,
                            oldLeft, oldTop, oldRight, oldBottom) -> {
                        int topPadding = Math.round((bottom - top) * LEVEL_NUMBER_TOP_PADDING_RATIO);
                        button.setPaddingRelative(button.getPaddingStart(), topPadding,
                                button.getPaddingEnd(), button.getPaddingBottom());
                    });
                    onClick(btnLevels.get(item), item + 1);
                });
    }

    /**
     * Устанавливает обработчик нажатия на кнопку уровня
     *
     * @param button      TextView кнопки уровня
     * @param levelNumber номер уровня (начиная с 1)
     */
    private void onClick(TextView button, int levelNumber) {
        try {
            button.setOnClickListener(it -> {
                playButtonSound();
                gameProgressLogic.setLaunchLevel(levelNumber, gameLevelRepository.getCountLevels());
                navigateToNextActivity();
            });
        } catch (Exception e) {
            Log.e(Constants.TAG, "Failed to setup level button click", e);
        }
    }

    /**
     * Создаёт список проинициализированных TextView для кнопок уровней
     * Генерирует имя ресурса по шаблону: "level" + номер уровня (начиная с 1)
     *
     * @return список проинициализированных TextView элементов для уровней
     */
    private List<TextView> initializeTextViewList() {
        return IntStream.range(0, gameLevelRepository.getCountLevels())
                .mapToObj(i -> (TextView) findViewById(initializeView("level", "", i + 1)))
                .collect(Collectors.toList());
    }

    /**
     * Устанавливает размер текста для кнопок с уровнями на основе размера текста кнопки "Назад"
     */
    private void updateTextSizeButtons() {
        var textSize = ((TextView) findViewById(R.id.btn_back)).getTextSize();
        updateTextSizeFixed(textSize, btnLevels);
    }

    /**
     * Установка отступов между элементами в рядах кнопок
     */
    private void updateMarginsForButtons() {
        var margin = btnLevels.get(1).getLeft() - btnLevels.get(0).getRight();
        Predicate<Integer> filter = index -> index != 0 && index % 5 == 0;
        updateTopMarginForTextViews(margin, filterByIndex(btnLevels, filter));
    }

    /**
     * Показ игрового поля
     */
    private void showLayout() {
        var layout = findViewById(R.id.buttons_container);
        layout.post(() -> {
            layout.setVisibility(View.VISIBLE);
            startActivity = false;
        });
    }
}
