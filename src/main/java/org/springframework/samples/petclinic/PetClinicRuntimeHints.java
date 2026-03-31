/*
 * This file should be deleted.
 *
 * REASON:
 * The class `PetClinicRuntimeHints` implements `org.springframework.aot.hint.RuntimeHintsRegistrar`,
 * which is a Spring Framework-specific mechanism for providing hints for GraalVM native image generation.
 * This is not used by Quarkus.
 *
 * The functionality has been migrated to Quarkus-specific mechanisms:
 * 1. Resource hints (e.g., "db/*", "messages/*") are now configured in `application.properties`
 *    using the `quarkus.native.resources.includes` property.
 * 2. Serialization/reflection hints for model classes (`BaseEntity`, `Person`, `Vet`)
 *    are handled by adding the `@RegisterForReflection` annotation to those classes directly.
 */