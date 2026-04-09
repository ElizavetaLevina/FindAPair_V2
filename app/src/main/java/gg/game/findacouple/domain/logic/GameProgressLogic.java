package gg.game.findacouple.domain.logic;

import javax.inject.Inject;
import gg.game.findacouple.domain.repository.GameProgressRepository;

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
    public int getLaunchLevel() {
        return gameProgressRepository.getLaunchLevel();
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
        gameProgressRepository.setLaunchLevel(Math.min(nextLevel, maxLevel));
    }

    /**
     * Возвращает номер максимально достигнутого уровня
     * @return номер уровня
     */
    public int getMaxReachedLevel() {
        return gameProgressRepository.getMaxReachedLevel();
    }

    /**
     * Сохраняет номер максимально достигнутого уровня
     * Гарантирует что, максимально достигнутый уровень не может быть меньше ранее сохранённого
     * Используется когда игрок закончил уже ранее пройденный уровень
     *
     * @param currentLevel текущий уровень, который был завершён
     */
    public void setMaxReachedLevel(int currentLevel) {
        int savedMaxReachedLevel = getMaxReachedLevel();
        gameProgressRepository.setMaxReachedLevel(Math.max(currentLevel, savedMaxReachedLevel));
    }

    /**
     * Возвращает счёт игрока
     * @return счёт
     */
    public int getScore() {
        return gameProgressRepository.getScore();
    }

    /**
     * Сохраняет счёт игрока
     * @param value счёт
     */
    public void setScore(int value) {
        gameProgressRepository.setScore((getScore() + value));
    }
}
