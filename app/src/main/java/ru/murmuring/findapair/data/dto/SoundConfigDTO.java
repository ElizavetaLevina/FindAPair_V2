package ru.murmuring.findapair.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SoundConfigDTO {
    private int resId;
    private float volume;
    private int priority;

    public SoundConfigDTO(int resId, float volume) {
        this(resId, volume, 1);
    }
}