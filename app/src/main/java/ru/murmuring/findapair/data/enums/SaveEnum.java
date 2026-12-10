package ru.murmuring.findapair.data.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SaveEnum {
    MUSIC("Music"),
    SOUND_EFFECT("SoundEffect"),
    LEVEL("Level"),
    LEVEL_OPEN("LevelOpen"),
    TOTAL_SCORE("TotalScore");

    private final String key;
}
