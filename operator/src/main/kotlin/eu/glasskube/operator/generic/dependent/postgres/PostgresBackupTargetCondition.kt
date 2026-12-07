package eu.glasskube.operator.generic.dependent.postgres

import eu.glasskube.operator.api.reconciler.getSecondaryResource
import eu.glasskube.operator.apps.common.database.ResourceWithDatabaseSpec
import eu.glasskube.operator.apps.common.database.postgres.PostgresDatabaseSpec
import eu.glasskube.operator.infra.minio.MinioBucket
import eu.glasskube.operator.infra.postgres.ScheduledBackup
import io.fabric8.kubernetes.api.model.HasMetadata
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResource
import io.javaoperatorsdk.operator.processing.dependent.workflow.Condition

abstract class PostgresBackupTargetCondition<P> : Condition<ScheduledBackup, P>
    where P : HasMetadata, P : ResourceWithDatabaseSpec<PostgresDatabaseSpec> {

    override fun isMet(dependentResource: DependentResource<ScheduledBackup, P>, primary: P, context: Context<P>) =
        primary.getSpec().database.backups != null || context.getSecondaryResource<MinioBucket>().isPresent
}
