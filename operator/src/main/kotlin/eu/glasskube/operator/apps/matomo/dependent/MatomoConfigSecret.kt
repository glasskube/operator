package eu.glasskube.operator.apps.matomo.dependent

import eu.glasskube.kubernetes.api.model.metadata
import eu.glasskube.kubernetes.api.model.namespace
import eu.glasskube.kubernetes.api.model.secret
import eu.glasskube.operator.apps.matomo.Matomo
import eu.glasskube.operator.apps.matomo.MatomoInstallConfig
import eu.glasskube.operator.apps.matomo.MatomoReconciler
import eu.glasskube.operator.apps.matomo.configSecretName
import eu.glasskube.operator.apps.matomo.resourceLabels
import eu.glasskube.utils.decodeBase64
import eu.glasskube.utils.encodeBase64
import io.fabric8.kubernetes.api.model.Secret
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.CRUDKubernetesDependentResource
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue

@KubernetesDependent(informer = Informer(labelSelector = MatomoReconciler.SELECTOR))
class MatomoConfigSecret(private val objectMapper: ObjectMapper) :
    CRUDKubernetesDependentResource<Secret, Matomo>(Secret::class.java) {
    override fun desired(primary: Matomo, context: Context<Matomo>) = secret {
        metadata {
            name(primary.configSecretName)
            namespace(primary.metadata.namespace)
            labels(primary.resourceLabels)
        }
        type = "Opaque"
        data = mapOf(MatomoDeployment.installJson to getInstallJson(primary, context).encodeBase64())
    }

    private fun getInstallJson(primary: Matomo, context: Context<Matomo>) = with(objectMapper) {
        MatomoConfigMap::class.java.getResourceAsStream("config.json")!!
            .use { readValue<MatomoInstallConfig>(it) }
            .apply {
                val smtp = primary.spec.smtp
                config.getValue("General").let { general ->
                    if (smtp == null) {
                        general["emails_enabled"] = 0
                    } else {
                        general["emails_enabled"] = 1
                        general["noreply_email_address"] = smtp.fromAddress
                    }
                }
                if (smtp != null) {
                    val authSecret = context.client.secrets()
                        .inNamespace(primary.metadata.namespace)
                        .withName(smtp.authSecret.name)
                        .require()
                    config["mail"] = mutableMapOf(
                        "transport" to "smtp",
                        "host" to smtp.host,
                        "port" to smtp.port,
                        "type" to "LOGIN",
                        "username" to authSecret.data.getValue("username").decodeBase64(),
                        "password" to authSecret.data.getValue("password").decodeBase64(),
                        "encryption" to
                            when (smtp.tlsEnabled) {
                                true -> when (smtp.port) {
                                    465, 2465 -> "ssl"
                                    else -> "tls"
                                }

                                false -> ""
                            }
                    )
                }
            }
            .let { writeValueAsString(it) }
    }
}
