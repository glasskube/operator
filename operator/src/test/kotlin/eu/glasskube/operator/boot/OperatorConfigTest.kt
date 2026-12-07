package eu.glasskube.operator.boot

import eu.glasskube.operator.apps.gitea.Gitea
import eu.glasskube.operator.apps.gitea.GiteaReconciler
import eu.glasskube.operator.apps.gitlab.GitlabReconciler
import eu.glasskube.operator.apps.gitlab.runner.GitlabRunnerReconciler
import eu.glasskube.operator.apps.keycloak.KeycloakReconciler
import eu.glasskube.operator.apps.matomo.MatomoReconciler
import eu.glasskube.operator.apps.metabase.MetabaseReconciler
import eu.glasskube.operator.apps.nextcloud.NextcloudReconciler
import eu.glasskube.operator.apps.vault.VaultReconciler
import eu.glasskube.operator.config.ConfigGenerator
import eu.glasskube.operator.config.ConfigService
import eu.glasskube.operator.config.LabelSubstitutionService
import eu.glasskube.operator.infra.postgres.ScheduledBackup
import eu.glasskube.operator.infra.secrets.SecretGenerator
import eu.glasskube.operator.webhook.WebhookService
import io.fabric8.kubernetes.api.model.FieldsV1
import io.fabric8.kubernetes.api.model.ManagedFieldsEntry
import io.fabric8.kubernetes.api.model.ObjectMeta
import io.fabric8.kubernetes.client.ConfigBuilder
import io.fabric8.kubernetes.client.KubernetesClientBuilder
import io.fabric8.kubernetes.client.utils.KubernetesSerialization
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.Random

class OperatorConfigTest {
    private val objectMapper = OperatorConfig.objectMapper()
    private val serialization = KubernetesSerialization(objectMapper, true)

    @Test
    fun `clone keeps managedFields`() {
        val fieldsV1 = FieldsV1().apply {
            setAdditionalProperty("f:metadata", mapOf("f:labels" to mapOf("f:app" to emptyMap<String, Any>())))
        }
        val backup = ScheduledBackup().apply {
            metadata = ObjectMeta().apply {
                name = "backup"
                namespace = "default"
                managedFields = listOf(ManagedFieldsEntry().apply { this.fieldsV1 = fieldsV1 })
            }
        }

        val clone = serialization.clone(backup)

        assertEquals(fieldsV1.additionalProperties, clone.metadata.managedFields.single().fieldsV1.additionalProperties)
    }

    @Test
    fun `resources are deserialized with Kotlin defaults`() {
        val gitea = serialization.unmarshal(
            """
            apiVersion: glasskube.eu/v1alpha1
            kind: Gitea
            metadata:
              name: gitea
            spec:
              host: git.example.com
              registrationEnabled: null
              smtp:
                host: smtp.example.com
                fromAddress: git@example.com
                authSecret:
                  name: smtp
            """.trimIndent(),
            Gitea::class.java
        )

        assertEquals("git.example.com", gitea.spec.sshHost)
        assertEquals(1, gitea.spec.replicas)
        assertEquals(false, gitea.spec.registrationEnabled)
        assertEquals(587, gitea.spec.smtp?.port)
    }

    @Test
    fun `all reconcilers can be registered`() {
        val kubernetesClient = KubernetesClientBuilder()
            .withConfig(ConfigBuilder().withMasterUrl("https://127.0.0.1:1").build())
            .withKubernetesSerialization(serialization)
            .build()
        val configService = ConfigService(kubernetesClient, LabelSubstitutionService())
        val webhookService = WebhookService(OkHttpClient(), objectMapper)

        val operator = OperatorConfig.operator(
            kubernetesClient,
            InjectingDependentResourceFactory(configService, objectMapper),
            listOf(
                ConfigGenerator(kubernetesClient, configService),
                SecretGenerator(Random()),
                GiteaReconciler(webhookService),
                GitlabReconciler(webhookService),
                GitlabRunnerReconciler(),
                KeycloakReconciler(webhookService),
                MetabaseReconciler(webhookService),
                NextcloudReconciler(webhookService),
                VaultReconciler(webhookService)
            )
        )
        // MatomoReconciler's registration condition needs a reachable API server
        operator.register(MatomoReconciler(kubernetesClient, webhookService))

        assertEquals(10, operator.registeredControllersNumber)
    }
}
