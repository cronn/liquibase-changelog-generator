package de.cronn.liquibase.changelog.generator.pgvector;

import org.springframework.context.annotation.PropertySource;

import de.cronn.liquibase.changelog.generator.AbstractLiquibasePopulatedConfig;

/**
 * Liquibase-populated database configuration for PostgreSQL with the pgvector extension. Starts a
 * pgvector Testcontainers database with the {@code vector} extension installed.
 */
@PropertySource("classpath:/de/cronn/liquibase/changelog/generator/pgvector/liquibase-populated-pgvector.properties")
public class LiquibasePopulatedConfigForPgVector extends AbstractLiquibasePopulatedConfig {

	/** Creates the configuration; subclass it to set the changelog location. */
	public LiquibasePopulatedConfigForPgVector() {}
}
