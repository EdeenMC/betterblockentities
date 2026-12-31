import org.gradle.api.Project

object BuildConfig {
    //loom version for unobfuscated
    const val LOOM_VERSION: String = "1.19.7"

    //neoforge gradle plugin
    const val MODDEV_GRADLE_VERSION: String = "2.0.147"

    //neoforge
    const val NEOFORGE_VERSION: String = "26.4.0.0-beta"

    //fabric loader and api version
    const val FABRIC_LOADER_VERSION: String = "0.20.1"
    const val FABRIC_API_VERSION: String = "0.169.2+26.4"

    //minecraft version
    const val MINECRAFT_VERSION: String = "26.4"

    //sodium version (needs to vary between snapshot builds and releases)
    //because of the different artifact naming schemes
    const val SODIUM_VERSION: String = "0.9.4+mc26.4"

    //iris version (only used to compile against its api)
    const val IRIS_VERSION: String = "1.12.5+26.4.1-fabric"

    //BBE mod version (remember to bump!!!)
    const val MOD_VERSION: String = "1.5.2"
}