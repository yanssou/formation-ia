package com.ia.formation;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

@AnalyzeClasses(packages = "com.ia.formation")
public class ArchitectureTest {
    
    @ArchTest
    static final ArchRule domain_ne_depend_pas_des_frameworks = 
        ArchRuleDefinition.noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "tools.jackson..", "com.fasterxml.."); //inanypackage -> une de ces conditions, andShould -> toutes les conditions doivent être réunies
}
