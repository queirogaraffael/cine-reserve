package com.example.cinema.api.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.GeneralCodingRules;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

@Tag("arch")
@AnalyzeClasses(
        packages = "com.example.cinema.api",
        importOptions = ImportOption.DoNotIncludeTests.class)
public class ArchitectureTest {

    @ArchTest
    static final ArchRule services_should_not_depend_on_other_services =
            classes()
                    .that()
                    .resideInAPackage("..service..")
                    .should(
                            new ArchCondition<JavaClass>(
                                    "nao depender de outra classe do pacote ..service..") {
                                @Override
                                public void check(JavaClass origem, ConditionEvents events) {
                                    for (Dependency dep : origem.getDirectDependenciesFromSelf()) {
                                        JavaClass alvo = dep.getTargetClass();
                                        boolean alvoEhService =
                                                alvo.getPackageName().contains(".service");
                                        boolean mesmaOuInterna =
                                                alvo.equals(origem)
                                                        || alvo.getFullName()
                                                                .startsWith(
                                                                        origem.getFullName() + "$")
                                                        || origem.getFullName()
                                                                .startsWith(
                                                                        alvo.getFullName() + "$");

                                        if (alvoEhService && !mesmaOuInterna) {
                                            String mensagem =
                                                    String.format(
                                                            "Violacao arquitetural: Service '%s' depende de outro Service '%s' (%s). Orquestracoes entre dominios devem ficar em 'usecase'.",
                                                            origem.getSimpleName(),
                                                            alvo.getSimpleName(),
                                                            dep.getDescription());
                                            events.add(
                                                    SimpleConditionEvent.violated(dep, mensagem));
                                        }
                                    }
                                }
                            })
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule controllers_should_not_depend_on_services =
            noClasses()
                    .that()
                    .resideInAPackage("..controller..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..service..")
                    .allowEmptyShould(true)
                    .because(
                            "Controllers devem acionar apenas UseCases para manter o fluxo padronizado (Controller -> UseCase -> Service -> Repository).");

    @ArchTest
    static final ArchRule controllers_should_not_depend_on_repositories =
            noClasses()
                    .that()
                    .resideInAPackage("..controller..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..repository..");

    @ArchTest
    static final ArchRule usecases_should_not_depend_on_repositories =
            noClasses()
                    .that()
                    .resideInAPackage("..usecase..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..repository..")
                    .allowEmptyShould(true)
                    .because(
                            "UseCases devem orquestrar Services e nunca acessar Repositories diretamente.");

    @ArchTest
    static final ArchRule services_should_not_depend_on_usecases_or_controllers =
            noClasses()
                    .that()
                    .resideInAPackage("..service..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("..usecase..", "..controller..")
                    .allowEmptyShould(true)
                    .because(
                            "A camada Service e inferior a UseCase e Controller e nao deve conhece-las.");

    @ArchTest
    static final ArchRule domain_should_not_depend_on_outside =
            noClasses()
                    .that()
                    .resideInAPackage("..domain..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "..controller..",
                            "..usecase..",
                            "..service..",
                            "..repository..",
                            "..gateway..",
                            "com.example.cinema.api.security..",
                            "com.example.cinema.api.config..",
                            "..scheduler..",
                            "..listener..");

    @ArchTest
    static final ArchRule controllers_must_be_suffixed_and_annotated =
            classes()
                    .that()
                    .resideInAPackage("..controller..")
                    .and()
                    .resideOutsideOfPackage("..controller.doc..")
                    .and()
                    .areNotInterfaces()
                    .should()
                    .haveSimpleNameEndingWith("Controller")
                    .andShould()
                    .beAnnotatedWith(RestController.class);

    @ArchTest
    static final ArchRule controller_docs_must_be_interfaces_suffixed_with_controller_doc =
            classes()
                    .that()
                    .resideInAPackage("..controller.doc..")
                    .should()
                    .beInterfaces()
                    .andShould()
                    .haveSimpleNameEndingWith("ControllerDoc");

    @ArchTest
    static final ArchRule usecases_must_be_suffixed =
            classes()
                    .that()
                    .resideInAPackage("..usecase..")
                    .and()
                    .resideOutsideOfPackage("..usecase..strategy..")
                    .and()
                    .areTopLevelClasses()
                    .and()
                    .areNotInterfaces()
                    .and()
                    .doNotHaveModifier(JavaModifier.ABSTRACT)
                    .should()
                    .haveSimpleNameEndingWith("UseCase");

    @ArchTest
    static final ArchRule usecases_must_be_annotated =
            classes()
                    .that()
                    .resideInAPackage("..usecase..")
                    .and()
                    .resideOutsideOfPackage("..usecase..strategy..")
                    .and()
                    .areTopLevelClasses()
                    .and()
                    .areNotInterfaces()
                    .and()
                    .doNotHaveModifier(JavaModifier.ABSTRACT)
                    .should()
                    .beAnnotatedWith(Component.class)
                    .orShould()
                    .beAnnotatedWith(Service.class);

    @ArchTest
    static final ArchRule services_must_be_suffixed_and_annotated =
            classes()
                    .that()
                    .resideInAPackage("..service..")
                    .and()
                    .areNotInterfaces()
                    .and()
                    .doNotHaveModifier(JavaModifier.ABSTRACT)
                    .should()
                    .haveSimpleNameEndingWith("Service")
                    .andShould()
                    .beAnnotatedWith(Service.class);

    @ArchTest
    static final ArchRule repositories_must_be_suffixed_and_annotated =
            classes()
                    .that()
                    .resideInAPackage("..repository")
                    .and()
                    .areInterfaces()
                    .should()
                    .haveSimpleNameEndingWith("Repository")
                    .andShould()
                    .beAnnotatedWith(Repository.class);

    @ArchTest
    static final ArchRule no_system_out_println =
            GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;

    @ArchTest
    static final ArchRule no_generic_exceptions =
            GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;

    @ArchTest
    static final ArchRule no_field_injection =
            noFields()
                    .that()
                    .areDeclaredInClassesThat()
                    .haveSimpleNameNotEndingWith("Impl")
                    .should()
                    .beAnnotatedWith(Autowired.class)
                    .as(
                            "Nenhuma classe deve usar @Autowired em propriedades (Field Injection), exceto os Mappers gerados automaticamente. Use injecao por construtor.");

    @ArchTest
    static final ArchRule controllers_should_not_depend_on_entities =
            noClasses()
                    .that()
                    .resideInAPackage("..controller..")
                    .should()
                    .dependOnClassesThat()
                    .areAnnotatedWith(Entity.class)
                    .allowEmptyShould(true)
                    .because(
                            "Controllers devem receber e retornar exclusivamente DTOs, nunca entidades JPA.");

    @ArchTest
    static final ArchRule jpa_entities_should_not_override_tostring =
            classes()
                    .that()
                    .areAnnotatedWith(Entity.class)
                    .should(
                            new ArchCondition<JavaClass>(
                                    "nao declarar toString() gerado por @Data ou @ToString") {
                                @Override
                                public void check(JavaClass item, ConditionEvents events) {
                                    for (JavaMethod metodo : item.getMethods()) {
                                        if ("toString".equals(metodo.getName())
                                                && metodo.getRawParameterTypes().isEmpty()) {
                                            String mensagem =
                                                    String.format(
                                                            "Violacao arquitetural: A entidade JPA '%s' declara toString(), o que pode causar LazyInitializationException e StackOverflowError.",
                                                            item.getSimpleName());
                                            events.add(
                                                    SimpleConditionEvent.violated(item, mensagem));
                                        }
                                    }
                                }
                            })
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule domain_should_not_use_bean_validation =
            noClasses()
                    .that()
                    .resideInAPackage("..domain..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("jakarta.validation..")
                    .allowEmptyShould(true)
                    .because(
                            "Validacoes de entrada (Bean Validation) devem ficar nos DTOs e Controllers, mantendo o dominio focado nas regras de negocio e ORM.");

    @ArchTest
    static final ArchRule util_should_not_depend_on_business_or_infra =
            noClasses()
                    .that()
                    .resideInAPackage("..util..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "..controller..",
                            "..usecase..",
                            "..service..",
                            "..repository..",
                            "..gateway..",
                            "com.example.cinema.api.security..")
                    .allowEmptyShould(true)
                    .because(
                            "O pacote util deve conter apenas utilitarios puros sem depender das camadas superiores.");

    @ArchTest
    static final ArchRule repositories_should_not_be_accessed_by_controller_or_domain =
            noClasses()
                    .that()
                    .resideInAnyPackage("..controller..", "..domain..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..repository..")
                    .allowEmptyShould(true)
                    .because(
                            "Controllers e entidades de dominio nao devem acessar repositories diretamente.");

    @ArchTest
    static final ArchRule listeners_should_not_depend_on_repositories_or_services =
            noClasses()
                    .that()
                    .resideInAPackage("..listener..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("..repository..", "..service..")
                    .allowEmptyShould(true)
                    .because(
                            "Listeners devem delegar regras de negocio para UseCases e notificacoes para Gateways.");

    @ArchTest
    static final ArchRule schedulers_should_not_depend_on_repositories =
            noClasses()
                    .that()
                    .resideInAPackage("..scheduler..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..repository..")
                    .allowEmptyShould(true)
                    .because(
                            "Schedulers devem acionar UseCases em vez de acessar repositories diretamente.");

    @ArchTest
    static final ArchRule security_classes_must_not_be_suffixed_with_service =
            classes()
                    .that()
                    .resideInAPackage("com.example.cinema.api.security..")
                    .and()
                    .areTopLevelClasses()
                    .should()
                    .haveSimpleNameNotEndingWith("Service")
                    .allowEmptyShould(true)
                    .because(
                            "Componentes tecnicos em security/ nao devem usar o sufixo Service (reservado a servicos 1:1 de entidade).");

    @ArchTest
    static final ArchRule gateway_interfaces_must_not_be_suffixed_with_port =
            classes()
                    .that()
                    .resideInAPackage("..gateway..")
                    .and()
                    .areInterfaces()
                    .should()
                    .haveSimpleNameNotEndingWith("Port")
                    .allowEmptyShould(true)
                    .because(
                            "Interfaces de integracao em gateway/ seguem arquitetura em camadas planas e nao usam sufixo Port.");
}
