package com.escaque.backend.entity;

public enum NivelPreferido {
    FACIL(0, 1200), MEDIA(1200, 1350), DIFICIL(1350, 4000);

    private final int ratingMin;
    private final int ratingMax;

    NivelPreferido(int ratingMin, int ratingMax) {
        this.ratingMin = ratingMin;
        this.ratingMax = ratingMax;
    }

    public int getRatingMin() {
        return ratingMin;
    }

    public int getRatingMax() {
        return ratingMax;
    }

    public static NivelPreferido segunRating(double rating) {
        if (rating < MEDIA.ratingMin) {
            return FACIL;
        }
        return rating < DIFICIL.ratingMin ? MEDIA : DIFICIL;
    }
}
