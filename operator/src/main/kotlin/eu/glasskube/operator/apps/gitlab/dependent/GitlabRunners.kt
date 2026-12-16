package eu.glasskube.operator.apps.gitlab.dependent

import eu.glasskube.kubernetes.api.model.metadata
import eu.glasskube.operator.apps.gitlab.Gitlab
import eu.glasskube.operator.apps.gitlab.GitlabReconciler
import eu.glasskube.operator.apps.gitlab.GitlabRunnerSpecTemplate
import eu.glasskube.operator.apps.gitlab.resourceLabels
import eu.glasskube.operator.apps.gitlab.runner.GitlabRunner
import eu.glasskube.operator.apps.gitlab.runner.GitlabRunnerSpec
import eu.glasskube.operator.apps.gitlab.runner.gitlabRunner
import eu.glasskube.operator.apps.gitlab.tokenHash
import io.fabric8.kubernetes.api.model.LocalObjectReference
import io.javaoperatorsdk.operator.api.config.informer.Informer
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.processing.dependent.KubernetesBulkDependentResource
import io.javaoperatorsdk.operator.processing.dependent.Matcher
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.CRUDKubernetesDependentResource
import io.javaoperatorsdk.operator.processing.dependent.kubernetes.KubernetesDependent
import io.javaoperatorsdk.operator.processing.event.ResourceID
import java.util.function.Predicate

@KubernetesDependent(informer = Informer(labelSelector = GitlabReconciler.SELECTOR))
class GitlabRunners :
    CRUDKubernetesDependentResource<GitlabRunner, Gitlab>(GitlabRunner::class.java),
    KubernetesBulkDependentResource<GitlabRunner, Gitlab> {

    fun desired(primary: Gitlab, template: GitlabRunnerSpecTemplate) = gitlabRunner {
        metadata {
            name("${primary.metadata.name}-${template.tokenHash}")
            namespace(primary.metadata.namespace)
            labels(primary.resourceLabels)
        }
        spec = GitlabRunnerSpec(
            concurrency = template.concurrency,
            token = template.token,
            gitlab = LocalObjectReference(primary.metadata.name)
        ).let { runnerSpec ->
            template.version?.let { runnerSpec.copy(version = it) } ?: runnerSpec
        }
    }

    override fun desiredResources(primary: Gitlab, context: Context<Gitlab>) =
        primary.spec.runners
            .map { desired(primary, it) }
            .associateBy { ResourceID.fromResource(it) }

    override fun secondaryResourceFilter(primary: Gitlab, context: Context<Gitlab>) =
        Predicate<GitlabRunner> { it.metadata.name.startsWith(primary.metadata.name) }

    override fun match(
        actualResource: GitlabRunner,
        desired: GitlabRunner,
        primary: Gitlab,
        context: Context<Gitlab>
    ): Matcher.Result<GitlabRunner> =
        super<CRUDKubernetesDependentResource>.match(actualResource, desired, primary, context)
}
