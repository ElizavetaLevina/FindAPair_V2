package ru.murmuring.findapair.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MarginDTO {
    public int top;
    public int bottom;
    public int left;
    public int right;

    public static MarginDTO bottomMargin(int bottom) {
        return new MarginDTO(0, bottom, 0, 0);
    }

    public static MarginDTO topRightMargin(int top, int right) {
        return new MarginDTO(top, 0, 0, right);
    }

    public static MarginDTO rightMargin(int right) {
        return new MarginDTO(0, 0, 0, right);
    }

    public static MarginDTO topMargin(int top) {
        return new MarginDTO(top, 0, 0, 0);
    }

    public static MarginDTO horizontalPadding(int horizontalPadding) {
        return new MarginDTO(0, 0, horizontalPadding, horizontalPadding);
    }

    public static MarginDTO verticalPadding(int verticalPadding) {
        return new MarginDTO(verticalPadding, verticalPadding, 0, 0);
    }
}
