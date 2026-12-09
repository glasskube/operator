package eu.glasskube.operator.generic.dependent.postgres

import eu.glasskube.operator.apps.common.database.ResourceWithDatabaseSpec
import eu.glasskube.operator.apps.common.database.postgres.PostgresDatabaseSpec
import eu.glasskube.operator.infra.minio.MinioBucket
import io.fabric8.kubernetes.api.model.HasMetadata
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResource
import io.javaoperatorsdk.operator.processing.dependent.workflow.Condition

/**
 * MinIO buckets are no longer created for new resources.
 * An existing bucket is kept as long as the resource has no backups spec.
 */
abstract class ExistingMinioBucketCondition<P> : Condition<MinioBucket, P>
    where P : HasMetadata, P : ResourceWithDatabaseSpec<PostgresDatabaseSpec> {

    override fun isMet(dependentResource: DependentResource<MinioBucket, P>, primary: P, context: Context<P>) =
        primary.getSpec().database.backups == null && dependentResource.getSecondaryResource(primary, context).isPresent
}
