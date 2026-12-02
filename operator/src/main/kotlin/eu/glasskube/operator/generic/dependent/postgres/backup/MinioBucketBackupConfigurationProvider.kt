package eu.glasskube.operator.generic.dependent.postgres.backup

import eu.glasskube.kubernetes.api.model.secretKeySelector
import eu.glasskube.operator.Environment
import eu.glasskube.operator.api.reconciler.getSecondaryResource
import eu.glasskube.operator.infra.minio.MinioBucket
import eu.glasskube.operator.infra.minio.bucketName
import eu.glasskube.operator.infra.minio.secretName
import eu.glasskube.operator.infra.postgres.BackupConfiguration
import eu.glasskube.operator.infra.postgres.BarmanObjectStoreConfiguration
import eu.glasskube.operator.infra.postgres.CompressionType
import eu.glasskube.operator.infra.postgres.DataBackupConfiguration
import eu.glasskube.operator.infra.postgres.S3Credentials
import eu.glasskube.operator.infra.postgres.WalBackupConfiguration
import io.fabric8.kubernetes.api.model.HasMetadata
import io.javaoperatorsdk.operator.api.reconciler.Context
import kotlin.jvm.optionals.getOrNull

open class MinioBucketBackupConfigurationProvider<P : HasMetadata>(
    private val defaultRetentionPolicyProvider: DefaultRetentionPolicyProvider<P>
) : PostgresBackupConfigurationProvider<P> {
    override fun getBackupConfiguration(primary: P, context: Context<P>) =
        context.getSecondaryResource<MinioBucket>().getOrNull()?.let { bucket ->
            BackupConfiguration(
                BarmanObjectStoreConfiguration(
                    endpointURL = "http://${Environment.MINIO_HOST_NAME}.${Environment.NAMESPACE}:9000",
                    destinationPath = "s3://${bucket.bucketName}",
                    s3Credentials = S3Credentials(
                        secretKeySelector(bucket.secretName, MinioBucket.USERNAME_KEY),
                        secretKeySelector(bucket.secretName, MinioBucket.PASSWORD_KEY)
                    ),
                    wal = WalBackupConfiguration(CompressionType.GZIP),
                    data = DataBackupConfiguration(CompressionType.GZIP)
                ),
                retentionPolicy = defaultRetentionPolicyProvider.run { primary.getDefaultRetentionPolicy() }
            )
        }
}
