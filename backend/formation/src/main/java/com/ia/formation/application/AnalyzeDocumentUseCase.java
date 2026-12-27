package com.ia.formation.application;

import com.ia.formation.domain.BusinessNote;
import com.ia.formation.domain.DocumentAnalyzerPort;
import com.ia.formation.domain.DocumentSummary;

public class AnalyzeDocumentUseCase {

    private final DocumentAnalyzerPort documentAnalyzerPort;

    public AnalyzeDocumentUseCase(DocumentAnalyzerPort documentAnalyzerPort) {
        this.documentAnalyzerPort = documentAnalyzerPort;
    }

    public DocumentSummary analyze(BusinessNote businessNote) {
        return documentAnalyzerPort.analyzeDocument(businessNote);
    }
    
}
