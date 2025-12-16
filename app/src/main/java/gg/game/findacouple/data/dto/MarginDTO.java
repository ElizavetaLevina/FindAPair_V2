package gg.game.findacouple.data.dto;

import lombok.Data;

@Data
public class MarginDTO {
    public int top;
    public int bottom;
    public int left;
    public int right;

    public MarginDTO(int top, int bottom, int left, int right) {
        this.top = top;
        this.bottom = bottom;
        this.left = left;
        this.right = right;
    }

    public static MarginDTO topMargin(int bottom) {
        return new MarginDTO(0, bottom, 0, 0);
    }

    public static MarginDTO rightMargin(int right) {
        return new MarginDTO(0, 0, 0, right);
    }

    public static MarginDTO horizontalPadding(int horizontalPadding) {
        return new MarginDTO(0, 0, horizontalPadding, horizontalPadding);
    }

    public static MarginDTO verticalPadding(int verticalPadding) {
        return new MarginDTO(verticalPadding, verticalPadding, 0, 0);
    }
}
