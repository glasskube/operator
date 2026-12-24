import net.researchgate.release.ReleaseExtension

subprojects {
    repositories {
        mavenCentral()
    }
}

plugins {
    id("net.researchgate.release") version "4.0.0"
}

configure<ReleaseExtension> {
    preCommitText.set("release: ")
    preTagCommitMessage.set("update version to ")
    newVersionCommitMessage.set("update version to ")
}
