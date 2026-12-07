package eu.glasskube.operator.apps.gitea.dependent

import eu.glasskube.operator.apps.gitea.Gitea
import eu.glasskube.operator.apps.gitea.GiteaReconciler
import eu.glasskube.operator.generic.dependent.postgres.DependentPostgresScheduledBackup
import eu.glasskube.operator.generic.dependent.postgres.PostgresWithBackupsSpecCondition
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent(informer = Informer(labelSelector = GiteaReconciler.SELECTOR))
class GiteaPostgresBackup : DependentPostgresScheduledBackup<Gitea>(Gitea.Postgres) {
    internal class ReconcilePrecondition : PostgresWithBackupsSpecCondition<Gitea>()
}
