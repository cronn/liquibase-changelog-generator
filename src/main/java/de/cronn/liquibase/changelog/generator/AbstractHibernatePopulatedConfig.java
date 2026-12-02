package de.cronn.liquibase.changelog.generator;

import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.PropertySource;

/**
 * Base Spring configuration for the database that is populated by Hibernate from the JPA entities
 * ({@code spring.jpa.hibernate.ddl-auto=create}). Subclass it, provide the datasource (typically
 * via a database-specific subclass) and declare the entities, e.g. with {@code @EntityScan}.
 */
@ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
@PropertySource("classpath:/de/cronn/liquibase/changelog/generator/hibernate-populated.properties")
public abstract class AbstractHibernatePopulatedConfig {

  /** Constructor for subclasses. */
  protected AbstractHibernatePopulatedConfig() {}
}
