package eu.glasskube.operator.generic.dependent.backups

import eu.glasskube.kubernetes.api.model.metadata
import eu.glasskube.kubernetes.api.model.secretKeySelector
import eu.glasskube.operator.Environment
import eu.glasskube.operator.apps.common.backup.ResourceWithBackups
import eu.glasskube.operator.infra.velero.VeleroBackupStorageLocation
import eu.glasskube.operator.infra.velero.veleroBackupStorageLocation
import io.fabric8.kubernetes.api.model.HasMetadata
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.CRUDNoGCKubernetesDependentResource
import io.javaoperatorsdk.operator.processing.event.ResourceID

abstract class DependentVeleroBackupStorageLocation<P> :
    CRUDNoGCKubernetesDependentResource<VeleroBackupStorageLocation, P>(VeleroBackupStorageLocation::class.java),
    BackupDependentResource<P>
    where P : HasMetadata, P : ResourceWithBackups {

    override fun targetSecondaryResourceID(primary: P, context: Context<P>) =
        ResourceID(primary.velero.resourceNameWithNamespace, Environment.VELERO_NAMESPACE)

    override fun desired(primary: P, context: Context<P>) =
        veleroBackupStorageLocation {
            val backupsSpec = primary.getSpec().requireBackups()

            metadata {
                name(primary.velero.resourceNameWithNamespace)
                namespace(Environment.VELERO_NAMESPACE)
                labels(primary.velero.resourceLabels)
            }

            spec = backupsSpec.s3.run {
                VeleroBackupStorageLocation.Spec(
                    objectStorage = VeleroBackupStorageLocation.Spec.ObjectStorage(
                        bucket = bucket
                    ),
                    credential = secretKeySelector(primary.velero.resourceNameWithNamespace, "cloud"),
                    config = VeleroBackupStorageLocation.Spec.Config(
                        region = region,
                        s3Url = endpoint,
                        s3ForcePathStyle = VeleroBackupStorageLocation.Spec.Config.S3ForcePathStyle.from(usePathStyle)
                    )
                )
            }
        }
}
