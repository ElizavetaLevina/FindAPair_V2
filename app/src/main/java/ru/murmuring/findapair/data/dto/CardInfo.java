package ru.murmuring.findapair.data.dto;

import ru.murmuring.findapair.data.enums.ConditionEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CardInfo {
    private int numberCard;
    private ConditionEnum statusCard;
}
