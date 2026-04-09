package gg.game.findacouple.data.dto;

import gg.game.findacouple.data.enums.ConditionEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CardInfo {
    private int numberCard;
    private ConditionEnum statusCard;
}
