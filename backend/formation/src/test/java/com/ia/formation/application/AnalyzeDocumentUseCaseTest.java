package com.ia.formation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ia.formation.domain.BusinessNote;
import com.ia.formation.domain.DocumentAnalysisException;
import com.ia.formation.domain.DocumentAnalyzerPort;
import com.ia.formation.domain.DocumentSummary;
import com.ia.formation.domain.RiskLevel;

class AnalyzeDocumentUseCaseTest {

    /**
     * Fake : une fausse implémentation du port, écrite à la main.
     * Elle remplace le LLM : réponse immédiate, toujours la même, sans réseau.
     */
    static class FakeDocumentAnalyzer implements DocumentAnalyzerPort {

        BusinessNote noteRecue;                       // garde la note qu'on lui a envoyée
        DocumentSummary ficheARenvoyer = new DocumentSummary(
            "Retard fournisseur de 3 semaines.", RiskLevel.MEDIUM, List.of("3 semaines de retard"));
        RuntimeException erreurALancer;               // si rempli, il est lancé

        @Override
        public DocumentSummary analyzeDocument(BusinessNote businessNote) {
            noteRecue = businessNote;
            if (erreurALancer != null) {
                throw erreurALancer;
            }
            return ficheARenvoyer;
        }
    }

    private final FakeDocumentAnalyzer analyzer = new FakeDocumentAnalyzer();
    private final AnalyzeDocumentUseCase useCase = new AnalyzeDocumentUseCase(analyzer);
    private final BusinessNote note = new BusinessNote("Le fournisseur Durand annonce 3 semaines de retard.");

    @Test
    void renvoie_la_fiche_produite_par_l_analyseur() {
        var fiche = useCase.analyze(note);

        assertThat(fiche).isSameAs(analyzer.ficheARenvoyer);
    }

    @Test
    void transmet_la_note_telle_quelle_a_l_analyseur() {
        useCase.analyze(note);

        assertThat(analyzer.noteRecue).isSameAs(note);
    }

    @Test
    void laisse_remonter_l_erreur_d_analyse() {
        var erreur = new DocumentAnalysisException("LLM indisponible", new RuntimeException("timeout"));
        analyzer.erreurALancer = erreur;

        assertThatThrownBy(() -> useCase.analyze(note))
            .isSameAs(erreur);
    }
}
