package gg.game.findacouple.domain.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import gg.game.findacouple.data.dto.BetweenTurnsState;
import gg.game.findacouple.data.dto.CardInfo;
import gg.game.findacouple.data.dto.GameLevelDTO;
import gg.game.findacouple.data.dto.TurnResultDTO;
import gg.game.findacouple.data.enums.ConditionEnum;
import gg.game.findacouple.data.enums.StatusGameEnum;
import gg.game.findacouple.domain.repository.GameLevelRepository;
import lombok.Getter;

/**
 * Класс логики игры
 * Управляет игровым процессом, проверкой ходов и отслеживанием прогресса
 */
public class GameLogic {
    private final int COUNT_CARD = 20;
    @Getter
    private final GameLevelDTO levelDTO;

    private final GameLevelRepository gameLevelRepository;
    private final List<CardInfo> cardsInfo = new ArrayList<>(COUNT_CARD);
    private final BetweenTurnsState betweenTurnsState = new BetweenTurnsState(null, true);
    private int score = 0;

    /**
     * Конструктор класса логики
     * @param level номер текущего уровня
     * @param gameLevelRepository репозиторий для получения данных уровня
     */
    public GameLogic(int level, GameLevelRepository gameLevelRepository) {
        this.gameLevelRepository = gameLevelRepository;
        this.levelDTO = gameLevelRepository.getLevelData(level);
        for (int item : levelDTO.getNumberCardFrontSide()) {
            cardsInfo.add(new CardInfo(item, item > 0 ? ConditionEnum.CLOSED : ConditionEnum.HIDDEN));
        }
    }

    /**
     * Возвращает текущий счёт
     * @return текущий счёт
     */
    public int getScore() {
        return score;
    }

    /**
     * Возвращает количество уровней
     * @return количество уровней
     */
    public int getCountLevels() {
        return gameLevelRepository.getCountLevels();
    }

    /**
     * Обработка нажатия на карту
     * Логика работы:
     *  - Заполнение данных о картах в результат хода
     *  - Обновление статусов карт (открыта/закрыта, скрываем правильные пары)
     *  - Сохранение состояния между ходами (сохранение/сброс id первой карты, сброс флага правильной пары при ошибке)
     *  - Определение статуса хода
     * @param cardId id нажатой карты
     * @return результат хода
     */
    public TurnResultDTO onCardClick(int cardId) {
        TurnResultDTO currentTurn = new TurnResultDTO(null, null, null);

        if (betweenTurnsState.getFirstCardId() == null) {
            currentTurn.setFirstCard(cardId);
        } else {
            currentTurn.setFirstCard(betweenTurnsState.getFirstCardId());
            currentTurn.setSecondCard(cardId);
        }

        updateCardInfo(currentTurn);
        currentTurn.setStatusGame(getStatusGame(currentTurn));
        updateBetweenTurnsState(currentTurn);

        return currentTurn;
    }

    /**
     * Проверяет, образуют ли две карты правильную пару
     * @param currentTurn результат текущего хода
     * @return результат проверки
     */
    private boolean isPairCorrect(TurnResultDTO currentTurn) {
        return cardsInfo.get(currentTurn.getFirstCard()).getNumberCard() ==
                cardsInfo.get(currentTurn.getSecondCard()).getNumberCard() &&
                cardsInfo.get(currentTurn.getFirstCard()) != cardsInfo.get(currentTurn.getSecondCard());
    }

    /**
     * Проверка на завершение уровня
     * @return результат проверки
     */
    private boolean isLevelCompleted() {
        return cardsInfo
                .stream()
                .allMatch(item -> item.getStatusCard() == ConditionEnum.HIDDEN);
    }

    /**
     * Определяет статус игры после хода
     * @param currentTurn результат текущего хода
     * @return статус игры
     */
    private StatusGameEnum getStatusGame(TurnResultDTO currentTurn) {
        if (currentTurn.getSecondCard() == null) return StatusGameEnum.ONE_CARD_OPENED;
        if (Objects.equals(currentTurn.getFirstCard(), currentTurn.getSecondCard())) return StatusGameEnum.SAME_CARD_CLICKED;
        if (isLevelCompleted()) return StatusGameEnum.WIN;
        if (isPairCorrect(currentTurn)) return StatusGameEnum.CORRECT_TURN;
        else return StatusGameEnum.INCORRECT_TURN;
    }

    /**
     * Обновляет состояние между ходами
     * @param currentTurn результат текущего хода
     */
    private void updateBetweenTurnsState(TurnResultDTO currentTurn) {
        if (betweenTurnsState.getFirstCardId() == null)
            betweenTurnsState.setFirstCardId(currentTurn.getFirstCard());
        else {
            betweenTurnsState.setFirstCardId(null);

            switch (currentTurn.getStatusGame()) {
                case CORRECT_TURN, WIN -> {
                    score += betweenTurnsState.isWasLastPairCorrect() ? 20 : 10;
                    betweenTurnsState.setWasLastPairCorrect(true);
                }
                case INCORRECT_TURN -> betweenTurnsState.setWasLastPairCorrect(false);
            }
        }
    }

    /**
     * Обновляет данные карт после хода:
     *  - Открывает/закрывает карты
     *  - Скрывает собранные пары
     * @param currentTurn результат текущего хода
     */
    private void updateCardInfo(TurnResultDTO currentTurn) {
        if (currentTurn.getSecondCard() == null) {
            cardsInfo.get(currentTurn.getFirstCard()).setStatusCard(ConditionEnum.OPENED);
            return;
        }

        ConditionEnum newStatus = isPairCorrect(currentTurn) ? ConditionEnum.HIDDEN : ConditionEnum.CLOSED;
        cardsInfo.get(currentTurn.getFirstCard()).setStatusCard(newStatus);
        cardsInfo.get(currentTurn.getSecondCard()).setStatusCard(newStatus);
    }
}
