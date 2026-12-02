package de.cronn.liquibase.changelog.generator.pgvector;

import org.springframework.context.annotation.PropertySource;

import de.cronn.liquibase.changelog.generator.AbstractHibernatePopulatedConfig;

/**
 * Hibernate-populated database configuration for PostgreSQL with the pgvector extension, for use
 * with the {@code hibernate-vector} module. Starts a pgvector Testcontainers database with the
 * {@code vector} extension installed.
 */
@PropertySource("classpath:/de/cronn/liquibase/changelog/generator/pgvector/hibernate-populated-pgvector.properties")
public abstract class HibernatePopulatedConfigForPgVector extends AbstractHibernatePopulatedConfig {

	/** Constructor for subclasses. */
	protected HibernatePopulatedConfigForPgVector() {}
}
