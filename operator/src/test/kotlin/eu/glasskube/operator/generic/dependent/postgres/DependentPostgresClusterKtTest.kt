package eu.glasskube.operator.generic.dependent.postgres

import eu.glasskube.operator.infra.postgres.ClusterSpec
import eu.glasskube.operator.infra.postgres.StorageConfiguration
import eu.glasskube.operator.infra.postgres.postgresCluster
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DependentPostgresClusterKtTest {
    @Test
    fun `new cluster gets WAL storage`() {
        assertTrue(shouldHaveWalStorage(null))
    }

    @Test
    fun `existing cluster without WAL storage is not changed`() {
        assertFalse(shouldHaveWalStorage(postgresCluster { spec = ClusterSpec(instances = 1) }))
    }

    @Test
    fun `existing cluster with WAL storage keeps it`() {
        val cluster = postgresCluster {
            spec = ClusterSpec(instances = 1, walStorage = StorageConfiguration(size = "5Gi"))
        }
        assertTrue(shouldHaveWalStorage(cluster))
    }
}
