// This file is being removed as part of the migration from Spring's programmatic
// validation (`org.springframework.validation.Validator`) to the standard
// Jakarta Bean Validation (`jakarta.validation.constraints.*`).
//
// The validation logic previously contained in this class has been moved to
// the `Pet` domain class using annotations like `@NotBlank` and `@NotNull`.
//
// Validation will now be triggered automatically in the JAX-RS resource layer
// by annotating the `Pet` parameter with `@Valid`.