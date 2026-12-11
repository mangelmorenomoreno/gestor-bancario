package com.gestorbancario.clientes.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.gestorbancario.clientes",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

    private static final String BASE = "com.gestorbancario.clientes";

    @ArchTest
    static final ArchRule domainMustBeIndependent = noClasses()
            .that().resideInAPackage(BASE + ".domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..",
                    "jakarta.persistence..",
                    "jakarta.validation..",
                    "jakarta.servlet..",
                    "com.fasterxml.jackson..",
                    BASE + ".crosscutting..",
                    BASE + ".infrastructure..",
                    BASE + ".modules.."
            );

    @ArchTest
    static final ArchRule useCasesMustNotDependOnAdapters = noClasses()
            .that().resideInAPackage(BASE + ".modules..usecase..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    BASE + ".crosscutting.persistence..",
                    BASE + ".crosscutting.domain..",
                    BASE + ".crosscutting.messages..",
                    BASE + ".infrastructure..",
                    BASE + ".modules..api..",
                    BASE + ".modules..consumer..",
                    BASE + ".modules..mapper..",
                    BASE + ".modules..dataproviders.jpa..",
                    BASE + ".modules..dataproviders.messaging..",
                    "org.springframework.data..",
                    "org.springframework.web..",
                    "org.springframework.amqp..",
                    "jakarta.persistence..",
                    "jakarta.servlet.."
            )
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule apiMustUseApplicationContracts = noClasses()
            .that().resideInAnyPackage(
                    BASE + ".modules..api..",
                    BASE + ".modules..consumer.."
            )
            .should().dependOnClassesThat().resideInAnyPackage(
                    BASE + ".crosscutting.persistence..",
                    BASE + ".modules..dataproviders..",
                    "org.springframework.data..",
                    "jakarta.persistence.."
            )
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule dataProviderContractsMustBeInterfaces = classes()
            .that().resideInAPackage(BASE + ".modules..dataproviders")
            .should().beInterfaces()
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule dataProvidersMustNotDependOnHttpContracts = noClasses()
            .that().resideInAPackage(BASE + ".modules..dataproviders..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    BASE + ".crosscutting.domain..",
                    BASE + ".modules..api..",
                    BASE + ".modules..consumer..",
                    "org.springframework.web..",
                    "jakarta.servlet.."
            )
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule dataProviderContractsMustNotDependOnJpa = noClasses()
            .that().resideInAPackage(BASE + ".modules..dataproviders")
            .should().dependOnClassesThat().resideInAnyPackage(
                    BASE + ".crosscutting.persistence..",
                    BASE + ".infrastructure..",
                    BASE + ".modules..dataproviders.jpa..",
                    BASE + ".modules..dataproviders.messaging..",
                    "org.springframework.data..",
                    "org.springframework.amqp..",
                    "jakarta.persistence.."
            )
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule persistenceMustNotDependOnApi = noClasses()
            .that().resideInAPackage(BASE + ".crosscutting.persistence..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    BASE + ".crosscutting.domain..",
                    BASE + ".modules..",
                    "org.springframework.web..",
                    "jakarta.servlet.."
            )
            .allowEmptyShould(true);

}
