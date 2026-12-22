package eu.glasskube.operator.generic.dependent.postgres

import eu.glasskube.kubernetes.api.model.metadata
import eu.glasskube.operator.apps.common.database.postgres.PostgresBackupsSpec
import eu.glasskube.operator.apps.common.database.postgres.PostgresDatabaseSpec
import eu.glasskube.operator.apps.gitea.Gitea
import eu.glasskube.operator.apps.gitea.GiteaSpec
import eu.glasskube.operator.infra.postgres.ScheduledBackup
import io.fabric8.kubernetes.api.model.SecretKeySelector
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResource
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock

class PostgresWithBackupsSpecConditionTest {
    private val condition = object : PostgresWithBackupsSpecCondition<Gitea>() {}

    @Suppress("UNCHECKED_CAST")
    private val context = mock(Context::class.java) as Context<Gitea>

    @Suppress("UNCHECKED_CAST")
    private val dependent = mock(DependentResource::class.java) as DependentResource<ScheduledBackup, Gitea>

    @Test
    fun `scheduled backup exists with backups spec`() {
        assertTrue(condition.isMet(dependent, gitea(backups = backupsSpec()), context))
    }

    @Test
    fun `no scheduled backup without backups spec`() {
        assertFalse(condition.isMet(dependent, gitea(backups = null), context))
    }

    private fun gitea(backups: PostgresBackupsSpec?) = Gitea().apply {
        metadata {
            name("test")
            namespace("default")
        }
        spec = GiteaSpec(
            host = "git.example.com",
            database = PostgresDatabaseSpec(backups = backups),
            backups = null,
            storage = null
        )
    }

    private fun backupsSpec() = PostgresBackupsSpec(
        schedule = null,
        retentionPolicy = null,
        s3 = PostgresBackupsSpec.S3Spec(
            endpoint = null,
            regionSecret = null,
            bucket = "bucket",
            accessKeySecret = SecretKeySelector("access", "secret", false),
            secretKeySecret = SecretKeySelector("secret", "secret", false)
        )
    )
}
