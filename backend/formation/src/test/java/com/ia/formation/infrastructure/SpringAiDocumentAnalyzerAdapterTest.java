package com.ia.formation.infrastructure;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.ia.formation.domain.BusinessNote;
import com.ia.formation.domain.DocumentAnalysisException;
import com.ia.formation.domain.RiskLevel;

/**
 * Teste le vrai adaptateur Spring AI face à un FAUX Ollama (WireMock).
 * WireMock est un petit serveur HTTP local qui répond ce qu'on lui dicte :
 * on peut donc simuler une bonne réponse, un JSON cassé ou un LLM trop lent,
 * sans réseau, sans modèle, et avec un résultat identique à chaque lancement.
 */
@SpringBootTest(properties = {
    "spring.ai.retry.max-attempts=1",          // pas de nouvelle tentative : tests rapides
    "spring.http.clients.read-timeout=1s"      // timeout court pour le test de lenteur
})
class SpringAiDocumentAnalyzerAdapterTest {

    // Démarré avant Spring, pour que l'adaptateur appelle ce faux Ollama
    static final WireMockServer fauxOllama = new WireMockServer(options().dynamicPort());
    static {
        fauxOllama.start();
    }

    @DynamicPropertySource
    static void pointerVersLeFauxOllama(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.ollama.base-url", fauxOllama::baseUrl);
    }

    @AfterAll
    static void arreterLeFauxOllama() {
        fauxOllama.stop();
    }

    @Autowired
    SpringAiDocumentAnalyzerAdapter adapter;

    private final BusinessNote note = new BusinessNote("Le fournisseur Durand annonce 3 semaines de retard.");

    @BeforeEach
    void oublierLesReponsesPrecedentes() {
        fauxOllama.resetAll();
    }

    /** Dicte au faux Ollama le texte que le "LLM" va répondre. */
    private void leLlmRepond(String texteDuLlm) {
        String texteEchappe = texteDuLlm.replace("\\", "\\\\").replace("\"", "\\\"");
        fauxOllama.stubFor(post(urlEqualTo("/api/chat")).willReturn(aResponse()
            .withHeader("Content-Type", "application/json")
            .withBody("""
                {"model":"qwen2.5:3b","message":{"role":"assistant","content":"%s"},
                 "done":true,"done_reason":"stop","prompt_eval_count":600,"eval_count":90}
                """.formatted(texteEchappe))));
    }

    @Test
    void transforme_la_reponse_du_llm_en_fiche_du_domaine() {
        leLlmRepond("""
            {"summary":"Retard de livraison.","riskLevel":"MEDIUM","attentionPoints":["3 semaines de retard"]}""");

        var fiche = adapter.analyzeDocument(note);

        assertThat(fiche.summary()).isEqualTo("Retard de livraison.");
        assertThat(fiche.riskLevel()).isEqualTo(RiskLevel.MEDIUM);
        assertThat(fiche.attentionPoints()).containsExactly("3 semaines de retard");
    }

    @Test
    void envoie_le_texte_de_la_note_au_llm() {
        leLlmRepond("""
            {"summary":"Retard de livraison.","riskLevel":"LOW","attentionPoints":[]}""");

        adapter.analyzeDocument(note);

        fauxOllama.verify(postRequestedFor(urlEqualTo("/api/chat"))
            .withRequestBody(containing("Le fournisseur Durand annonce 3 semaines de retard.")));
    }

    @Test
    void un_json_coupe_devient_une_erreur_d_analyse() {
        leLlmRepond("""
            {"summary":"Retard de livraison.","riskLevel":"MEDIUM","attentionPoints":["3 semaines\"""");

        assertThatThrownBy(() -> adapter.analyzeDocument(note))
            .isInstanceOf(DocumentAnalysisException.class)
            .hasCauseInstanceOf(RuntimeException.class);
    }

    @Test
    void une_fiche_incoherente_devient_une_erreur_d_analyse() {
        // HIGH sans point d'attention : le JSON est valide, mais le domaine le refuse
        leLlmRepond("""
            {"summary":"Retard de livraison.","riskLevel":"HIGH","attentionPoints":[]}""");

        assertThatThrownBy(() -> adapter.analyzeDocument(note))
            .isInstanceOf(DocumentAnalysisException.class)
            .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void un_llm_trop_lent_devient_une_erreur_d_analyse() {
        // Une réponse VALIDE, mais qui arrive après 2 s, au-delà du timeout de 1 s :
        // si l'analyse échoue, ce ne peut être qu'à cause de la lenteur
        fauxOllama.stubFor(post(urlEqualTo("/api/chat")).willReturn(aResponse()
            .withHeader("Content-Type", "application/json")
            .withBody("""
                {"model":"qwen2.5:3b","message":{"role":"assistant","content":"{\\"summary\\":\\"Retard.\\",\\"riskLevel\\":\\"LOW\\",\\"attentionPoints\\":[]}"},"done":true}
                """)
            .withFixedDelay(2_000)));

        assertThatThrownBy(() -> adapter.analyzeDocument(note))
            .isInstanceOf(DocumentAnalysisException.class)
            .hasRootCauseInstanceOf(io.netty.handler.timeout.ReadTimeoutException.class);
    }
}
