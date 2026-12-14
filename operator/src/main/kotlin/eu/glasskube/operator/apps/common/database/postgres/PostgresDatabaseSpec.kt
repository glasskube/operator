package eu.glasskube.operator.apps.common.database.postgres

import eu.glasskube.operator.apps.common.database.DatabaseSpec
import io.fabric8.generator.annotation.Default
import io.fabric8.generator.annotation.Min
import io.fabric8.kubernetes.api.model.ResourceRequirements

data class PostgresDatabaseSpec(
    @field:Min(1.0)
    val instances: Int = 2,
    override val backups: PostgresBackupsSpec? = null,
    override val storage: PostgresStorageSpec? = null,
    @field:Default("false")
    val enablePDB: Boolean = false,
    val resources: ResourceRequirements? = null
) : DatabaseSpec
