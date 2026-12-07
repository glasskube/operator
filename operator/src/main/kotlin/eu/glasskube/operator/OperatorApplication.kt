package eu.glasskube.operator

import eu.glasskube.operator.apps.gitea.GiteaReconciler
import eu.glasskube.operator.apps.gitlab.GitlabReconciler
import eu.glasskube.operator.apps.gitlab.runner.GitlabRunnerReconciler
import eu.glasskube.operator.apps.keycloak.KeycloakReconciler
import eu.glasskube.operator.apps.matomo.MatomoReconciler
import eu.glasskube.operator.apps.metabase.MetabaseReconciler
import eu.glasskube.operator.apps.nextcloud.NextcloudReconciler
import eu.glasskube.operator.apps.vault.VaultReconciler
import eu.glasskube.operator.boot.InjectingDependentResourceFactory
import eu.glasskube.operator.boot.MinioBucketFinalizerCleanup
import eu.glasskube.operator.boot.OperatorConfig
import eu.glasskube.operator.config.ConfigGenerator
import eu.glasskube.operator.config.ConfigService
import eu.glasskube.operator.config.LabelSubstitutionService
import eu.glasskube.operator.infra.secrets.SecretGenerator
import eu.glasskube.operator.webhook.WebhookService
import okhttp3.OkHttpClient
import org.slf4j.LoggerFactory
import java.security.SecureRandom
import java.time.Duration
import kotlin.system.exitProcess

private val log = LoggerFactory.getLogger("eu.glasskube.operator.OperatorApplication")

fun main() {
    try {
        startOperator()
    } catch (e: Exception) {
        log.error("Operator failed to start", e)
        exitProcess(1)
    }
    Thread.currentThread().join()
}

private fun startOperator() {
    ReleaseInfo.load().print()

    val objectMapper = OperatorConfig.objectMapper()
    val kubernetesClient = OperatorConfig.kubernetesClient(objectMapper)
    val configService = ConfigService(kubernetesClient, LabelSubstitutionService())
        .apply { initializeConfigIfNeeded() }
    val webhookService = WebhookService(OkHttpClient(), objectMapper)

    MinioBucketFinalizerCleanup(kubernetesClient).run()

    val operator = OperatorConfig.operator(
        kubernetesClient,
        InjectingDependentResourceFactory(configService, objectMapper),
        listOf(
            ConfigGenerator(kubernetesClient, configService),
            SecretGenerator(SecureRandom.getInstanceStrong()),
            GiteaReconciler(webhookService),
            GitlabReconciler(webhookService),
            GitlabRunnerReconciler(),
            KeycloakReconciler(webhookService),
            MatomoReconciler(kubernetesClient, webhookService),
            MetabaseReconciler(webhookService),
            NextcloudReconciler(webhookService),
            VaultReconciler(webhookService)
        )
    )
    operator.installShutdownHook(Duration.ofSeconds(30))
    operator.start()
}
