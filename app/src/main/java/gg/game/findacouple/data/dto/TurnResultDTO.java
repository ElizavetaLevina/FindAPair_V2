package gg.game.findacouple.data.dto;

import gg.game.findacouple.data.enums.StatusGameEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TurnResultDTO {
    private Integer firstCard;
    private Integer secondCard;
    private StatusGameEnum statusGame;
}
