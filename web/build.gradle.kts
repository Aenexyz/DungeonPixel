import org.teavm.gradle.api.OptimizationLevel

//Browser build of the game, compiled from Java to JavaScript with TeaVM via gdx-teavm.
// Build:   ./gradlew -PwebOnly=true :web:gdx_teavm_web_js_build   (output in web/build/dist/js/webapp)
// Run:     ./gradlew -PwebOnly=true :web:gdx_teavm_web_js_run     (serves on http://localhost:8080)

plugins {
    java
    id("com.github.xpenatan.gdx-teavm") version "1.7.1"
}

val gdxTeaVMVersion = "1.7.1"
val appName = project.extra["appName"] as String
val appVersionName = project.extra["appVersionName"] as String
val appVersionCode = project.extra["appVersionCode"] as Int
val gdxVersion = project.extra["gdxVersion"] as String

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":services"))
    implementation("com.badlogicgames.gdx:gdx-freetype:$gdxVersion")
    implementation("com.github.xpenatan.gdx-teavm:gdx-freetype-web:$gdxTeaVMVersion")
    implementation("com.github.xpenatan.gdx-teavm:gdx-controllers-web:$gdxTeaVMVersion")
}

//The game uses reflection (Class.forName / newInstance) to restore saves, which TeaVM barely supports.
// ReflectGen runs on the JVM at build time and writes plain Java that registers every game class.
val generator: SourceSet = sourceSets.create("generator")
val generatedDir = layout.buildDirectory.dir("generated/sources/webReflection/java")

val generateWebReflection by tasks.registering(JavaExec::class) {
    group = "build"
    description = "Generates the class registry used in place of reflection on web"
    val runtimeCp = configurations.named("runtimeClasspath")
    classpath = generator.runtimeClasspath
    mainClass.set("ReflectGen")
    inputs.files(runtimeCp)
    inputs.property("versionName", appVersionName)
    inputs.property("versionCode", appVersionCode)
    outputs.dir(generatedDir)
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(generatedDir.get().asFile.absolutePath, appVersionName, appVersionCode.toString()) +
                runtimeCp.get().files.map { it.absolutePath }
    })
}

sourceSets.named("main") {
    java.srcDir(generatedDir)
}

tasks.named("compileJava") {
    dependsOn(generateWebReflection)
}

gdxTeaVM {
    assets(rootProject.file("core/src/main/assets"), rootProject.file("desktop/src/main/assets"))

    webDefaults {
        mainClass = "com.shatteredpixel.shatteredpixeldungeon.web.WebLauncher"
        htmlTitle = appName
        optimization = OptimizationLevel.BALANCED
        processMemory = 3072
    }

    js {}
}
