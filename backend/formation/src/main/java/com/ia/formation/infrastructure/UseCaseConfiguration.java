package com.ia.formation.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ia.formation.application.AnalyzeDocumentUseCase;
import com.ia.formation.domain.DocumentAnalyzerPort;

@Configuration
public class UseCaseConfiguration {

    @Bean
    AnalyzeDocumentUseCase analyzeDocumentUseCase(DocumentAnalyzerPort documentAnalyzerPort) {
        return new AnalyzeDocumentUseCase(documentAnalyzerPort);
    }
    
}
