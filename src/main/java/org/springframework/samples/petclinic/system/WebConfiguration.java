package org.springframework.samples.petclinic.system;

import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.util.Locale;

/**
 * JAX-RS filter to manage locale settings, replacing Spring MVC's WebConfiguration.
 *
 * <p>
 * This filter intercepts incoming requests to determine and set the user's locale. It
 * replicates the behavior of the original Spring configuration:
 * </p>
 * <ul>
 * <li>Allows changing the locale via a "lang" query parameter (e.g.,
 * <code>?lang=de</code>).</li>
 * <li>Stores the chosen locale in the HTTP session to persist it across
 * requests.</li>
 * <li>If no locale is specified in the parameter or session, it falls back to the
 * 'Accept-Language' header.</li>
 * <li>Defaults to English if no other locale can be determined.</li>
 * </ul>
 * <p>
 * This class replaces the previous `WebMvcConfigurer` based setup with a standard JAX-RS
 * and CDI approach.
 * </p>
 *
 * @author Anuj Ashok Potdar
 * @author Quarkus Migration Assistant
 */
@Provider // Registers this filter with JAX-RS
@ApplicationScoped // Manages the lifecycle of this filter as a CDI bean
public class WebConfiguration implements ContainerRequestFilter {

	private static final String LOCALE_SESSION_ATTRIBUTE = "locale";

	private static final String LANG_PARAM = "lang";

	// In RESTEasy Reactive, we can inject the Vert.x RoutingContext to access the
	// session.
	@Inject
	RoutingContext routingContext;

	@Override
	public void filter(ContainerRequestContext requestContext) throws IOException {
		String langParam = routingContext.request().getParam(LANG_PARAM);
		Locale locale = null;

		// 1. Check for 'lang' query parameter
		if (langParam != null && !langParam.isEmpty()) {
			locale = Locale.forLanguageTag(langParam);
			// Store in session for subsequent requests
			routingContext.session().put(LOCALE_SESSION_ATTRIBUTE, locale);
		}
		else {
			// 2. Check for locale in session
			if (routingContext.session() != null) {
				locale = routingContext.session().get(LOCALE_SESSION_ATTRIBUTE);
			}
		}

		// 3. Fallback to Accept-Language header if still null
		if (locale == null) {
			if (!requestContext.getAcceptableLanguages().isEmpty()) {
				locale = requestContext.getAcceptableLanguages().get(0);
			}
		}

		// 4. Fallback to default locale
		if (locale == null) {
			locale = Locale.ENGLISH;
		}

		// Store the determined locale in a request property for use in the application
		// JAX-RS resources can access this by accessing the request context.
		requestContext.setProperty(LOCALE_SESSION_ATTRIBUTE, locale);
	}

}