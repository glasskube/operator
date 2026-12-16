package eu.glasskube.operator.apps.keycloak.dependent

import eu.glasskube.operator.apps.keycloak.Keycloak
import eu.glasskube.operator.apps.keycloak.KeycloakReconciler
import eu.glasskube.operator.generic.dependent.postgres.DependentPostgresScheduledBackup
import eu.glasskube.operator.generic.dependent.postgres.PostgresWithBackupsSpecCondition
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent(informer = Informer(labelSelector = KeycloakReconciler.SELECTOR))
class KeycloakPostgresBackup : DependentPostgresScheduledBackup<Keycloak>(Keycloak.Postgres) {
    internal class ReconcilePrecondition : PostgresWithBackupsSpecCondition<Keycloak>()
}
