package eu.glasskube.operator.generic.dependent.postgres

import eu.glasskube.kubernetes.api.model.metadata
import eu.glasskube.operator.apps.common.database.postgres.PostgresBackupsSpec
import eu.glasskube.operator.apps.common.database.postgres.PostgresDatabaseSpec
import eu.glasskube.operator.apps.gitea.Gitea
import eu.glasskube.operator.apps.gitea.GiteaSpec
import eu.glasskube.operator.infra.minio.MinioBucket
import eu.glasskube.operator.infra.postgres.ScheduledBackup
import io.fabric8.kubernetes.api.model.SecretKeySelector
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.dependent.DependentResource
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.util.Optional

class PostgresBackupConditionsTest {
    private val existingBucketCondition = object : ExistingMinioBucketCondition<Gitea>() {}
    private val backupTargetCondition = object : PostgresBackupTargetCondition<Gitea>() {}

    @Suppress("UNCHECKED_CAST")
    private val context = mock(Context::class.java) as Context<Gitea>

    @Suppress("UNCHECKED_CAST")
    private val bucketDependent = mock(DependentResource::class.java) as DependentResource<MinioBucket, Gitea>

    @Suppress("UNCHECKED_CAST")
    private val backupDependent = mock(DependentResource::class.java) as DependentResource<ScheduledBackup, Gitea>

    @Test
    fun `existing bucket is kept without backups spec`() {
        val gitea = gitea(backups = null)
        givenBucket(gitea, present = true)
        assertTrue(existingBucketCondition.isMet(bucketDependent, gitea, context))
    }

    @Test
    fun `no bucket is created for new resources`() {
        val gitea = gitea(backups = null)
        givenBucket(gitea, present = false)
        assertFalse(existingBucketCondition.isMet(bucketDependent, gitea, context))
    }

    @Test
    fun `existing bucket is removed once a backups spec is set`() {
        val gitea = gitea(backups = backupsSpec())
        givenBucket(gitea, present = true)
        assertFalse(existingBucketCondition.isMet(bucketDependent, gitea, context))
    }

    @Test
    fun `scheduled backup exists with backups spec`() {
        val gitea = gitea(backups = backupsSpec())
        givenBucket(gitea, present = false)
        assertTrue(backupTargetCondition.isMet(backupDependent, gitea, context))
    }

    @Test
    fun `scheduled backup exists with existing bucket`() {
        val gitea = gitea(backups = null)
        givenBucket(gitea, present = true)
        assertTrue(backupTargetCondition.isMet(backupDependent, gitea, context))
    }

    @Test
    fun `no scheduled backup without backup target`() {
        val gitea = gitea(backups = null)
        givenBucket(gitea, present = false)
        assertFalse(backupTargetCondition.isMet(backupDependent, gitea, context))
    }

    private fun givenBucket(gitea: Gitea, present: Boolean) {
        val bucket = if (present) Optional.of(MinioBucket()) else Optional.empty()
        `when`(bucketDependent.getSecondaryResource(gitea, context)).thenReturn(bucket)
        `when`(context.getSecondaryResource(MinioBucket::class.java)).thenReturn(bucket)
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
