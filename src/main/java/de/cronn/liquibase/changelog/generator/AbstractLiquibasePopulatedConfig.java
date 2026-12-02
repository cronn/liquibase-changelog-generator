package de.cronn.liquibase.changelog.generator;

import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration;

/**
 * Base Spring configuration for the database that is populated by the Liquibase changelog.
 * Subclasses must point {@code spring.liquibase.change-log} to the changelog to compare against,
 * e.g. via {@code @PropertySource}.
 */
@ImportAutoConfiguration({DataSourceAutoConfiguration.class, LiquibaseAutoConfiguration.class})
public abstract class AbstractLiquibasePopulatedConfig {

  /** Constructor for subclasses. */
  protected AbstractLiquibasePopulatedConfig() {}
}
