package eu.glasskube.operator.boot

import eu.glasskube.utils.logger
import io.javaoperatorsdk.operator.api.config.ControllerConfiguration
import io.javaoperatorsdk.operator.api.config.dependent.DependentResourceSpec
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResource
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResourceFactory

/**
 * Creates dependent resources through their public constructor, passing
 * the given services as constructor arguments matched by type.
 */
class InjectingDependentResourceFactory(private vararg val services: Any) :
    DependentResourceFactory<ControllerConfiguration<*>, DependentResourceSpec<*, *, *>> {

    override fun createFrom(
        spec: DependentResourceSpec<*, *, *>,
        controllerConfiguration: ControllerConfiguration<*>
    ): DependentResource<*, *> {
        log.debug("Creating dependent resource {}", spec.name)
        return newInstance(spec.dependentResourceClass)
            .also { configure(it, spec, controllerConfiguration) }
    }

    override fun associatedResourceType(spec: DependentResourceSpec<*, *, *>): Class<*> =
        newInstance(spec.dependentResourceClass).resourceType()

    internal fun <T : Any> newInstance(type: Class<T>): T {
        val constructor = type.constructors.singleOrNull()
            ?: throw IllegalStateException("${type.name} must have exactly one public constructor")
        val arguments = constructor.parameterTypes.map { parameterType ->
            services.singleOrNull { parameterType.isInstance(it) }
                ?: throw IllegalStateException("No service of type ${parameterType.name} to create ${type.name}")
        }
        return type.cast(constructor.newInstance(*arguments.toTypedArray()))
    }

    companion object {
        private val log = logger()
    }
}
