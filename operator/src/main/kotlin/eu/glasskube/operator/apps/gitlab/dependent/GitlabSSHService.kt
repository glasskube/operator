package eu.glasskube.operator.apps.gitlab.dependent

import eu.glasskube.kubernetes.api.model.metadata
import eu.glasskube.kubernetes.api.model.namespace
import eu.glasskube.kubernetes.api.model.service
import eu.glasskube.kubernetes.api.model.servicePort
import eu.glasskube.kubernetes.api.model.spec
import eu.glasskube.operator.apps.gitlab.Gitlab
import eu.glasskube.operator.apps.gitlab.GitlabReconciler
import eu.glasskube.operator.apps.gitlab.resourceLabelSelector
import eu.glasskube.operator.apps.gitlab.resourceLabels
import eu.glasskube.operator.apps.gitlab.sshServiceName
import eu.glasskube.operator.config.ConfigService
import io.fabric8.kubernetes.api.model.Service
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResource
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.CRUDKubernetesDependentResource
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent
import io.javaoperatorsdk.operator.processing.dependent.workflow.Condition

@KubernetesDependent(informer = Informer(labelSelector = GitlabReconciler.SELECTOR))
class GitlabSSHService(private val configService: ConfigService) :
    CRUDKubernetesDependentResource<Service, Gitlab>(Service::class.java) {
    class ReconcileCondition : Condition<Service, Gitlab> {
        override fun isMet(
            dependentResource: DependentResource<Service, Gitlab>,
            primary: Gitlab,
            context: Context<Gitlab>
        ) = primary.spec.sshEnabled
    }

    override fun desired(primary: Gitlab, context: Context<Gitlab>) = service {
        metadata {
            name(primary.sshServiceName)
            namespace(primary.metadata.namespace)
            labels(primary.resourceLabels)
            annotations(configService.getCommonLoadBalancerAnnotations(primary))
        }
        spec {
            type = "LoadBalancer"
            selector = primary.resourceLabelSelector
            ports = listOf(
                servicePort {
                    port = 22
                    name = "ssh"
                }
            )
        }
    }
}
