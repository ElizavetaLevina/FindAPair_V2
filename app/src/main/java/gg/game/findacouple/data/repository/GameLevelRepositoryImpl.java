package gg.game.findacouple.data.repository;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executors;

import dagger.hilt.android.qualifiers.ApplicationContext;
import gg.game.findacouple.data.dto.GameLevelDTO;
import gg.game.findacouple.domain.repository.GameLevelRepository;
import gg.game.findacouple.domain.utils.Constants;

/**
 * Репозиторий для получения данных уровней из JSON-файла
 */
public class GameLevelRepositoryImpl implements GameLevelRepository {
    private final Context context;
    private boolean isSorted = false;
    private volatile List<GameLevelDTO> cachedLevels = null;
    private final Object lock = new Object();

    public GameLevelRepositoryImpl(@ApplicationContext Context context) {
        this.context = context;
        initialize();
    }

    /**
     * Инициализация кэша уровней в фоновом потоке
     * Загружает данные из JSON-файла
     * В случае ошибки кэширование произойдет при первом обращении к getLevelData() или getCountLevels()
     */
    private void initialize() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                getCachedLevels();
            } catch (Exception e) {
                Log.d(Constants.TAG, "Не удалось загрузить данные для уровней, они будут загружены при первом обращении.");
            }
        });
    }

    /**
     * Получения списка с DTO для каждого уровня
     *
     * @return список с DTO
     */
    private List<GameLevelDTO> getLevels() {
        final String FILE_NAME = "levels.json";
        try (InputStream inputStream = context.getAssets().open(FILE_NAME); InputStreamReader reader = new InputStreamReader(inputStream)) {

            Type type = new TypeToken<List<GameLevelDTO>>() {
            }.getType();
            List<GameLevelDTO> levels = new Gson().fromJson(reader, type);

            if (levels == null || levels.isEmpty())
                throw new RuntimeException("No levels found in " + FILE_NAME);

            return levels;
        } catch (Exception e) {
            Log.e(Constants.TAG, "FATAL: Cannot load levels from " + FILE_NAME, e);
            throw new RuntimeException("Cannot load game levels from " + FILE_NAME, e);
        }
    }

    /**
     * Получение кешированного списка с DTO для уровней
     *
     * @return кешированный список с DTO
     */
    private List<GameLevelDTO> getCachedLevels() {
        if (cachedLevels == null) {
            synchronized (lock) {
                if (cachedLevels == null)
                    cachedLevels = getLevels();
            }
        }

        return cachedLevels;
    }

    /**
     * Получение DTO с данными для текущего уровня
     *
     * @param level номер уровня
     * @return DTO с данными для уровня
     */
    @Override
    public GameLevelDTO getLevelData(int level) {
        List<GameLevelDTO> levels = getCachedLevels();
        if (level >= 1 && level <= levels.size()) {
            GameLevelDTO currentLevel = levels.get(level - 1);
            if (currentLevel.getLevel() == level)
                return currentLevel;
            else
                return findLevelAfterSorting(level);
        }
        return new GameLevelDTO(0, 0, Collections.emptyList());
    }

    /**
     * Сортирует кешированный список уровней и возвращает данные для указанного уровня
     * Вызывается, когда уровни в кеше находятся в неправильном порядке
     *
     * @param level номер уровня для поиска
     * @return DTO с данными уровня или объект по умолчанию если уровень не найден
     */
    private synchronized GameLevelDTO findLevelAfterSorting(int level) {
        if (!isSorted) {
            cachedLevels.sort(Comparator.comparingInt(GameLevelDTO::getLevel));
            isSorted = true;
        }

        GameLevelDTO currentLevel = cachedLevels.get(level - 1);
        if (currentLevel.getLevel() == level)
            return currentLevel;

        return new GameLevelDTO(0, 0, Collections.emptyList());
    }

    /**
     * Получение количества доступных уровней
     *
     * @return количество уровней
     */
    @Override
    public int getCountLevels() {
        return getCachedLevels().size();
    }
}