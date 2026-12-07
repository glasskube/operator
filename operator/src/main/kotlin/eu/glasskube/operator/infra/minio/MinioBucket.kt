package eu.glasskube.operator.infra.minio

import eu.glasskube.utils.resourceHash
import io.fabric8.kubernetes.api.model.Namespaced
import io.fabric8.kubernetes.client.CustomResource
import io.fabric8.kubernetes.model.annotation.Group
import io.fabric8.kubernetes.model.annotation.Version

@Group("glasskube.eu")
@Version("v1alpha1")
class MinioBucket : CustomResource<MinioBucketSpec, MinioBucketStatus>(), Namespaced {
    companion object {
        internal const val USERNAME_KEY = "username"
        internal const val PASSWORD_KEY = "password"
    }
}

fun minioBucket(block: MinioBucket.() -> Unit) = MinioBucket().apply(block)
val MinioBucket.genericResourceName get() = "${metadata.name}-bucket"
internal val MinioBucket.defaultBucketName
    get() = "${metadata.name}-${metadata.namespace}"
        .let { if (it.length > 63) "${it.substring(0, 54)}-${it.resourceHash}" else it }
val MinioBucket.bucketName get() = spec.bucketNameOverride ?: defaultBucketName
val MinioBucket.secretName get() = spec.userSecret?.name ?: genericResourceName
