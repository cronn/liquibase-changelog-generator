package de.cronn.liquibase.changelog.generator.postgresql;

import org.springframework.context.annotation.PropertySource;

import de.cronn.liquibase.changelog.generator.AbstractHibernatePopulatedConfig;

/**
 * Hibernate-populated database configuration that starts a PostgreSQL Testcontainers database.
 *
 * {@snippet file="de/cronn/liquibase/changelog/generator/postgresql/JavadocExamples.java" region="hibernateConfig"}
 */
@PropertySource("classpath:/de/cronn/liquibase/changelog/generator/postgresql/hibernate-populated-postgresql.properties")
public abstract class HibernatePopulatedConfigForPostgres extends AbstractHibernatePopulatedConfig {

	/** Constructor for subclasses. */
	protected HibernatePopulatedConfigForPostgres() {}
}
