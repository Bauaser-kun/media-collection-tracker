package com.mediacollectiontracker.provider.mal;

public enum AnimeSeason {
    WINTER("winter"),
    SPRING("spring"),
    SUMMER("summer"),
    FALL("fall");

    private final String malValue;

    AnimeSeason(String malValue) {
        this.malValue = malValue;
    }

    public String malValue() {
        return malValue;
    }
}
