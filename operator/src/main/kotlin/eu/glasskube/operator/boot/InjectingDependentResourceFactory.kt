package eu.glasskube.operator.boot

import eu.glasskube.utils.logger
import io.javaoperatorsdk.operator.api.config.ControllerConfiguration
import io.javaoperatorsdk.operator.api.config.dependent.DependentResourceConfigurationResolver
import io.javaoperatorsdk.operator.api.config.dependent.DependentResourceSpec
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResource
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResourceFactory

/**
 * Creates dependent resources through their public constructor, passing
 * the given services as constructor arguments matched by type.
 */
class InjectingDependentResourceFactory(private vararg val services: Any) :
    DependentResourceFactory<ControllerConfiguration<*>> {

    override fun createFrom(
        spec: DependentResourceSpec<*, *>,
        configuration: ControllerConfiguration<*>
    ): DependentResource<*, *> {
        log.debug("Creating dependent resource {}", spec.name)
        return newInstance(spec.dependentResourceClass)
            .also { DependentResourceConfigurationResolver.configure(it, spec, configuration) }
    }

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
