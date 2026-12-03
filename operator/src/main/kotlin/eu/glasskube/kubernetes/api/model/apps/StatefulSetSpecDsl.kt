package eu.glasskube.kubernetes.api.model.apps

import eu.glasskube.kubernetes.api.annotation.KubernetesDslMarker
import io.fabric8.kubernetes.api.model.LabelSelector
import io.fabric8.kubernetes.api.model.PersistentVolumeClaim
import io.fabric8.kubernetes.api.model.PodTemplateSpec
import io.fabric8.kubernetes.api.model.apps.StatefulSetSpec
import io.fabric8.kubernetes.api.model.apps.StatefulSetSpecBuilder

@KubernetesDslMarker
class StatefulSetSpecDsl private constructor() {
    private val builder = StatefulSetSpecBuilder()

    fun selector(block: (@KubernetesDslMarker LabelSelector).() -> Unit) {
        builder.withSelector(LabelSelector().apply(block))
    }

    fun serviceName(serviceName: String) {
        builder.withServiceName(serviceName)
    }

    fun replicas(replicas: Int) {
        builder.withReplicas(replicas)
    }

    fun volumeClaimTemplates(block: VolumeClaimTemplatesDsl.() -> Unit) {
        VolumeClaimTemplatesDsl().apply(block)
    }

    fun template(block: PodTemplateSpec.() -> Unit) {
        builder.withTemplate(PodTemplateSpec().apply(block))
    }

    private fun build(): StatefulSetSpec = builder.build()

    inner class VolumeClaimTemplatesDsl {
        fun volumeClaimTemplate(block: PersistentVolumeClaim.() -> Unit) {
            builder.addToVolumeClaimTemplates(PersistentVolumeClaim().apply(block))
        }
    }

    companion object {
        fun (StatefulSetSpecDsl.() -> Unit).build() = StatefulSetSpecDsl().apply(this).build()
    }
}
