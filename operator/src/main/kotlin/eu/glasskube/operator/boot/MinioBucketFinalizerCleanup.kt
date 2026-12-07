package eu.glasskube.operator.boot

import eu.glasskube.kubernetes.api.model.loggingId
import eu.glasskube.operator.Environment
import eu.glasskube.operator.infra.minio.MinioBucket
import eu.glasskube.utils.logger
import io.fabric8.kubernetes.client.KubernetesClient
import io.javaoperatorsdk.operator.ReconcilerUtils
import org.springframework.stereotype.Component

/**
 * Removes the finalizer of the former MinioBucket reconciler.
 * Without a controller handling it, MinioBucket objects would never finish deleting.
 */
@Component
class MinioBucketFinalizerCleanup(private val kubernetesClient: KubernetesClient) {
    private val finalizer = ReconcilerUtils.getDefaultFinalizerName(MinioBucket::class.java)

    fun run() {
        runCatching { buckets().list().items }
            .onFailure { log.warn("could not list MinioBucket objects, skipping finalizer cleanup", it) }
            .getOrDefault(emptyList())
            .filter { it.hasFinalizer(finalizer) }
            .forEach { bucket ->
                runCatching { kubernetesClient.resource(bucket).edit { it.apply { removeFinalizer(finalizer) } } }
                    .onSuccess { log.info("removed finalizer {} from {}", finalizer, bucket.loggingId) }
                    .onFailure { log.warn("could not remove finalizer {} from {}", finalizer, bucket.loggingId, it) }
            }
    }

    private fun buckets() =
        kubernetesClient.resources(MinioBucket::class.java).let { resources ->
            when (val namespace = managedNamespace) {
                null -> resources.inAnyNamespace()
                else -> resources.inNamespace(namespace)
            }
        }

    private val managedNamespace: String?
        get() = when (Environment.MANAGE_CURRENT_NAMESPACE) {
            "true", "yes", "1" -> kubernetesClient.namespace
            else -> Environment.MANAGE_NAMESPACE
        }

    companion object {
        @JvmStatic
        private val log = logger()
    }
}
