package ru.murmuring.findapair.domain.utils;

import android.content.Context;
import android.util.DisplayMetrics;

import ru.murmuring.findapair.data.dto.MarginDTO;

public class ViewSpacingHelper {
    private final DisplayMetrics displayMetrics;

    public ViewSpacingHelper(Context context) {
        this.displayMetrics = context.getResources().getDisplayMetrics();
    }

    public MarginDTO bottomMargin(float percent) {
        int bottomMargin = calculateWidthPixels(percent);
        return MarginDTO.bottomMargin(bottomMargin);
    }

    public MarginDTO rightMargin(float percent) {
        int rightMargin = calculateWidthPixels(percent);
        return MarginDTO.rightMargin(rightMargin);
    }

    public MarginDTO topRightMargin(float percent) {
        int margin = calculateWidthPixels(percent);
        return MarginDTO.topRightMargin(margin, margin);
    }

    public MarginDTO topMargin(float percent) {
        int topMargin = calculateWidthPixels(percent);
        return MarginDTO.topMargin(topMargin);
    }

    public MarginDTO horizontalPadding(float percent) {
        int horizontalPadding = calculateWidthPixels(percent);
        return MarginDTO.horizontalPadding(horizontalPadding);
    }

    private int calculateWidthPixels(float percent) {
        return Math.round(displayMetrics.widthPixels * percent);
    }

    private int calculateHeightPixels(float percent) {
        return Math.round(displayMetrics.heightPixels * percent);
    }
}
