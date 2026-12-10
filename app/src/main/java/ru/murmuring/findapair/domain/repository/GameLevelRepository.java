package ru.murmuring.findapair.domain.repository;

import ru.murmuring.findapair.data.dto.GameLevelDTO;

public interface GameLevelRepository {
    GameLevelDTO getLevelData(int level);
    int getCountLevels();
}
