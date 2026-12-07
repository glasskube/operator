package eu.glasskube.operator.apps.metabase.dependent

import eu.glasskube.operator.apps.metabase.Metabase
import eu.glasskube.operator.apps.metabase.MetabaseReconciler
import eu.glasskube.operator.generic.dependent.postgres.DependentPostgresScheduledBackup
import eu.glasskube.operator.generic.dependent.postgres.PostgresWithBackupsSpecCondition
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent(informer = Informer(labelSelector = MetabaseReconciler.SELECTOR))
class MetabasePostgresBackup : DependentPostgresScheduledBackup<Metabase>(Metabase.Postgres) {
    internal class ReconcilePrecondition : PostgresWithBackupsSpecCondition<Metabase>()
}
