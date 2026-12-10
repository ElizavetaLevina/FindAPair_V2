package ru.murmuring.findapair.domain.repository;

public interface AudioPreferencesRepository {
    void set(boolean value);
    boolean get();
    void remove();
}
