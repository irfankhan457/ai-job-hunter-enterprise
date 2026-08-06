package com.aijobhunter;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Hexagonal + modular monolith architecture guards (Gen-1 and Gen-2).
 */
@AnalyzeClasses(packages = "com.aijobhunter", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String[] GEN1_FEATURES = {
        "com.aijobhunter.identity..",
        "com.aijobhunter.profile..",
        "com.aijobhunter.jobs..",
        "com.aijobhunter.matching..",
        "com.aijobhunter.applications..",
        "com.aijobhunter.ai..",
        "com.aijobhunter.notifications..",
        "com.aijobhunter.billing.."
    };

    private static final String[] GEN2_FEATURES = {
        "com.aijobhunter.profileintelligence..",
        "com.aijobhunter.documentplatform..",
        "com.aijobhunter.resumeparser..",
        "com.aijobhunter.aiplatform..",
        "com.aijobhunter.candidateintelligence..",
        "com.aijobhunter.jobintelligence..",
        "com.aijobhunter.resumeoptimizer..",
        "com.aijobhunter.applicationmanagement..",
        "com.aijobhunter.interviewintelligence..",
        "com.aijobhunter.companyintelligence..",
        "com.aijobhunter.recruiterintelligence..",
        "com.aijobhunter.analyticsdashboard..",
        "com.aijobhunter.aicareercoach..",
        "com.aijobhunter.coverletterintelligence.."
    };

    @ArchTest
    static final ArchRule common_should_not_depend_on_feature_modules = noClasses()
            .that()
            .resideInAPackage("com.aijobhunter.common..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(concat(GEN1_FEATURES, GEN2_FEATURES));

    @ArchTest
    static final ArchRule matching_should_not_depend_on_profile_jobs_or_ai_modules = noClasses()
            .that()
            .resideInAPackage("com.aijobhunter.matching..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "com.aijobhunter.profile..",
                    "com.aijobhunter.jobs..",
                    "com.aijobhunter.ai..");

    @ArchTest
    static final ArchRule profile_should_not_depend_on_ai_module = noClasses()
            .that()
            .resideInAPackage("com.aijobhunter.profile..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.aijobhunter.ai..");

    @ArchTest
    static final ArchRule applications_should_not_depend_on_concrete_feature_modules = noClasses()
            .that()
            .resideInAPackage("com.aijobhunter.applications..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "com.aijobhunter.profile..",
                    "com.aijobhunter.jobs..",
                    "com.aijobhunter.notifications..",
                    "com.aijobhunter.matching..",
                    "com.aijobhunter.ai..");

    @ArchTest
    static final ArchRule billing_should_not_depend_on_identity_module = noClasses()
            .that()
            .resideInAPackage("com.aijobhunter.billing..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.aijobhunter.identity..");

    // --- Layer boundaries (adapter / infrastructure dialects) ---

    @ArchTest
    static final ArchRule domain_should_not_depend_on_adapters = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..adapter..", "..web..", "org.springframework.web..");

    @ArchTest
    static final ArchRule domain_should_not_depend_on_infrastructure = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..infrastructure..");

    /**
     * Domain may depend on {@code application.port} (SPI used by agent-runtime style modules),
     * but not on application services/mappers/pipelines.
     */
    @ArchTest
    static final ArchRule domain_should_not_depend_on_application_services = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..application.service..", "..application.mapper..", "..application.pipeline..");

    @ArchTest
    static final ArchRule application_should_not_depend_on_adapters = noClasses()
            .that()
            .resideInAPackage("..application..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..adapter..");

    @ArchTest
    static final ArchRule application_should_not_depend_on_infrastructure = noClasses()
            .that()
            .resideInAPackage("..application..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule application_should_not_depend_on_controllers = noClasses()
            .that()
            .resideInAPackage("..application..")
            .should()
            .dependOnClassesThat()
            .haveSimpleNameEndingWith("Controller");

    // --- Gen-2: application + domain must not import foreign BC types (ACL lives in infrastructure) ---

    @ArchTest
    static final ArchRule candidate_intelligence_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.candidateintelligence",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..");

    @ArchTest
    static final ArchRule job_intelligence_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.jobintelligence",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..");

    @ArchTest
    static final ArchRule resume_optimizer_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.resumeoptimizer",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..");

    @ArchTest
    static final ArchRule application_management_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.applicationmanagement",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..");

    @ArchTest
    static final ArchRule profile_intelligence_core_should_not_import_other_gen2 = coreMustNotDependOnForeign(
            "com.aijobhunter.profileintelligence",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..");

    @ArchTest
    static final ArchRule document_platform_core_should_not_import_other_gen2 = coreMustNotDependOnForeign(
            "com.aijobhunter.documentplatform",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..");

    @ArchTest
    static final ArchRule resume_parser_core_should_not_import_other_gen2 = coreMustNotDependOnForeign(
            "com.aijobhunter.resumeparser",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.aiplatform..");

    @ArchTest
    static final ArchRule ai_platform_core_should_not_import_business_gen2 = coreMustNotDependOnForeign(
            "com.aijobhunter.aiplatform",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..");

    @ArchTest
    static final ArchRule interview_intelligence_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.interviewintelligence",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..",
            "com.aijobhunter.companyintelligence..");

    @ArchTest
    static final ArchRule company_intelligence_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.companyintelligence",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..",
            "com.aijobhunter.interviewintelligence..",
            "com.aijobhunter.recruiterintelligence..");

    @ArchTest
    static final ArchRule recruiter_intelligence_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.recruiterintelligence",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..",
            "com.aijobhunter.interviewintelligence..",
            "com.aijobhunter.companyintelligence..",
            "com.aijobhunter.analyticsdashboard..");

    @ArchTest
    static final ArchRule analytics_dashboard_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.analyticsdashboard",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..",
            "com.aijobhunter.interviewintelligence..",
            "com.aijobhunter.companyintelligence..",
            "com.aijobhunter.recruiterintelligence..",
            "com.aijobhunter.aicareercoach..");

    @ArchTest
    static final ArchRule ai_career_coach_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.aicareercoach",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..",
            "com.aijobhunter.interviewintelligence..",
            "com.aijobhunter.companyintelligence..",
            "com.aijobhunter.recruiterintelligence..",
            "com.aijobhunter.analyticsdashboard..",
            "com.aijobhunter.coverletterintelligence..");

    @ArchTest
    static final ArchRule cover_letter_intelligence_core_should_not_import_foreign_bcs = coreMustNotDependOnForeign(
            "com.aijobhunter.coverletterintelligence",
            "com.aijobhunter.profileintelligence..",
            "com.aijobhunter.jobintelligence..",
            "com.aijobhunter.candidateintelligence..",
            "com.aijobhunter.resumeoptimizer..",
            "com.aijobhunter.applicationmanagement..",
            "com.aijobhunter.documentplatform..",
            "com.aijobhunter.resumeparser..",
            "com.aijobhunter.aiplatform..",
            "com.aijobhunter.interviewintelligence..",
            "com.aijobhunter.companyintelligence..",
            "com.aijobhunter.recruiterintelligence..",
            "com.aijobhunter.analyticsdashboard..",
            "com.aijobhunter.aicareercoach..");

    /**
     * Application + domain packages of a BC must not depend on foreign BC packages.
     * Infrastructure adapters remain free to map external models (anti-corruption).
     */
    private static ArchRule coreMustNotDependOnForeign(String basePackage, String... foreignPackages) {
        return noClasses()
                .that()
                .resideInAnyPackage(basePackage + ".application..", basePackage + ".domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(foreignPackages)
                .because("Gen-2 application/domain layers must use local snapshots; ACL adapters live in infrastructure");
    }

    private static String[] concat(String[] a, String[] b) {
        String[] out = new String[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}
