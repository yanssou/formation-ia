package com.ia.formation.infrastructure;

import org.springframework.web.bind.annotation.RestController;

import com.ia.formation.application.AnalyzeDocumentUseCase;
import com.ia.formation.domain.BusinessNote;
import com.ia.formation.domain.DocumentSummary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
public class AnalysisController {

    record AnalyzeRequest(
        @NotBlank(message = "Le contenu de la note ne peut être vide.")
        String content
    ) {}

    private final AnalyzeDocumentUseCase useCase;

    AnalysisController(AnalyzeDocumentUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/api/analyses")
    public DocumentSummary analyzeDocument(@Valid @RequestBody AnalyzeRequest request) {
        return useCase.analyze(new BusinessNote(request.content));
    }
    
    
}
