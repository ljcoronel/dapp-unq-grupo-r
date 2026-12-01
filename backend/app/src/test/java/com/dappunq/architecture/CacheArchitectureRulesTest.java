package com.dappunq.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.core.importer.ImportOption;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.dappunq",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class CacheArchitectureRulesTest {
    @ArchTest
    static final ArchRule domainIsIndependentFromCacheFrameworks =
            noClasses()
                    .that().resideInAPackage("com.dappunq.model..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework.cache..",
                            "javax.cache..",
                            "org.ehcache.."
                    )
                    .because("Los modelos de dominio no deben depender de infraestructura de caché");
}
