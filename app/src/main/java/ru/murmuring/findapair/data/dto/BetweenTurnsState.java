package ru.murmuring.findapair.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BetweenTurnsState {
    private Integer firstCardId;
    private boolean wasLastPairCorrect;
}
