package com.ia.formation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BusinessNoteTest {

    @Test
    void accepte_un_contenu() {
        var note = new BusinessNote("La réunion passe de mardi à jeudi.");

        assertThat(note.content()).isEqualTo("La réunion passe de mardi à jeudi.");
    }

    @Test
    void refuse_un_contenu_null() {
        assertThatThrownBy(() -> new BusinessNote(null))
            .isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\n\t"})
    void refuse_un_contenu_vide(String contenuVide) {
        assertThatThrownBy(() -> new BusinessNote(contenuVide))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
