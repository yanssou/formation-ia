package com.ia.formation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class DocumentSummaryTest {

    private static final String SUMMARY = "Le fournisseur Durand a 3 semaines de retard.";
    private static final List<String> POINTS = List.of("Pénalités à réclamer avant le 15 janvier");

    @Test
    void accepte_une_fiche_complete() {
        var fiche = new DocumentSummary(SUMMARY, RiskLevel.HIGH, POINTS);

        assertThat(fiche.summary()).isEqualTo(SUMMARY);
        assertThat(fiche.riskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(fiche.attentionPoints()).isEqualTo(POINTS);
    }

    @Test
    void refuse_un_resume_null() {
        assertThatThrownBy(() -> new DocumentSummary(null, RiskLevel.LOW, POINTS))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("résumé");
    }

    // Le même test est lancé une fois par valeur
    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\n\t"})
    void refuse_un_resume_vide(String resumeVide) {
        assertThatThrownBy(() -> new DocumentSummary(resumeVide, RiskLevel.LOW, POINTS))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void refuse_un_niveau_de_risque_null() {
        assertThatThrownBy(() -> new DocumentSummary(SUMMARY, null, POINTS))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("niveau de risque");
    }

    @Test
    void refuse_une_liste_null() {
        assertThatThrownBy(() -> new DocumentSummary(SUMMARY, RiskLevel.LOW, null))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("points d'attention");
    }

    @Test
    void refuse_un_risque_eleve_sans_point_d_attention() {
        assertThatThrownBy(() -> new DocumentSummary(SUMMARY, RiskLevel.HIGH, List.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @EnumSource(value = RiskLevel.class, names = {"LOW", "MEDIUM"})
    void accepte_les_autres_niveaux_sans_point_d_attention(RiskLevel niveau) {
        var fiche = new DocumentSummary(SUMMARY, niveau, List.of());

        assertThat(fiche.attentionPoints()).isEmpty();
    }

    @Test
    void ne_change_pas_quand_la_liste_d_origine_est_modifiee() {
        var listeOrigine = new ArrayList<>(POINTS);
        var fiche = new DocumentSummary(SUMMARY, RiskLevel.LOW, listeOrigine);

        listeOrigine.add("ajouté après coup");

        assertThat(fiche.attentionPoints()).isEqualTo(POINTS);
    }

    @Test
    void ne_permet_pas_de_modifier_la_liste_de_la_fiche() {
        var fiche = new DocumentSummary(SUMMARY, RiskLevel.LOW, new ArrayList<>(POINTS));

        assertThatThrownBy(() -> fiche.attentionPoints().add("intrus"))
            .isInstanceOf(UnsupportedOperationException.class);
    }
}
