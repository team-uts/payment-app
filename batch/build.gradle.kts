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
    this.register("moduleTest") {
      description = "Run all submodules test before code build."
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
  testImplementation(testFixtures(project(":persistence")))

  implementation(libs.spring.boot.starter.batch)
  implementation(libs.spring.boot.starter.batch.jdbc)

  testImplementation(libs.spring.batch.test)
  testImplementation(libs.spring.boot.starter.batch.jdbc.test)
}
