package gg.game.findacouple.presenter.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.game_level);
        initializeApplication();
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
    private void setupLevelButtons() {
        List<TextView> btnLevels = initializeTextViewList();
        final int lastAvailableLevel = 90;//gameProgressLogic.getMaxReachedLevel();

        IntStream.range(0, btnLevels.size())
                .filter(item -> item < lastAvailableLevel)
                .forEach(item -> {
                    onClick(btnLevels.get(item), item + 1);
                    btnLevels.get(item).setText(String.format(Locale.getDefault(), "%d", item + 1));
                    btnLevels.get(item).setBackgroundResource(R.drawable.btn_level_style_normal);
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
     * Генерирует имя ресурса по шаблону: "textView" + номер уровня (начиная с 1)
     *
     * @return список проинициализированных TextView элементов для уровней
     */
    private List<TextView> initializeTextViewList() {
        return IntStream.range(0, gameLevelRepository.getCountLevels())
                .mapToObj(i -> (TextView) findViewById(initializeView("textView", "", i + 1)))
                .collect(Collectors.toList());
    }
}