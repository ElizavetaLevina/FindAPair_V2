package gg.game.findacouple.presenter.activities;

import static android.view.View.VISIBLE;

import android.animation.AnimatorSet;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import gg.game.findacouple.R;
import gg.game.findacouple.data.dto.TurnResultDTO;
import gg.game.findacouple.data.enums.NameSoundEnum;
import gg.game.findacouple.data.enums.SideEnum;
import gg.game.findacouple.data.enums.StatusGameEnum;
import gg.game.findacouple.domain.logic.GameProgressLogic;
import gg.game.findacouple.domain.managers.AnimationManager;
import gg.game.findacouple.domain.managers.DialogManager;
import gg.game.findacouple.presenter.controllers.GameController;

/**
 * Активити для игры.
 * Основные функции:
 * - Управление игровым процессом и UI
 * - Обработка пользовательского ввода (нажатия карт, кнопок)
 * - Взаимодействие с игровым контроллером
 * - Управление звуками и музыкой
 * - Навигация между экранами
 */
@AndroidEntryPoint
public class GameActivity extends BaseActivity {
    private static final int FLIP_DELAY = 800;
    private static final int START_DELAY = 2000;
    private static final int CARD_CAMERA_DISTANCE = 8000;
    private static final float MARGIN_RATIO = 0.02f;
    private static final float PADDING_RATIO = 0.02f;
    private static final float TEXT_SIZE_RATIO = 0.5f;
    private static final float LEVEL_TEXT_HEIGHT_RATIO = 0.22f;
    private static final float SCORE_TEXT_HEIGHT_RATIO = 0.18f;
    private static final float SCORE_GAP_WIDTH_RATIO = 0.015f;

    @Inject
    DialogManager dialogManager;
    @Inject
    AnimationManager animationManager;
    @Inject
    GameProgressLogic gameProgressLogic;
    @Inject
    GameController controller;

    private Handler handler;
    private boolean openCard = false;
    private int currentLevel;

    private List<ImageView> cardsFront = new ArrayList<>();
    private List<ImageView> cardsBack = new ArrayList<>();
    private List<Integer> backgroundsCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.game);
        initializeApplication();
    }

    @Override
    public void onDestroy() {
        animationManager.cancelAllAnimations();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    void navigateToBackActivity() {
        navigateTo(LevelChoiceActivity.class);
    }

    /**
     * Переход на следующий уровень или в меню выбора уровней
     * Если текущий уровень последний - переход в меню, иначе на следующий уровень
     */
    @Override
    void navigateToNextActivity() {
        Class<?> cls = currentLevel == controller.getCountLevels() ? LevelChoiceActivity.class : GameActivity.class;
        navigateTo(cls);
    }

    @Override
    protected void initializeApplication() {
        super.initializeApplication();
        initializeGameBoard();
        View board = findViewById(R.id.cards_container);
        board.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                board.getViewTreeObserver().removeOnPreDrawListener(this);
                updateTextSizeForInterface();
                updateLeftMarginsForCards();
                board.setVisibility(VISIBLE);
                startLevel();
                return false;
            }
        });
    }

    /**
     * Инициализация views игрового поля
     */
    private void initializeGameBoard() {
        handler = new Handler(Looper.getMainLooper());
        currentLevel = gameProgressLogic.getLaunchLevel();

        controller.initialize(currentLevel);

        ((TextView) findViewById(R.id.number_level)).setText(controller.getNameLevel());

        cardsFront = initializeImageViewList("");
        cardsBack = initializeImageViewList("_background");

        backgroundsCard = controller.getBackgroundsFrontSide();

        for (int i = 0; i < backgroundsCard.size(); i++) {
            boolean visible = backgroundsCard.get(i) != 0;

            if (visible) {
                int id = i;
                cardsFront.get(i).setOnClickListener(view -> onClickCard(id));
                cardsFront.get(i).setImageResource(backgroundsCard.get(i));
            } else
                cardsFront.get(i).setVisibility(View.INVISIBLE);
        }
    }

    /**
     * Инициализирует список ImageView для карточек
     *
     * @param prefixSecond второй префикс для ID view (для рубашки "_background", а для лицевой стороны - "")
     * @return список инициализированных ImageView
     */
    private List<ImageView> initializeImageViewList(
            String prefixSecond
    ) {
        int countCard = controller.getCountCard();
        return IntStream.range(0, countCard)
                .mapToObj(i -> (ImageView) findViewById(initializeView("card", prefixSecond, i + 1)))
                .collect(Collectors.toList());
    }

    /**
     * Начало уровня: лицевая сторона карт видна, через задержку карты переворачиваются рубашкой вверх
     */
    private void startLevel() {
        handler.postDelayed(this::flippingAllCards, START_DELAY);
    }

    /**
     * Переворот всех карт рубашкой вверх с установкой расстояния камеры для 3D-анимации переворота
     * Большее значение = менее выраженная перспектива
     */
    private void flippingAllCards() {
        final float scale = getResources()
                .getDisplayMetrics()
                .density;
        int cardBack = controller.getBackgroundBackSide();

        for (int i = 0; i < backgroundsCard.size(); i++) {
            if (backgroundsCard.get(i) != 0) {
                cardsBack.get(i).setVisibility(VISIBLE);
                cardsBack.get(i).setImageResource(cardBack);
                cardsBack.get(i).setCameraDistance(CARD_CAMERA_DISTANCE * scale);
                cardsFront.get(i).setCameraDistance(CARD_CAMERA_DISTANCE * scale);
                flippingCard(SideEnum.BACK_SIDE, i);
            }
        }
        openCard = true;
    }

    /**
     * Обработка нажатия на карту
     * Логика работы:
     * - Получение DTO результата нажатия карты
     * - Обработка в зависимости от полученного статуса игры
     *
     * @param cardId id нажатой карты
     */
    private void onClickCard(int cardId) {
        if (!openCard) return;

        TurnResultDTO result = controller.onCardClick(cardId);

        switch (result.getStatusGame()) {
            case ONE_CARD_OPENED -> flippingCard(SideEnum.FRONT_SIDE, cardId);
            case SAME_CARD_CLICKED -> flippingCard(SideEnum.BACK_SIDE, result.getSecondCard());
            case CORRECT_TURN, WIN -> executeCardTurn(result, () -> handleCorrectTurn(result));
            case INCORRECT_TURN -> executeCardTurn(result, () -> handleIncorrectTurn(result));
        }
    }

    /**
     * Выполняет анимацию и логику хода с двумя картами:
     * - Открывает вторую карту
     * - Блокирует взаимодействие на время анимации
     * - Выполняет логику хода через задержку
     * - Разблокирует взаимодействие
     *
     * @param result    DTO с результатом хода
     * @param turnLogic колбэк для логики хода
     */
    private void executeCardTurn(TurnResultDTO result, Runnable turnLogic) {
        flippingCard(SideEnum.FRONT_SIDE, result.getSecondCard());
        openCard = false;
        handler.postDelayed(() -> {
            if (!isDestroyed() && !isFinishing()) {
                turnLogic.run();
                openCard = true;
            }
        }, FLIP_DELAY);
    }

    /**
     * Обрабатывает совпавшую пару карт:
     * - Воспроизводит звуковой эффект
     * - Обновляет счёт игрока
     * - Скрывает совпавшую пару карт
     * - При завершении уровня сохраняет прогресс и показывает диалог
     *
     * @param result DTO с результатом хода
     */
    private void handleCorrectTurn(TurnResultDTO result) {
        audioManager.playSound(NameSoundEnum.CORRECT_PAIR);
        setScore();
        hideCard(result.getFirstCard());
        hideCard(result.getSecondCard());

        if (result.getStatusGame() == StatusGameEnum.WIN) {
            savingData();
            createAndShowEndDialog();
        }
    }

    /**
     * Обрабатывает несовпавшую пару карт:
     * - Воспроизводит звуковой эффект
     * - Переворачивает обе карты рубашкой вверх
     *
     * @param result DTO с результатом хода
     */
    private void handleIncorrectTurn(TurnResultDTO result) {
        audioManager.playSound(NameSoundEnum.INCORRECT_PAIR);
        flippingCard(SideEnum.BACK_SIDE, result.getFirstCard());
        flippingCard(SideEnum.BACK_SIDE, result.getSecondCard());
    }

    /**
     * Переворот карты (на лицевую сторону или рубашку)
     *
     * @param sideEnum на какую сторону перевернуть
     * @param id       id карты
     */
    private void flippingCard(SideEnum sideEnum, int id) {
        boolean isFrontSide = sideEnum == SideEnum.FRONT_SIDE;

        AnimatorSet frontAnim = animationManager.getFrontAnim();
        AnimatorSet backAnim = animationManager.getBackAnim();

        ImageView cardFront = isFrontSide ? cardsBack.get(id) : cardsFront.get(id);
        ImageView cardBack = isFrontSide ? cardsFront.get(id) : cardsBack.get(id);

        frontAnim.setTarget(cardFront);
        backAnim.setTarget(cardBack);

        frontAnim.start();
        backAnim.start();
    }

    /**
     * Скрытие карты (лицевой стороны и рубашки)
     *
     * @param idCard id карты
     */
    private void hideCard(int idCard) {
        cardsFront.get(idCard).setVisibility(View.INVISIBLE);
        cardsBack.get(idCard).setVisibility(View.INVISIBLE);
    }

    /**
     * Обновление счёта, полученного из контроллера
     */
    private void setScore() {
        ((TextView) findViewById(R.id.score)).setText(String.valueOf(controller.getScore()));
    }

    /**
     * Сохранение результата: максимальный достигнутый уровень, следующий запускаемый уровень, счёт игрока
     */
    private void savingData() {
        gameProgressLogic.setMaxReachedLevel(currentLevel + 1);
        gameProgressLogic.setLaunchLevel(currentLevel + 1, controller.getCountLevels());
        gameProgressLogic.setScore(controller.getScore());
    }

    /**
     * Создаёт диалоговое окно конца уровня, настраивает размеры текста, отступов и отображает его
     */
    private void createAndShowEndDialog() {
        var dialog = dialogManager.createEndLevelDialog(
                controller.getScore(),
                () -> {
                    playButtonSound();
                    navigateToNextActivity();
                },
                () -> {
                    playBackSound();
                    navigateToBackActivity();
                }
        );

        dialog.findViewById(R.id.container).post(() -> {
            updateTopRightMargin(MARGIN_RATIO, dialog.findViewById(R.id.btn_close));
            updateTextSize(TEXT_SIZE_RATIO, dialog.findViewById(R.id.text_score), dialog.findViewById(R.id.score), dialog.findViewById(R.id.btn_continue));
            updateRightMargin(MARGIN_RATIO, dialog.findViewById(R.id.text_score));
            updateHorizontalPadding(PADDING_RATIO, dialog.findViewById(R.id.btn_continue));
        });

        dialog.show();
    }

    /**
     * Размер текста зависит от высоты шапки, промежуток перед счётом — от её ширины.
     */
    private void updateTextSizeForInterface() {
        View header = findViewById(R.id.top_container);
        TextView scoreLabel = findViewById(R.id.text_score);
        updateTextSizeFixed(header.getHeight() * LEVEL_TEXT_HEIGHT_RATIO, (TextView) findViewById(R.id.number_level));
        updateTextSizeFixed(header.getHeight() * SCORE_TEXT_HEIGHT_RATIO, scoreLabel, findViewById(R.id.score));
        scoreLabel.setPaddingRelative(0, 0, Math.round(header.getWidth() * SCORE_GAP_WIDTH_RATIO), 0);
    }

    /**
     * Установка отступов между картами в строке
     */
    private void updateLeftMarginsForCards() {
        var margin = cardsFront.get(4).getTop() - cardsFront.get(0).getBottom();
        Predicate<Integer> filter = index -> index % 4 != 0;

        updateLeftMarginForTextViews(margin, filterByIndex(cardsBack, filter));
        updateLeftMarginForTextViews(margin, filterByIndex(cardsFront, filter));
    }

}
