package eu.glasskube.operator.apps.gitlab.dependent

import eu.glasskube.operator.apps.gitlab.Gitlab
import eu.glasskube.operator.apps.gitlab.GitlabReconciler
import eu.glasskube.operator.generic.dependent.postgres.DependentPostgresScheduledBackup
import eu.glasskube.operator.generic.dependent.postgres.PostgresBackupTargetCondition
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent(informer = Informer(labelSelector = GitlabReconciler.SELECTOR))
class GitlabPostgresBackup : DependentPostgresScheduledBackup<Gitlab>(Gitlab.Postgres) {
    internal class ReconcilePrecondition : PostgresBackupTargetCondition<Gitlab>()
}
