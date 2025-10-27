package gg.game.findacouple.domain.repository;

import gg.game.findacouple.data.dto.GameLevelDTO;

public interface GameLevelRepository {
    GameLevelDTO getLevelData(int level);
    int getCountLevels();
}
