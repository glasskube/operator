package eu.glasskube.operator

import eu.glasskube.utils.logger
import java.time.Instant
import java.time.ZonedDateTime
import java.util.Properties

data class ReleaseInfo(
    val version: String,
    val branch: String,
    val commitHash: String,
    val commitDate: Instant
) {
    fun print() {
        log.info("Version $version ($commitHash@$branch on $commitDate)")
    }

    companion object {
        private val log = logger()

        fun load(): ReleaseInfo {
            val properties = Properties()
            ReleaseInfo::class.java.getResourceAsStream("/git.properties")
                ?.use { properties.load(it) }
                ?: throw IllegalStateException("git.properties not found on classpath")
            return ReleaseInfo(
                version = properties.getProperty("git.build.version"),
                branch = properties.getProperty("git.branch"),
                commitHash = properties.getProperty("git.commit.id.abbrev"),
                commitDate = ZonedDateTime.parse(properties.getProperty("git.commit.time")).toInstant()
            )
        }
    }
}
