package de.cronn.liquibase.changelog.generator;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import liquibase.database.AbstractJdbcDatabase;
import liquibase.database.Database;
import liquibase.database.jvm.JdbcConnection;
import liquibase.diff.DiffGeneratorFactory;
import liquibase.diff.DiffResult;
import liquibase.diff.ObjectDifferences;
import liquibase.diff.compare.CompareControl;
import liquibase.diff.output.DiffOutputControl;
import liquibase.diff.output.changelog.DiffToChangeLog;
import liquibase.snapshot.DatabaseSnapshot;
import liquibase.structure.DatabaseObject;
import liquibase.structure.core.Column;
import liquibase.structure.core.ForeignKey;
import liquibase.structure.core.Index;
import liquibase.structure.core.PrimaryKey;
import liquibase.structure.core.Table;
import org.slf4j.bridge.SLF4JBridgeHandler;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Compares a database populated by Hibernate (from the JPA entities) with a database populated by
 * Liquibase and renders the differences as a Liquibase changelog. An empty changelog means that the
 * Liquibase changesets are consistent with the entities.
 *
 * <p>Subclasses provide the database type and may override the {@code protected} hooks to adjust
 * the comparison, e.g. to ignore known false positives.
 */
public abstract class HibernateToLiquibaseDiff {

  private final String changeSetAuthor;

  /**
   * Creates a diff generator. Redirects {@code java.util.logging}, which Liquibase uses, to SLF4J
   * globally by replacing the handlers of the root logger.
   *
   * @param changeSetAuthor the author to set on the generated changesets
   */
  protected HibernateToLiquibaseDiff(String changeSetAuthor) {
    SLF4JBridgeHandler.removeHandlersForRootLogger();
    SLF4JBridgeHandler.install();
    this.changeSetAuthor = changeSetAuthor;
  }

  /**
   * Starts both databases, compares them and renders the differences as a changelog. The
   * Hibernate-populated database is the reference, so the changelog describes what must be added to
   * the Liquibase-populated one.
   *
   * @param hibernatePopulatedConfigClass the configuration of the database populated by Hibernate
   * @param liquibasePopulatedConfigClass the configuration of the database populated by Liquibase
   * @return the changelog as XML; contains no changesets if the schemas match
   * @throws RuntimeException wrapping any failure while starting the databases or comparing them
   */
  public String generateDiff(
      Class<? extends AbstractHibernatePopulatedConfig> hibernatePopulatedConfigClass,
      Class<? extends AbstractLiquibasePopulatedConfig> liquibasePopulatedConfigClass) {
    try (ConfigurableApplicationContext hibernatePopulatedContext =
            new AnnotationConfigApplicationContext(hibernatePopulatedConfigClass);
        Connection hibernatePopulatedConnection = getConnection(hibernatePopulatedContext);
        ConfigurableApplicationContext liquibasePopulatedContext =
            new AnnotationConfigApplicationContext(liquibasePopulatedConfigClass);
        Connection liquibasePopulatedConnection = getConnection(liquibasePopulatedContext)) {
      DiffResult diffResult =
          generateDiff(hibernatePopulatedConnection, liquibasePopulatedConnection);
      return writeDiffResultToChangeLog(diffResult);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Obtains a connection from the datasource of the given context.
   *
   * @param context the context of one of the populated databases
   * @return a new connection; the caller must close it
   * @throws Exception if the connection cannot be obtained
   */
  protected Connection getConnection(ConfigurableApplicationContext context) throws Exception {
    return context.getBean(DataSource.class).getConnection();
  }

  /**
   * Compares two databases and filters the result via {@link #filterDiffResult(DiffResult)}.
   *
   * @param reference the connection to the database that defines the desired state
   * @param target the connection to the database that is brought in line with the reference
   * @return the filtered differences
   * @throws Exception if the comparison fails
   */
  protected DiffResult generateDiff(Connection reference, Connection target) throws Exception {
    Database referenceDatabase = newDatabase(reference);
    Database targetDatabase = newDatabase(target);

    DiffResult diff =
        DiffGeneratorFactory.getInstance()
            .compare(referenceDatabase, targetDatabase, CompareControl.STANDARD);
    return filterDiffResult(diff);
  }

  /**
   * Copies the differences into a new result, passing each one through the {@code handle*Object}
   * hooks, which can drop or modify it.
   *
   * @param diffResult the unfiltered differences
   * @return a new result containing the differences kept by the hooks
   */
  protected DiffResult filterDiffResult(DiffResult diffResult) {
    DatabaseSnapshot referenceDatabaseSnapshot = diffResult.getReferenceSnapshot();
    DatabaseSnapshot comparisonDatabaseSnapshot = diffResult.getComparisonSnapshot();
    CompareControl compareControl = diffResult.getCompareControl();

    DiffResult result =
        new DiffResult(referenceDatabaseSnapshot, comparisonDatabaseSnapshot, compareControl);

    diffResult
        .getChangedObjects()
        .forEach((obj, differences) -> {
          handleChangedObject(result, obj, differences);
        });

    for (DatabaseObject obj : diffResult.getMissingObjects()) {
      handleMissingObject(result, obj);
    }

    for (DatabaseObject obj : diffResult.getUnexpectedObjects()) {
      handleUnexpectedObject(result, obj);
    }

    return result;
  }

  /**
   * Hook for an object that exists in both databases but differs. Adds it to the result by default.
   *
   * @param result the result under construction
   * @param obj the changed object
   * @param differences the differences of the object
   */
  protected void handleChangedObject(
      DiffResult result, DatabaseObject obj, ObjectDifferences differences) {
    result.addChangedObject(obj, differences);
  }

  /**
   * Hook for an object that exists only in the reference database. Assigns deterministic names to
   * keys and indexes (see {@link #generateNewKeyAndIndexNames}) and adds the object to the result.
   *
   * @param result the result under construction
   * @param obj the missing object
   */
  protected void handleMissingObject(DiffResult result, DatabaseObject obj) {
    generateNewKeyAndIndexNames(obj);
    result.addMissingObject(obj);
  }

  /**
   * Renames primary keys, foreign keys and indexes, because Hibernate generates unreadable names.
   * Other objects are left untouched. Modifies the given object.
   *
   * @param obj the object to rename
   */
  protected void generateNewKeyAndIndexNames(DatabaseObject obj) {
    if (obj instanceof PrimaryKey primaryKey) {
      primaryKey.setName(generateNewPrimaryKeyName(primaryKey));
    }
    if (obj instanceof ForeignKey foreignKey) {
      foreignKey.setName(generateNewForeignKeyName(foreignKey));
    }
    if (obj instanceof Index index) {
      index.setName(generateNewIndexName(index));
    }
  }

  /**
   * Hook for an object that exists only in the target database. Adds it to the result by default.
   *
   * @param result the result under construction
   * @param obj the unexpected object
   */
  protected void handleUnexpectedObject(DiffResult result, DatabaseObject obj) {
    result.addUnexpectedObject(obj);
  }

  /**
   * Renders the differences as a Liquibase changelog.
   *
   * @param result the differences
   * @return the changelog as XML, encoded as UTF-8
   * @throws Exception if the changelog cannot be written
   */
  protected String writeDiffResultToChangeLog(DiffResult result) throws Exception {
    DiffOutputControl diffOutputControl = newDiffOutputControl();

    DiffToChangeLog diffToChangeLog = new DiffToChangeLog(result, diffOutputControl);
    diffToChangeLog.setChangeSetAuthor(changeSetAuthor);

    String encoding = StandardCharsets.UTF_8.name();
    try (ByteArrayOutputStream bytesOut = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytesOut, true, encoding)) {
      diffToChangeLog.print(out);
      out.flush();
      return bytesOut.toString(encoding);
    }
  }

  /**
   * Creates the output settings of the changelog. By default, neither schema, catalog nor
   * tablespace names are included.
   *
   * @return the output control
   */
  protected DiffOutputControl newDiffOutputControl() {
    return new DiffOutputControl(false, false, false, null);
  }

  /**
   * Derives the name of a primary key.
   *
   * @param primaryKey the primary key
   * @return {@code pk_<table>}
   */
  protected String generateNewPrimaryKeyName(PrimaryKey primaryKey) {
    return "pk_" + primaryKey.getTable().getName();
  }

  /**
   * Derives the name of a foreign key.
   *
   * @param foreignKey the foreign key
   * @return {@code fk_<foreign key table>_<primary key table>}; not unique if a table references
   *     the same table several times
   */
  protected String generateNewForeignKeyName(ForeignKey foreignKey) {
    Table primaryKeyTable = foreignKey.getPrimaryKeyTable();
    Table foreignKeyTable = foreignKey.getForeignKeyTable();
    return "fk_" + foreignKeyTable.getName() + "_" + primaryKeyTable.getName();
  }

  /**
   * Derives the name of an index.
   *
   * @param index the index
   * @return {@code idx_<table>_<column>_<column>...}
   */
  protected String generateNewIndexName(Index index) {
    return index.getColumns().stream()
        .map(Column::getName)
        .collect(Collectors.joining("_", "idx_" + index.getRelation().getName() + "_", ""));
  }

  /**
   * Wraps a connection in a database of the type returned by {@link #createDatabase()}.
   *
   * @param connection the connection to wrap
   * @return the database
   */
  protected Database newDatabase(Connection connection) {
    AbstractJdbcDatabase database = createDatabase();
    database.setConnection(new JdbcConnection(connection));
    return database;
  }

  /**
   * Creates the Liquibase database implementation of the database vendor under comparison.
   *
   * @return a new database without a connection
   */
  protected abstract AbstractJdbcDatabase createDatabase();
}
