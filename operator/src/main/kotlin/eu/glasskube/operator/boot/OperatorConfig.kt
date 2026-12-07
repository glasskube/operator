package eu.glasskube.operator.boot

import eu.glasskube.operator.Environment
import eu.glasskube.operator.api.reconciler.HasRegistrationCondition
import eu.glasskube.utils.logger
import io.fabric8.kubernetes.api.model.HasMetadata
import io.fabric8.kubernetes.client.KubernetesClient
import io.fabric8.kubernetes.client.KubernetesClientBuilder
import io.fabric8.kubernetes.client.utils.KubernetesSerialization
import io.javaoperatorsdk.operator.Operator
import io.javaoperatorsdk.operator.RegisteredController
import io.javaoperatorsdk.operator.api.config.ControllerConfigurationOverrider
import io.javaoperatorsdk.operator.api.reconciler.Constants
import io.javaoperatorsdk.operator.api.reconciler.Reconciler
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinFeature
import tools.jackson.module.kotlin.kotlinModule
import java.time.Duration

object OperatorConfig {
    private val log = logger()

    // Jackson 3 defaults would e.g. reject null for primitives instead of applying the Kotlin default
    fun objectMapper(): ObjectMapper =
        JsonMapper.builderWithJackson2Defaults()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .addModule(kotlinModule { enable(KotlinFeature.NullIsSameAsDefault) })
            .build()

    fun kubernetesClient(objectMapper: ObjectMapper): KubernetesClient =
        KubernetesClientBuilder()
            .withKubernetesSerialization(KubernetesSerialization(objectMapper, true))
            .build()

    fun operator(
        kubernetesClient: KubernetesClient,
        dependentResourceFactory: InjectingDependentResourceFactory,
        reconcilers: List<Reconciler<*>>
    ) = Operator {
        it.withKubernetesClient(kubernetesClient)
        it.withDependentResourceFactory(dependentResourceFactory)
        // Patching with SSA would make the operator own all fields of the primary resources
        it.withUseSSAToPatchPrimaryResource(false)
        // Must stay below the pod's terminationGracePeriodSeconds (default 30s)
        it.withReconciliationTerminationTimeout(Duration.ofSeconds(20))
    }.apply {
        reconcilers.forEach {
            if (it !is HasRegistrationCondition || it.isRegistrationEnabled) {
                registerForNamespaceOrCluster(it)
            } else {
                log.warn(
                    listOfNotNull(
                        "Reconciler was not registered because it's registration condition is not met: ${it.javaClass.name}.",
                        it.registrationConditionHint,
                        "Resources managed by this controller will not be reconciled!"
                    ).joinToString(" ")
                )
            }
        }
    }

    private fun <T : HasMetadata> Operator.registerForNamespaceOrCluster(reconciler: Reconciler<T>): RegisteredController<T> =
        register(reconciler) { it.settingNamespaceFromEnv() }

    private fun <T : HasMetadata> ControllerConfigurationOverrider<T>.settingNamespaceFromEnv(): ControllerConfigurationOverrider<T> =
        when (Environment.MANAGE_CURRENT_NAMESPACE) {
            "true", "yes", "1" -> settingNamespace(Constants.WATCH_CURRENT_NAMESPACE)
            else -> when (val namespace = Environment.MANAGE_NAMESPACE) {
                null -> this
                else -> settingNamespace(namespace)
            }
        }
}
