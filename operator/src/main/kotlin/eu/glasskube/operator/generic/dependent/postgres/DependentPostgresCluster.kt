package eu.glasskube.operator.generic.dependent.postgres

import eu.glasskube.kubernetes.api.model.metadata
import eu.glasskube.kubernetes.api.model.namespace
import eu.glasskube.operator.apps.common.database.ResourceWithDatabaseSpec
import eu.glasskube.operator.apps.common.database.postgres.PostgresDatabaseSpec
import eu.glasskube.operator.config.ConfigService
import eu.glasskube.operator.generic.dependent.postgres.backup.BackupSpecBackupConfigurationProvider
import eu.glasskube.operator.generic.dependent.postgres.backup.ChainingBackupConfigurationProvider
import eu.glasskube.operator.generic.dependent.postgres.backup.MinioBucketBackupConfigurationProvider
import eu.glasskube.operator.generic.dependent.postgres.backup.PostgresBackupConfigurationProvider
import eu.glasskube.operator.generic.dependent.postgres.backup.bucketinfo.MinioBucketInfoProvider
import eu.glasskube.operator.generic.dependent.postgres.backup.bucketinfo.SecondaryResourceMinioBucketInfoProvider
import eu.glasskube.operator.infra.postgres.BootstrapConfiguration
import eu.glasskube.operator.infra.postgres.BootstrapInitDB
import eu.glasskube.operator.infra.postgres.ClusterSpec
import eu.glasskube.operator.infra.postgres.MonitoringConfiguration
import eu.glasskube.operator.infra.postgres.PostgresCluster
import eu.glasskube.operator.infra.postgres.StorageConfiguration
import eu.glasskube.operator.infra.postgres.postgresCluster
import io.fabric8.kubernetes.api.model.HasMetadata
import io.fabric8.kubernetes.api.model.Quantity
import io.fabric8.kubernetes.api.model.ResourceRequirements
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.CRUDKubernetesDependentResource
import io.javaoperatorsdk.operator.processing.event.ResourceID
import kotlin.jvm.optionals.getOrNull

abstract class DependentPostgresCluster<P>(
    override val postgresNameMapper: PostgresNameMapper<P>,
    private val configService: ConfigService
) : CRUDKubernetesDependentResource<PostgresCluster, P>(PostgresCluster::class.java), PostgresDependentResource<P>
    where P : HasMetadata, P : ResourceWithDatabaseSpec<PostgresDatabaseSpec> {

    protected abstract val P.defaultStorageSize: String
    protected open val P.defaultStorageClass: String? get() = null
    protected open val P.databaseOwnerName: String? get() = null
    protected open val P.initSql: String? get() = null
    protected open val P.databaseMemory: Quantity get() = Quantity("128", "Mi")
    protected open val P.databaseResources: ResourceRequirements
        get() = ResourceRequirements(
            null,
            mapOf("memory" to databaseMemory),
            mapOf("memory" to databaseMemory)
        )
    protected open val backupBucketInfoProvider: MinioBucketInfoProvider<P> =
        SecondaryResourceMinioBucketInfoProvider.Default()
    protected open val P.defaultBackupRetentionPolicy: String? get() = null
    protected open val backupConfigurationProvider: PostgresBackupConfigurationProvider<P> =
        ChainingBackupConfigurationProvider(
            BackupSpecBackupConfigurationProvider { defaultBackupRetentionPolicy },
            MinioBucketBackupConfigurationProvider(
                { primary, context -> backupBucketInfoProvider.getMinioBucketInfo(primary, context) },
                { defaultBackupRetentionPolicy ?: MINIO_BACKUP_RETENTION_POLICY }
            )
        )

    private fun P.getWalStorage(context: Context<P>): StorageConfiguration? =
        if (shouldHaveWalStorage(getSecondaryResource(this, context).getOrNull())) {
            StorageConfiguration(
                storageClass = getSpec().database.storage?.storageClass ?: defaultStorageClass,
                size = WAL_STORAGE_SIZE
            )
        } else {
            null
        }

    override fun targetSecondaryResourceID(primary: P, context: Context<P>) =
        ResourceID(postgresNameMapper.getName(primary), primary.namespace)

    override fun desired(primary: P, context: Context<P>) = postgresCluster {
        metadata {
            name(postgresNameMapper.getName(primary))
            namespace(primary.namespace)
            labels(postgresNameMapper.getLabels(primary))
        }
        spec = ClusterSpec(
            instances = primary.getSpec().database.instances,
            enableSuperuserAccess = false,
            bootstrap = BootstrapConfiguration(
                initdb = BootstrapInitDB(
                    database = postgresNameMapper.getDatabaseName(primary),
                    owner = primary.databaseOwnerName,
                    postInitApplicationSQL = primary.initSql?.let { listOf(it) }
                )
            ),
            storage = StorageConfiguration(
                storageClass = primary.getSpec().database.storage?.storageClass ?: primary.defaultStorageClass,
                size = primary.getSpec().database.storage?.size ?: primary.defaultStorageSize
            ),
            walStorage = primary.getWalStorage(context),
            backup = backupConfigurationProvider.getBackupConfiguration(primary, context),
            monitoring = MonitoringConfiguration(enablePodMonitor = true),
            resources = primary.databaseResources
        )
    }

    companion object {
        private const val MINIO_BACKUP_RETENTION_POLICY = "14d"
        private const val WAL_STORAGE_SIZE = "5Gi"
    }
}

/**
 * Only new clusters get a dedicated WAL volume.
 * CNPG can't remove it again once added, and adding it to an existing cluster restarts all instances.
 */
internal fun shouldHaveWalStorage(existing: PostgresCluster?) =
    existing == null || existing.spec?.walStorage != null
