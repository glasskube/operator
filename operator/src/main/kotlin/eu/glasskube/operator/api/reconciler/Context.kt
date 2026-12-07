package eu.glasskube.operator.api.reconciler

import io.fabric8.kubernetes.api.model.HasMetadata
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.processing.event.ResourceID
import java.util.Optional
import kotlin.jvm.optionals.getOrNull
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/**
 * Selects the secondary resource with the [ResourceID] returned by [resourceID]
 * among all secondary resources of a type.
 */
open class ResourceIDMatcherDiscriminator<R : HasMetadata, P : HasMetadata>(
    private val resourceID: (P) -> ResourceID
) {
    fun distinguish(resourceType: Class<R>, primary: P, context: Context<P>): Optional<R> {
        val id = resourceID(primary)
        return context.getSecondaryResourcesAsStream(resourceType)
            .filter { ResourceID.fromResource(it) == id }
            .findFirst()
    }
}

class LazyContextDelegate<out R, out P : HasMetadata>(
    private val context: Context<P>,
    private val valueSupplier: Context<P>.() -> R
) : ReadOnlyProperty<Any?, R> {
    private val value by lazy { valueSupplier.invoke(context) }
    override fun getValue(thisRef: Any?, property: KProperty<*>) = value
}

inline fun <reified R : Any> Context<*>.getSecondaryResource(): Optional<R> =
    getSecondaryResource(R::class.java)

inline fun <reified R : HasMetadata, P : HasMetadata> Context<P>.getSecondaryResource(
    discriminator: ResourceIDMatcherDiscriminator<R, P>
): Optional<R> =
    discriminator.distinguish(R::class.java, primaryResource, this)

inline fun <reified R : Any, P : HasMetadata> Context<P>.secondaryResource(): ReadOnlyProperty<Any?, R?> =
    LazyContextDelegate(this) { getSecondaryResource<R>().getOrNull() }

inline fun <reified R : HasMetadata, P : HasMetadata> Context<P>.secondaryResource(
    discriminator: ResourceIDMatcherDiscriminator<R, P>
): ReadOnlyProperty<Any?, R?> =
    LazyContextDelegate(this) { getSecondaryResource(discriminator).getOrNull() }

inline fun <reified R : Any, P : HasMetadata> Context<P>.requireSecondaryResource(): ReadOnlyProperty<Any?, R> =
    LazyContextDelegate(this) { getSecondaryResource<R>().orElseThrow() }

inline fun <reified R : HasMetadata, P : HasMetadata> Context<P>.requireSecondaryResource(
    discriminator: ResourceIDMatcherDiscriminator<R, P>
): ReadOnlyProperty<Any?, R> =
    LazyContextDelegate(this) { getSecondaryResource(discriminator).orElseThrow() }
