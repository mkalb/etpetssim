import java.io.ByteArrayOutputStream
import org.gradle.work.DisableCachingByDefault

plugins {
    java
    application
}

group = "de.mkalb.etpetssim"
val baseName = "ExtraterrestrialPetsSimulation"
val applicationModuleName = "de.mkalb.etpetssim"
// JUnit modules that the application module reads when the tests are patched into it.
val junitModuleNames = "org.junit.jupiter.api,org.junit.jupiter.params"

base {
    archivesName = baseName
}

// JavaFX artifacts are platform-specific. The OpenJFX POMs select the platform through Maven OS profiles,
// which Gradle does not evaluate, so each module is declared explicitly with its classifier and without transitive
// dependencies, which would add empty placeholder jars without classifier.
val javafxPlatform: String = run {
    val osName = providers.systemProperty("os.name").get()
    val osArch = providers.systemProperty("os.arch").get()
    val isX64 = osArch in setOf("amd64", "x86_64")
    when {
        osName.startsWith("Windows") && isX64 -> "win"
        osName.startsWith("Linux") && isX64 -> "linux"
        // Experimental: not verified on macOS.
        osName.startsWith("Mac") && osArch == "aarch64" -> "mac-aarch64"
        else -> throw GradleException(
            "Unsupported platform for JavaFX: os.name='$osName', os.arch='$osArch'. " +
                "Supported platforms: Windows x64, Linux x64, macOS aarch64 (experimental)."
        )
    }
}

dependencies {
    testImplementation(libs.junit.jupiter)

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    compileOnly(libs.jspecify)
    testCompileOnly(libs.jspecify)

    listOf(libs.javafx.base, libs.javafx.graphics, libs.javafx.controls).forEach { javafxModule ->
        implementation(variantOf(javafxModule) { classifier(javafxPlatform) }) {
            isTransitive = false
        }
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(27)
    }
}

application {
    applicationName = baseName
    mainModule = applicationModuleName
    mainClass = "de.mkalb.etpetssim.EtpetssimLauncher"
    applicationDefaultJvmArgs = listOf("--enable-native-access=javafx.graphics")
}

// The sources are UTF-8. Without an explicit encoding, javac and javadoc use the default charset of the Gradle JVM,
// which is not UTF-8 on Java 17 (e.g., windows-1252 on Windows).
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    // Lint warnings fail the build. Disabled categories: 'serial', because the application does not use Java
    // serialization, and 'varargs', because it reports harmless uses inside @SafeVarargs methods.
    options.compilerArgs.addAll(listOf("-Xlint:all,-serial,-varargs", "-Werror"))
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

// Tests share packages with the main code, so they are compiled and run patched into the application module.
tasks.compileTestJava {
    // Do not clear the classpath as the test tasks do: IntelliJ would then import the test dependencies with runtime
    // scope only and could not resolve JUnit and the main classes in test sources.
    val moduleName = applicationModuleName
    val readModules = junitModuleNames
    val testCompileClasspath = sourceSets.test.get().compileClasspath
    val testSourceDirs = sourceSets.test.get().java.sourceDirectories
    options.compilerArgumentProviders.add(CommandLineArgumentProvider {
        listOf(
            "--module-path", testCompileClasspath.asPath,
            "--patch-module", "$moduleName=${testSourceDirs.asPath}",
            "--add-modules", readModules,
            "--add-reads", "$moduleName=$readModules"
        )
    })
}

// Missing comments are not reported; every other doclint warning fails the build.
tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        addBooleanOption("Xdoclint:all,-missing", true)
        addBooleanOption("Werror", true)
    }
}

// Runs JavaFX on the headless Glass platform with software rendering, so that no display is needed.
val headlessJavafxJvmArgs = listOf(
    "--enable-native-access=javafx.graphics",
    "-Dprism.order=sw",
    "-Dglass.platform=headless"
)

// Runs the test classes patched into the application module; the class path of the task must be empty.
fun <T> T.patchTestsIntoApplicationModule() where T : Task, T : JavaForkOptions {
    val moduleName = applicationModuleName
    val readModules = junitModuleNames
    val testRuntimeClasspath = sourceSets.test.get().runtimeClasspath
    // Test resources use a test_ prefix, so they do not shadow main resources inside the patched module.
    val patchedDirs = sourceSets.test.get().output + files(sourceSets.main.get().output.resourcesDir)
    inputs.files(testRuntimeClasspath).withNormalizer(ClasspathNormalizer::class)
    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf(
            "--module-path", (testRuntimeClasspath - patchedDirs).asPath,
            "--patch-module", "$moduleName=${patchedDirs.asPath}",
            "--add-modules", "ALL-MODULE-PATH",
            "--add-reads", "$moduleName=$readModules"
        )
    })
}

tasks.withType<Test>().configureEach {
    classpath = files()
    patchTestsIntoApplicationModule()
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform {
        excludeTags("skill")
    }
    jvmArgs(headlessJavafxJvmArgs)

    // SimulationTypeTest checks the simulation docs against the simulation types.
    val simulationDocsDirectory = rootProject.layout.projectDirectory.dir("docs/simulations")
    inputs.dir(simulationDocsDirectory)
    systemProperty("simulationDocs.directory", simulationDocsDirectory.asFile.absolutePath)
}

tasks.register<Test>("skillTest") {
    description = "Runs tests for repository skills."
    group = "verification"

    dependsOn(tasks.testClasses)
    testClassesDirs = sourceSets.test.get().output.classesDirs

    useJUnitPlatform {
        includeTags("skill")
    }

    val i18nConsistencyCheckSource = rootProject.layout.projectDirectory.file(
        ".claude/skills/i18n-consistency/I18nConsistencyCheck.java"
    )
    inputs.file(i18nConsistencyCheckSource)
    systemProperty("i18nConsistencyCheck.source", i18nConsistencyCheckSource.asFile.absolutePath)

    val javaCodeInventorySource = rootProject.layout.projectDirectory.file(
        ".claude/skills/java-code-inventory/JavaCodeInventory.java"
    )
    inputs.file(javaCodeInventorySource)
    systemProperty("javaCodeInventory.source", javaCodeInventorySource.asFile.absolutePath)
}

// Starts a manual test utility: app:testUtility "-PutilityClass=<fully qualified class name>"
tasks.register<JavaExec>("testUtility") {
    description = "Runs the manual test utility given by -PutilityClass=<fully qualified class name>."
    group = "verification"

    val utilityClass = providers.gradleProperty("utilityClass")
    classpath = files()
    patchTestsIntoApplicationModule()
    jvmArgs(headlessJavafxJvmArgs)
    mainModule = applicationModuleName
    mainClass = utilityClass
    workingDir = rootProject.layout.projectDirectory.asFile
    outputs.upToDateWhen { false }
    doFirst {
        if (utilityClass.orNull.isNullOrBlank()) {
            throw GradleException(
                "No utility class given. Use app:testUtility \"-PutilityClass=<fully qualified class name>\"."
            )
        }
    }
}

// Files that the application reads at runtime (About dialog) and that the distribution ships at its root.
val rootDocumentFiles = files(
    rootProject.file("README.md"),
    rootProject.file("LICENSE"),
    rootProject.file("THIRD-PARTY-LICENSES")
)

// Files that the distribution ZIP and the app image ZIP ship in addition to the application.
val additionalDistributionFiles: CopySpec = copySpec {
    from(rootDocumentFiles)
    // The simulation docs are a manual in the distribution only (not in the JAR).
    from(rootProject.file("docs/simulations")) {
        into("docs/simulations")
    }
    // Images referenced by relative links in README.md and docs/simulations/*.md.
    from(rootProject.file("assets")) {
        into("assets")
    }
    // License texts of the shipped third-party components (not in the JAR).
    from(rootProject.file("licenses")) {
        into("licenses")
    }
}

distributions {
    main {
        distributionBaseName.set(baseName)
        contents {
            with(additionalDistributionFiles)
        }
    }
}

// Platform suffix of the ZIP names.
val distributionPlatform: String = when (javafxPlatform) {
    "win" -> "windows-x64"
    "linux" -> "linux-x64"
    "mac-aarch64" -> "macos-aarch64"
    else -> throw GradleException("No distribution ZIP suffix for the JavaFX platform '$javafxPlatform'.")
}

// The distribution ZIP contains the JavaFX artifacts of the build platform, so it is built per platform, named with a
// platform suffix, and contains only the start script of its platform. It requires an installed Java runtime, unlike
// the app image ZIP. The macOS ZIP is not a supported distribution.
tasks.distZip {
    val isWindows = javafxPlatform == "win"
    archiveClassifier = "$distributionPlatform-no-runtime"
    val otherStartScriptName = if (isWindows) baseName else "$baseName.bat"
    exclude { it.name == otherStartScriptName }
}

tasks.processResources {
    from(rootDocumentFiles)
}

// The distribution is shipped as ZIP only.
tasks.distTar {
    enabled = false
}

// Runs a Git command and fails with a clear message if Git is unavailable or the command fails.
abstract class GitOutputSource : ValueSource<String, GitOutputSource.Parameters> {
    interface Parameters : ValueSourceParameters {
        val arguments: ListProperty<String>
        val workingDirectory: DirectoryProperty
        val failureHint: Property<String>
    }

    @get:Inject
    abstract val execOperations: ExecOperations

    override fun obtain(): String {
        val description = "git ${parameters.arguments.get().joinToString(" ")}"
        val failure = "Cannot read build information from Git ('$description'). " +
            "Building the JAR or distribution requires Git and a Git working tree."
        val stdout = ByteArrayOutputStream()
        val stderr = ByteArrayOutputStream()
        val exitValue = try {
            execOperations.exec {
                commandLine(listOf("git") + parameters.arguments.get())
                workingDir = parameters.workingDirectory.get().asFile
                standardOutput = stdout
                errorOutput = stderr
                isIgnoreExitValue = true
            }.exitValue
        } catch (e: Exception) {
            throw GradleException("$failure Cause: ${e.cause?.message ?: e.message}", e)
        }
        val output = stdout.toString(Charsets.UTF_8).trim()
        if (exitValue != 0 || output.isEmpty()) {
            val errorText = stderr.toString(Charsets.UTF_8).trim()
            val hint = parameters.failureHint.get()
            throw GradleException(
                "$failure Exit value: $exitValue." +
                    (if (errorText.isEmpty()) "" else " Git error: $errorText") +
                    (if (hint.isEmpty()) "" else " $hint")
            )
        }
        return output
    }
}

// Git values are read lazily, so only the jar task requires Git.
fun gitOutput(vararg arguments: String, failureHint: String = ""): Provider<String> =
    providers.of(GitOutputSource::class) {
        parameters.arguments.set(arguments.toList())
        parameters.workingDirectory.set(rootProject.layout.projectDirectory)
        parameters.failureHint.set(failureHint)
    }

// Project version: derived from the latest reachable release tag 'vMAJOR.MINOR.PATCH[-prerelease]' (SemVer).
// See docs/development/versioning-and-releases.md.
//   Tagged commit:    1.2.3 or 1.2.3-rc.1
//   Untagged commit:  1.2.4-SNAPSHOT (next patch of the tag; the core version for a pre-release tag)
//   Tracked changes:  '-dirty' is appended
fun deriveVersion(describeOutput: String): String {
    val describe = Regex("""^(.+)-(\d+)-g[0-9a-f]+(-dirty)?$""").matchEntire(describeOutput)
        ?: throw GradleException("Unexpected output of 'git describe': '$describeOutput'.")
    val (tag, commitsSinceTag, dirty) = describe.destructured
    val number = """(0|[1-9]\d*)"""
    val identifier = """[0-9A-Za-z-]+"""
    val semVer = Regex("""^v$number\.$number\.$number(-$identifier(?:\.$identifier)*)?$""").matchEntire(tag)
        ?: throw GradleException(
            "Git tag '$tag' is not a valid release tag 'vMAJOR.MINOR.PATCH[-prerelease]'. " +
                "See docs/development/versioning-and-releases.md."
        )
    val (major, minor, patch, preRelease) = semVer.destructured
    val version = when {
        commitsSinceTag == "0" -> "$major.$minor.$patch$preRelease"
        preRelease.isNotEmpty() -> "$major.$minor.$patch-SNAPSHOT"
        else -> "$major.$minor.${patch.toInt() + 1}-SNAPSHOT"
    }
    return if (dirty.isEmpty()) version else "$version-dirty"
}

val projectVersion: Provider<String> = gitOutput(
    "describe", "--tags", "--match", "v[0-9]*", "--long", "--dirty",
    failureHint = "No release tag 'vMAJOR.MINOR.PATCH' is reachable from HEAD " +
        "(shallow clones may lack tags). See docs/development/versioning-and-releases.md."
).map { deriveVersion(it) }

// The version is applied to the archive tasks (jar, distZip, distTar, appImageZip) instead of project.version, because
// Gradle reads project.version for every dependency resolution. This way only these tasks and appImage require Git.
tasks.withType<AbstractArchiveTask>().configureEach {
    archiveVersion = projectVersion
}

// Creates a self-contained app image (Java runtime and native launcher) with jpackage of the given JDK. jpackage can
// only build for the platform it runs on.
@DisableCachingByDefault(because = "The app image is large and rarely built")
abstract class AppImageTask : DefaultTask() {
    @get:Nested
    abstract val javaLauncher: Property<JavaLauncher>

    // The image contains the runtime of the JDK, but Gradle tracks only the major version of the launcher as input.
    @get:Input
    val javaRuntime: Provider<String>
        get() = javaLauncher.map { "${it.metadata.vendor} ${it.metadata.javaRuntimeVersion}" }

    @get:Classpath
    abstract val modulePath: ConfigurableFileCollection

    @get:Input
    abstract val mainModule: Property<String>

    @get:Input
    abstract val mainClass: Property<String>

    @get:Input
    abstract val javaOptions: ListProperty<String>

    @get:Input
    abstract val imageName: Property<String>

    // MAJOR.MINOR.PATCH; jpackage on Windows rejects a pre-release suffix.
    @get:Input
    abstract val imageVersion: Property<String>

    @get:Input
    abstract val vendor: Property<String>

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val icon: RegularFileProperty

    // Name of an additional launcher that shows the output in a terminal; only for Windows.
    @get:Input
    @get:Optional
    abstract val consoleLauncherName: Property<String>

    // Contains the image in a subdirectory with the image name.
    @get:OutputDirectory
    abstract val destinationDirectory: DirectoryProperty

    @get:Inject
    abstract val execOperations: ExecOperations

    @get:Inject
    abstract val fileSystemOperations: FileSystemOperations

    @TaskAction
    fun createImage() {
        // jpackage fails if the image already exists.
        fileSystemOperations.delete { delete(destinationDirectory) }

        val jpackage = javaLauncher.get().metadata.installationPath.file("bin/jpackage").asFile.path
        val arguments = mutableListOf(
            "--type", "app-image",
            "--name", imageName.get(),
            "--app-version", imageVersion.get(),
            "--vendor", vendor.get(),
            "--icon", icon.get().asFile.path,
            "--dest", destinationDirectory.get().asFile.path,
            "--module-path", modulePath.asPath,
            "--module", "${mainModule.get()}/${mainClass.get()}",
            // Locale data for number formats in German; reduced by --include-locales to the languages of the locales in
            // AppLocalization.CountryLocale.
            "--add-modules", "jdk.localedata",
            // Replaces the default options of jpackage, so these are repeated before --include-locales.
            "--jlink-options",
            "--strip-native-commands --strip-debug --no-man-pages --no-header-files --include-locales=en,de"
        )
        javaOptions.get().forEach { arguments += listOf("--java-options", it) }
        if (consoleLauncherName.isPresent) {
            val launcherProperties = temporaryDir.resolve("console-launcher.properties")
            launcherProperties.writeText("win-console=true\n")
            arguments += listOf("--add-launcher", "${consoleLauncherName.get()}=${launcherProperties.path}")
        }
        execOperations.exec { commandLine(listOf(jpackage) + arguments) }
    }
}

// No app image for macOS, which is not a supported distribution platform.
if (javafxPlatform != "mac-aarch64") {
    val isWindows = javafxPlatform == "win"

    val appImage = tasks.register<AppImageTask>("appImage") {
        description = "Creates a self-contained app image with a Java runtime for the build platform."
        group = "distribution"

        javaLauncher = javaToolchains.launcherFor(java.toolchain)
        modulePath.from(tasks.jar, configurations.runtimeClasspath)
        mainModule = application.mainModule
        mainClass = application.mainClass
        javaOptions = application.applicationDefaultJvmArgs.toList()
        imageName = baseName
        imageVersion = projectVersion.map { it.substringBefore('-') }
        vendor = "Mathias Kalb"
        icon = rootProject.layout.projectDirectory.file(
            if (isWindows) "assets/icon/etpetssim.ico" else "assets/icon/etpetssim256.png"
        )
        if (isWindows) {
            consoleLauncherName = "$baseName-console"
        }
        destinationDirectory = layout.buildDirectory.dir("jpackage")
    }

    tasks.register<Zip>("appImageZip") {
        description = "Packs the self-contained app image and the additional files into a ZIP."
        group = "distribution"

        archiveClassifier = distributionPlatform
        // Keeps the executable permissions of the launcher and the Java runtime on Linux.
        useFileSystemPermissions()
        into(archiveFileName.map { it.removeSuffix(".zip") })
        from(appImage.map { it.destinationDirectory.dir(it.imageName) })
        with(additionalDistributionFiles)
    }
}

tasks.jar {
    // Reproducible archive: identical content yields a byte-identical JAR.
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    manifest {
        attributes(
            "Implementation-Title" to "Extraterrestrial Pets Simulation",
            "Implementation-Version" to archiveVersion,
            "Implementation-Vendor" to "Mathias Kalb",
            "Implementation-URL" to "https://github.com/mkalb/etpetssim",
            "Created-By" to "Gradle ${gradle.gradleVersion}",
            "Build-Jdk-Spec" to java.toolchain.languageVersion.map { it.toString() },
            "Build-Revision" to gitOutput("rev-parse", "--short=12", "HEAD"),
            "Build-Commit-Date" to gitOutput("log", "-1", "--format=%cI")
            // Note: Main-Class and Class-Path are intentionally omitted; the module descriptor names the main
            // class (ModuleMainClass, set by Gradle from application.mainClass), and the distribution start
            // scripts launch the module on the module path, so java -jar cannot work
        )
    }
}
