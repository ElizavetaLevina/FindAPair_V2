package ru.murmuring.findapair.data.dto;

import ru.murmuring.findapair.data.enums.StatusGameEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TurnResultDTO {
    private Integer firstCard;
    private Integer secondCard;
    private StatusGameEnum statusGame;
}
