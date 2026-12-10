package ru.murmuring.findapair.domain.logic;

import javax.inject.Inject;
import ru.murmuring.findapair.domain.repository.GameProgressRepository;

public class GameProgressLogic {
    private final GameProgressRepository gameProgressRepository;

    @Inject
    GameProgressLogic(GameProgressRepository gameProgressRepository) {
        this.gameProgressRepository = gameProgressRepository;
    }

    /**
     * Возвращает номер уровня для запуска
     * @return номер уровня
     */
    public int getLaunchLevel(int countLevels) {
        return Math.max(1, Math.min(gameProgressRepository.getLaunchLevel(), countLevels));
    }

    /**
     * Сохраняет номер уровня для запуска
     * Гарантирует, что запускаемый уровень не может быть больше последнего доступного
     * Используется когда nextLevel может превышать maxLevel (например, после прохождения последнего уровня)
     *
     * @param nextLevel следующий уровень
     * @param maxLevel последний доступный уровень
     */
    public void setLaunchLevel(int nextLevel, int maxLevel) {
        gameProgressRepository.setLaunchLevel(Math.max(1, Math.min(nextLevel, maxLevel)));
    }

    /**
     * Возвращает номер максимально достигнутого уровня
     * @return номер уровня
     */
    public int getMaxReachedLevel() {
        return gameProgressRepository.getMaxReachedLevel();
    }

    /**
     * Возвращает счёт игрока
     * @return счёт
     */
    public int getScore() {
        return gameProgressRepository.getScore();
    }

    /** Сохраняет победу и открывает следующий уровень, в том числе будущий. */
    public void completeLevel(int currentLevel, int countLevels, int earnedScore) {
        int nextLevel = currentLevel + 1;
        gameProgressRepository.saveVictory(Math.min(nextLevel, countLevels), nextLevel, earnedScore);
    }
}
