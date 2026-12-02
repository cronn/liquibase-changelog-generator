package de.cronn.liquibase.changelog.generator;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.spi.BootstrapContext;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.service.spi.SessionFactoryServiceRegistry;

/**
 * Hibernate integrator that captures the {@link Metadata} of the most recently built session
 * factory so that {@link HibernateSchemaExport} can access it. Registered via {@code
 * META-INF/services}; not meant to be used directly.
 *
 * <p>The metadata is held in a static field, so this is not safe for concurrent use of multiple
 * session factories.
 */
public class HibernateIntegratorForSchemaExport implements org.hibernate.integrator.spi.Integrator {

  static Metadata metadata;

  /** Creates the integrator; instantiated by Hibernate through the service loader. */
  public HibernateIntegratorForSchemaExport() {}

  @Override
  public void integrate(
      Metadata metadata,
      BootstrapContext bootstrapContext,
      SessionFactoryImplementor sessionFactory) {
    HibernateIntegratorForSchemaExport.metadata = metadata;
  }

  @Override
  public void disintegrate(
      SessionFactoryImplementor sessionFactory, SessionFactoryServiceRegistry serviceRegistry) {
    metadata = null;
  }

  /**
   * Returns the captured metadata.
   *
   * @return the metadata of the last integrated session factory, or {@code null} if none has been
   *     created yet or it has been closed since
   */
  public static Metadata getMetadata() {
    return metadata;
  }
}
