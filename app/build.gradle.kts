import com.diffplug.gradle.spotless.SpotlessApply
import com.diffplug.gradle.spotless.SpotlessCheck

afterEvaluate {
  val multiModules =
    listOf(
      ":domain",
      ":persistence",
      ":infra",
    )

  project.tasks.apply {
    // depends on submodules test tasks
    this.withType<Test> {
      dependsOn(multiModules.map { "$it:test" })
    }
    // spotless checking for all submodules
    this.withType<SpotlessCheck> {
      dependsOn(multiModules.map { "$it:spotlessCheck" })
    }
    // spotless apply for all submodules
    this.withType<SpotlessApply> {
      dependsOn(multiModules.map { "$it:spotlessCheck" })
    }
  }
}

dependencies {
  implementation(project(":domain"))
  implementation(project(":infra"))
  implementation(project(":persistence"))

  implementation(libs.spring.boot.starter.actuator)
  implementation(libs.spring.boot.starter.security)

  // mapstruct for dto mapping (https://mapstruct.org/documentation/reference-guide/)
  implementation(libs.mapstruct.core)
  annotationProcessor(libs.mapstruct.processor)

  implementation(libs.google.gson)

  // swagger
  implementation(libs.springdoc.openapi.webmvc)
}
