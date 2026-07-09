import sbt._

object Dependencies {
  object Versions {
    val munit = "1.1.1"
  }

  object Test {
    val munit = "org.scalameta" %% "munit" % Versions.munit
  }
}
