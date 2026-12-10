package ru.murmuring.findapair.presenter.controllers;

import android.annotation.SuppressLint;
import android.content.Context;
import java.util.List;
import java.util.stream.Collectors;
import dagger.hilt.android.qualifiers.ApplicationContext;
import ru.murmuring.findapair.R;
import ru.murmuring.findapair.data.dto.GameLevelDTO;
import ru.murmuring.findapair.data.dto.TurnResultDTO;
import ru.murmuring.findapair.data.enums.NameSoundEnum;
import ru.murmuring.findapair.data.enums.StatusGameEnum;
import ru.murmuring.findapair.domain.logic.GameLogic;
import ru.murmuring.findapair.domain.repository.AudioManager;
import ru.murmuring.findapair.domain.repository.GameLevelRepository;

/**
 * Контроллер для управления игровым процессом
 * Координирует взаимодействие между UI, игровой логикой и аудио-менеджером
 */
public class GameController {
    private final Context context;
    private final GameLevelRepository gameLevelRepository;
    private final AudioManager audioManager;
    private GameLogic gameLogic = null;
    private GameLevelDTO levelDTO;
    private int level;

    /**
     * Конструктор контроллера
     * @param context контекст приложения
     * @param gameLevelRepository репозиторий для получения данных уровня
     * @param audioManager аудио менеджер
     */
    public GameController(@ApplicationContext Context context, GameLevelRepository gameLevelRepository, AudioManager audioManager) {
        this.context = context;
        this.gameLevelRepository = gameLevelRepository;
        this.audioManager = audioManager;
    }

    /**
     * Инициализирует игровой контроллер для указанного уровня
     * @param level номер уровня
     */
    public void initialize(int level) {
        this.level = level;
        gameLogic = new GameLogic(level, gameLevelRepository);
        levelDTO = gameLogic.getLevelDTO();
    }

    /**
     * Устанавливает строковое представления номера уровня
     * @return строка в формате "Уровень X"
     */
    public String getNameLevel() {
        return context.getString(R.string.level_name, level);
    }

    /**
     *  Возвращает id ресурса фона для рубашки карты
     * @return id ресурса
     */
    public int getBackgroundBackSide() {
        return initializeView("_fon", levelDTO.getSetNumber(), null);
    }

    /**
     * Определяет список id ресурсов для лицевых сторон карт
     * @return список id ресурсов
     */
    public List<Integer> getBackgroundsFrontSide() {
        return levelDTO
                .getNumberCardFrontSide()
                .stream()
                .map(item -> initializeView("_n", levelDTO.getSetNumber(), item))
                .collect(Collectors.toList());
    }

    /**
     * Генерирует id ресурса по заданным параметрам
     * Формат имени ресурса: "card{idFirst}{prefixSecond}{idSecond}"
     * @param prefixSecond второй префикс ("_fon" для рубашки, "_n" для лицевой стороны)
     * @param idFirst первый id (номер набора)
     * @param idSecond второй id (номер карты)
     * @return сгенерированный id ресурса
     */
    @SuppressLint("DiscouragedApi")
    private int initializeView(
            String prefixSecond,
            Integer idFirst,
            Integer idSecond
    ) {
        return context.getResources().getIdentifier(
                String.format("card%s%s%s", idFirst == null ? "" : idFirst, prefixSecond, idSecond == null ? "" : idSecond),
                "drawable",
                context.getPackageName()
        );
    }

    /**
     * Обработка нажатия на карту
     * Воспроизводит звук и делегирует обработку игровой логике
     * @param cardId id карты
     * @return результат хода
     */
    public TurnResultDTO onCardClick(int cardId) {
        TurnResultDTO result = gameLogic.onCardClick(cardId);
        if (result.getStatusGame() != StatusGameEnum.IGNORED)
            audioManager.playSound(NameSoundEnum.BUTTON);
        return result;
    }

    /**
     * Возвращает текущий счёт игрока
     * @return счёт
     */
    public int getScore() {
        return gameLogic.getScore();
    }

    /**
     * Возвращает количество уровней
     * @return количество уровней
     */
    public int getCountLevels() {
        return gameLevelRepository.getCountLevels();
    }

    /**
     * Возвращает общее количество карт
     * @return количество карт
     */
    public int getCountCard() {
        return levelDTO.getNumberCardFrontSide().size();
    }
}
