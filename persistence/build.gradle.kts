import dev.teamuts.gradle.flyway.FlywayManager
import org.springframework.boot.gradle.tasks.bundling.BootJar

val jar: Jar by tasks
val bootJar: BootJar by tasks

bootJar.enabled = false

jar.enabled = true

plugins {
  `java-test-fixtures`

  alias(libs.plugins.flyway)
}

buildscript {
  dependencies {
    classpath(libs.flyway.mysql)
  }
}

dependencies {
  implementation(project(":domain"))

  implementation(libs.flyway.core)
  implementation(libs.flyway.mysql)

  implementation(libs.spring.boot.h2console)
  implementation(libs.spring.boot.starter.data.jpa)
  implementation(libs.spring.boot.starter.data.redis)
  implementation(libs.spring.boot.starter.batch.jdbc)

  implementation(libs.redisson.spring.boot) // for distributed lock
  implementation(libs.apache.commons.pool)

  implementation(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
  annotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
  annotationProcessor("jakarta.persistence:jakarta.persistence-api")

  runtimeOnly(libs.database.mysql)
  testRuntimeOnly(libs.database.h2)
  testImplementation(libs.spring.boot.starter.data.jpa.test)
  testFixturesImplementation(libs.embedded.redis)
  testFixturesImplementation(libs.spring.boot.starter.test)
}

flyway {
  val flywayManager = FlywayManager.init()

  baselineDescription = "Start Flyway Migration!"
  baselineOnMigrate = true
  locations = flywayManager.getLocations()
  configFiles = flywayManager.getConfigFiles()
  user = flywayManager.getUser()
  password = flywayManager.getPassword()
}
