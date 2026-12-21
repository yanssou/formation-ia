package com.ia.formation.domain;

import java.util.List;
import java.util.Objects;

public record DocumentSummary (
    String summary,
    RiskLevel riskLevel,
    List<String> attentionPoints
) {
    public DocumentSummary {
        Objects.requireNonNull(summary, "Le résumé ne peut pas être nul");
        Objects.requireNonNull(riskLevel, "Le niveau de risque ne peut pas être nul");
        Objects.requireNonNull(attentionPoints, "La liste des points d'attention ne peut pas être nulle");
        if(summary.isBlank()) throw new IllegalArgumentException("Le résumé ne peut pas être vide.");
        if(riskLevel.equals(RiskLevel.HIGH) && attentionPoints.isEmpty()) throw new IllegalArgumentException("Une liste de points d'attention ne peut être vide lorsque le risque est élevé.");
        attentionPoints = List.copyOf(attentionPoints);
    }
}
