package eu.glasskube.operator.api.reconciler

import io.fabric8.kubernetes.api.model.HasMetadata
import io.javaoperatorsdk.operator.api.config.informer.InformerEventSourceConfiguration
import io.javaoperatorsdk.operator.api.reconciler.EventSourceContext
import io.javaoperatorsdk.operator.processing.event.source.informer.InformerEventSource

/**
 * Creates a new InformerEventSource from this context.
 *
 * @param name
 * Name of the event source, dependent resources can refer to it with `useEventSourceWithName`.
 * @param labelSelector
 * Kubernetes label selector the event source should use.
 * While not required by the Informer API, we enforce setting a label selector
 * to prevent accidentally getting too many resources from the Kubernetes API.
 * @param customizer
 * Can be used to make additional changes to the InformerEventSourceConfiguration. (optional)
 */
inline fun <reified T : HasMetadata, P : HasMetadata> EventSourceContext<P>.informerEventSource(
    name: String,
    labelSelector: String,
    customizer: InformerEventSourceConfiguration.Builder<T>.() -> Unit = {}
) = InformerEventSource<T, P>(
    InformerEventSourceConfiguration.from(T::class.java, primaryResourceClass)
        .withName(name)
        .withLabelSelector(labelSelector)
        .apply(customizer)
        .build()
)
