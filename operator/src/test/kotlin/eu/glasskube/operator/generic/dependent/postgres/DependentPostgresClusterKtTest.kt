package eu.glasskube.operator.generic.dependent.postgres

import eu.glasskube.operator.infra.postgres.ClusterSpec
import eu.glasskube.operator.infra.postgres.StorageConfiguration
import eu.glasskube.operator.infra.postgres.postgresCluster
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class DependentPostgresClusterKtTest {
    @Test
    fun `new cluster gets 5Gi WAL storage with the given storage class`() {
        assertEquals(
            StorageConfiguration(storageClass = "fast", size = "5Gi"),
            walStorageFor(null, "fast")
        )
    }

    @Test
    fun `existing cluster without WAL storage is not changed`() {
        assertNull(walStorageFor(postgresCluster { spec = ClusterSpec(instances = 1) }, "fast"))
    }

    @Test
    fun `existing cluster keeps its WAL storage unchanged`() {
        val walStorage = StorageConfiguration(storageClass = "other", size = "10Gi")
        val cluster = postgresCluster { spec = ClusterSpec(instances = 1, walStorage = walStorage) }
        assertEquals(walStorage, walStorageFor(cluster, "fast"))
    }
}
