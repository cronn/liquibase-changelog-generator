package de.cronn.liquibase.changelog.generator.postgresql;

import de.cronn.liquibase.changelog.generator.AbstractLiquibasePopulatedConfig;

import org.springframework.context.annotation.PropertySource;

/**
 * Liquibase-populated database configuration that starts a PostgreSQL Testcontainers database.
 *
 * {@snippet file="de/cronn/liquibase/changelog/generator/postgresql/JavadocExamples.java" region="liquibaseConfig"}
 */
@PropertySource("classpath:/de/cronn/liquibase/changelog/generator/postgresql/liquibase-populated-postgresql.properties")
public class LiquibasePopulatedConfigForPostgres extends AbstractLiquibasePopulatedConfig {

	/** Creates the configuration; subclass it to set the changelog location. */
	public LiquibasePopulatedConfigForPostgres() {}
}
