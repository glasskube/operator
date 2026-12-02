package eu.glasskube.kubernetes.api.model.apps

import io.fabric8.kubernetes.api.model.apps.Deployment

val Deployment.isReady get() = status?.readyReplicas?.let { it > 0 } ?: false
