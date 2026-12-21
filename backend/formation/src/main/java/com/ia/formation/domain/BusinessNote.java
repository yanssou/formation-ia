package com.ia.formation.domain;

import java.util.Objects;

public record BusinessNote(
    String content
) {
    public BusinessNote {
        Objects.requireNonNull(content, "La note ne peut être nulle.");
        if(content.isBlank()) throw new IllegalArgumentException("La note ne peut être vide.");
    }
}
