plugins {
    java
}

// Java agent added to the game JVM, so it has to load on the oldest runtime (Java 8)
java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

tasks.jar {
    archiveFileName.set("ray-align.jar")
    manifest {
        attributes("Premain-Class" to "com.ray.align.AlignAgent")
    }
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.compileJava {
    options.compilerArgs.add("-g:none")
}
