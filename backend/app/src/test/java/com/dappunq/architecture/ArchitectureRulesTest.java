package com.dappunq.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.dappunq",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule domainDoesNotDependOnOtherApplicationLayers =
            noClasses()
                    .that().resideInAPackage("com.dappunq.model..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..controller..",
                            "..dto..",
                            "..service..",
                            "..persistence..",
                            "..adapter..",
                            "..security..",
                            "..config.."
                    )
                    .because("Regla US1: todo tipo del dominio debe permanecer aislado de las otras capas");

    @ArchTest
    static final ArchRule domainDoesNotDependOnFrameworks =
            noClasses()
                    .that().resideInAPackage("com.dappunq.model..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "jakarta.persistence..",
                            "org.springframework.."
                    )
                    .because("Regla US1: el dominio no puede acoplarse a Jakarta Persistence ni Spring");

    @ArchTest
    static final ArchRule servicesHaveExpectedSuffix =
            classes()
                    .that().resideInAPackage("com.dappunq.service..")
                    .and().areTopLevelClasses()
                    .should().haveSimpleNameEndingWith("Service")
                    .orShould().haveSimpleNameEndingWith("ServiceImpl")
                    .because("Regla US2: servicios top-level deben terminar en Service o ServiceImpl");

    @ArchTest
    static final ArchRule entitiesResideInPersistence =
            classes()
                    .that().areAnnotatedWith(Entity.class)
                    .should().resideInAPackage("com.dappunq.persistence..")
                    .because("Regla US2: las entidades JPA deben residir en com.dappunq.persistence");

    @ArchTest
    static final ArchRule entitiesHaveEntitySuffix =
            classes()
                    .that().areAnnotatedWith(Entity.class)
                    .should().haveSimpleNameEndingWith("Entity")
                    .because("Regla US2: las entidades JPA deben terminar en Entity");

    @ArchTest
    static final ArchRule rootControllersHaveRestSuffix =
            classes()
                    .that().resideInAPackage("com.dappunq.controller")
                    .should().haveSimpleNameEndingWith("ControllerRest")
                    .because("Regla US2: los controladores raiz deben terminar en ControllerRest");

    @ArchTest
    static final ArchRule repositoryInterfacesHaveRepositorySuffix =
            classes()
                    .that().resideInAnyPackage(
                            "com.dappunq.repository..",
                            "com.dappunq.persistence.."
                    )
                    .and().areInterfaces()
                    .should().haveSimpleNameEndingWith("Repository")
                    .because("Regla US2: las interfaces de repositorio deben terminar en Repository");

    @ArchTest
    static final ArchRule repositoryImplementationsHaveImplSuffix =
            classes()
                    .that().resideInAPackage("..persistence..")
                    .and().areNotInterfaces()
                    .and().haveSimpleNameNotEndingWith("Mapper")
                    .and().implement(repositoryInterface())
                    .should().haveSimpleNameEndingWith("RepositoryImpl")
                    .because("Regla US2: las implementaciones concretas de repositorio deben terminar en RepositoryImpl");

    @ArchTest
    static final ArchRule metricsConfigurationStaysInConfig =
            classes()
                    .that().haveSimpleName("MetricsConfig")
                    .should().resideInAPackage("com.dappunq.config")
                    .andShould().dependOnClassesThat().resideInAnyPackage(
                            "com.dappunq.persistence..",
                            "io.micrometer.core.instrument..",
                            "org.springframework.context.annotation..",
                            "java.."
                    )
                    .because("La metrica debe aislarse en configuracion y no introducir Micrometer en el dominio");

    @ArchTest
    static final ArchRule auditAspectIsCentralized =
            classes()
                    .that().haveSimpleName("EndpointAuditAspect")
                    .should().resideInAPackage("com.dappunq.aspect")
                    .andShould().beAnnotatedWith(org.aspectj.lang.annotation.Aspect.class)
                    .because("El aspecto de auditoria REST debe permanecer centralizado en com.dappunq.aspect");

    @ArchTest
    static final ArchRule invitationAdaptersEndWithSender =
            classes()
                    .that().resideInAPackage("com.dappunq.adapter..")
                    .and().implement(com.dappunq.adapter.InvitationMailSender.class)
                    .should().haveSimpleNameEndingWith("InvitationSender")
                    .because("Los adaptadores de correo de invitacion deben mantener el sufijo InvitationSender");

    private static com.tngtech.archunit.base.DescribedPredicate<? super JavaClass> repositoryInterface() {
        return new com.tngtech.archunit.base.DescribedPredicate<>("una interfaz de repositorio de com.dappunq") {
            @Override
            public boolean test(JavaClass type) {
                return type.isInterface()
                        && (type.getName().startsWith("com.dappunq.repository.")
                        || type.getName().startsWith("com.dappunq.persistence."));
            }
        };
    }
}
