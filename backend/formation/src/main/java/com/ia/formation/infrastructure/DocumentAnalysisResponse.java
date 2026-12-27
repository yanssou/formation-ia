package com.ia.formation.infrastructure;

import java.util.List;

import com.ia.formation.domain.RiskLevel;

record DocumentAnalysisResponse(
    String summary,
    RiskLevel riskLevel,
    List<String> attentionPoints
) {}
