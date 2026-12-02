package de.cronn.liquibase.changelog.generator.postgresql;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.PropertySource;

import de.cronn.liquibase.changelog.generator.HibernateSchemaExport;
import de.cronn.liquibase.changelog.generator.HibernateToLiquibaseDiff;

/**
 * The code examples of the Javadoc, included via {@code {@snippet}}. They are only compiled, not executed, because
 * they would need a database and entities of their own.
 */
class JavadocExamples {

	String generateDiff() {
		// @start region=generateDiff
		HibernateToLiquibaseDiff diff = new HibernateToLiquibaseDiffForPostgres("My Author");
		return diff.generateDiff(HibernatePopulatedConfig.class, LiquibasePopulatedConfig.class);
		// @end region=generateDiff
	}

	String exportSchema() {
		// @start region=exportSchema
		return new HibernateSchemaExport(HibernatePopulatedConfig.class).export();
		// @end region=exportSchema
	}

	// @start region=hibernateConfig
	@EntityScan("de.cronn.example")
	static class HibernatePopulatedConfig extends HibernatePopulatedConfigForPostgres {
	}
	// @end region=hibernateConfig

	// @start region=liquibaseConfig
	@PropertySource("classpath:/liquibase-test-liquibase.properties")
	static class LiquibasePopulatedConfig extends LiquibasePopulatedConfigForPostgres {
	}
	// @end region=liquibaseConfig
}
