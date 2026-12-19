package com.szewczus.portfolio.experience;

import jakarta.persistence.Embeddable;

/** A text in English with an optional Polish translation. */
@Embeddable
public record LocalizedText(String en, String pl) {

    public String polishOrEnglish() {
        return pl == null || pl.isBlank() ? en : pl;
    }
}
