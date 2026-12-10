package ru.murmuring.findapair.data.enums;

public enum NameSoundEnum {
    BUTTON,
    BUTTON_BACK,
    CORRECT_PAIR,
    INCORRECT_PAIR;

    public float getVolume() {
        return switch (this) {
            case BUTTON -> 1f;
            case BUTTON_BACK -> 0.8f;
            case CORRECT_PAIR -> 0.4f;
            case INCORRECT_PAIR -> 0.6f;
        };
    }
}
