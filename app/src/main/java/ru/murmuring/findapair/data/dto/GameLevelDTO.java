package ru.murmuring.findapair.data.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GameLevelDTO {
    @SerializedName("level")
    private int level;
    @SerializedName("setNumber")
    private int setNumber;
    @SerializedName("numberCardFrontSide")
    private List<Integer> numberCardFrontSide;
}