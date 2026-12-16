package eu.glasskube.operator.apps.matomo.dependent

import eu.glasskube.operator.apps.matomo.Matomo
import eu.glasskube.operator.apps.matomo.MatomoReconciler
import eu.glasskube.operator.apps.matomo.databaseSecretName
import eu.glasskube.operator.apps.matomo.dependent.MatomoMariaDB.Companion.MATOMO_DATABASE_PASSWORD
import eu.glasskube.operator.apps.matomo.dependent.MatomoMariaDB.Companion.ROOT_DATABASE_PASSWORD
import eu.glasskube.operator.apps.matomo.resourceLabels
import eu.glasskube.operator.generic.dependent.GeneratedSecret
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent

@KubernetesDependent(informer = Informer(labelSelector = MatomoReconciler.SELECTOR))
class MatomoDatabaseSecret : GeneratedSecret<Matomo>() {
    override val Matomo.generatedSecretName get() = databaseSecretName
    override val Matomo.generatedSecretLabels get() = resourceLabels
    override val generatedKeys get() = arrayOf(MATOMO_DATABASE_PASSWORD, ROOT_DATABASE_PASSWORD)
}
