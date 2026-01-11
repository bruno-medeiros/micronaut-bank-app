plugins {
    id("io.micronaut.application") version "4.6.1"
    id("com.gradleup.shadow") version "8.3.9"
    id("io.micronaut.aot") version "4.6.1"
    id("org.openapi.generator") version "7.5.0"
}

version = "0.1"
group = "hello.world"

repositories {
    mavenCentral()
}

dependencies {
    annotationProcessor("io.micronaut:micronaut-http-validation")
    annotationProcessor("io.micronaut.serde:micronaut-serde-processor")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
    implementation("io.micronaut:micronaut-http-server-netty")
    implementation("io.micronaut.validation:micronaut-validation")
    implementation("io.micronaut.security:micronaut-security")
    implementation("io.swagger.core.v3:swagger-annotations:2.2.22")
    implementation("io.projectreactor:reactor-core")
    compileOnly("io.micronaut:micronaut-http-client")
    runtimeOnly("ch.qos.logback:logback-classic")
    testImplementation("io.micronaut:micronaut-http-client")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}


application {
    mainClass = "hello.world.Application"
}
java {
    sourceCompatibility = JavaVersion.toVersion("21")
    targetCompatibility = JavaVersion.toVersion("21")
}


graalvmNative.toolchainDetection = false

micronaut {
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("hello.world.*", "example.app.*")
    }
    aot {
        // Please review carefully the optimizations enabled below
        // Check https://micronaut-projects.github.io/micronaut-aot/latest/guide/ for more details
        optimizeServiceLoading = false
        convertYamlToJava = false
        precomputeOperations = true
        cacheEnvironment = true
        optimizeClassLoading = true
        deduceEnvironment = true
        optimizeNetty = true
        replaceLogbackXml = true
    }
}


tasks.named<io.micronaut.gradle.docker.NativeImageDockerfile>("dockerfileNative") {
    jdkVersion = "21"
}

// OpenAPI Generator configuration
openApiGenerate {
    generatorName.set("java-micronaut-server")
    inputSpec.set("${projectDir}/src/main/openapi.yaml")
    outputDir.set("${layout.buildDirectory.get().asFile}/generated/openapi")
    apiPackage.set("example.app.api")
    modelPackage.set("example.app.model")
    invokerPackage.set("example.app")
    packageName.set("example.app")
    configOptions.set(mapOf(
        "sourceFolder" to "src/main/java",
        "useJakartaEe" to "true",
        "useBeanValidation" to "true",
        "useOptional" to "true",
        "useReactive" to "false",
        "generateApiTests" to "false",
        "generateModelTests" to "false",
        "generateApiDocumentation" to "false",
        "generateModelDocumentation" to "false",
        "dateLibrary" to "java8",
        "serializationLibrary" to "jackson",
        "generateControllerAsAbstract" to "true"
    ))
    globalProperties.set(mapOf(
        "models" to "",
        "apis" to "",
        "modelDocs" to "false",
        "apiDocs" to "false"
    ))
}

// Post-process generated files to fix JsonFormat shape attribute issue with Micronaut Serde
tasks.named("openApiGenerate").configure {
    doLast {
        val generatedDir = file("${layout.buildDirectory.get().asFile}/generated/openapi/src/main/java")
        if (generatedDir.exists()) {
            generatedDir.walkTopDown()
                .filter { it.isFile && it.extension == "java" }
                .forEach { file ->
                    var content = file.readText()
                    // Remove shape attribute from JsonFormat annotations
                    content = content.replace(
                        Regex("@JsonFormat\\(shape = JsonFormat\\.Shape\\.STRING, pattern = \"([^\"]+)\"\\)"),
                        "@JsonFormat(pattern = \"$1\")"
                    )
                    file.writeText(content)
                }
            // Delete the default controller implementations since we'll create our own
            val defaultControllersDir = file("${layout.buildDirectory.get().asFile}/generated/openapi/src/main/java/org/openapitools/controller")
            if (defaultControllersDir.exists()) {
                defaultControllersDir.deleteRecursively()
            }
        }
    }
}

// Make the generated sources available to the build
sourceSets {
    main {
        java {
            srcDir("${layout.buildDirectory.get().asFile}/generated/openapi/src/main/java")
        }
    }
}

// Ensure OpenAPI generation runs before compilation
tasks.named("compileJava") {
    dependsOn("openApiGenerate")
}


