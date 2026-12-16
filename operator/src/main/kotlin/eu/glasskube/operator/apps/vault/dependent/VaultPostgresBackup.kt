package eu.glasskube.operator.apps.vault.dependent

import eu.glasskube.operator.apps.vault.Vault
import eu.glasskube.operator.apps.vault.VaultReconciler
import eu.glasskube.operator.generic.dependent.postgres.DependentPostgresScheduledBackup
import eu.glasskube.operator.generic.dependent.postgres.PostgresWithBackupsSpecCondition
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent(informer = Informer(labelSelector = VaultReconciler.SELECTOR))
class VaultPostgresBackup : DependentPostgresScheduledBackup<Vault>(Vault.Postgres) {
    internal class ReconcilePrecondition : PostgresWithBackupsSpecCondition<Vault>()
}
