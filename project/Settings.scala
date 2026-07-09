import sbt._
import sbt.Keys._
import scalafix.sbt.ScalafixPlugin.autoImport._

object Settings {
  val scala3Version = "3.3.8"

  val commonSettings: Seq[Def.Setting[_]] =
    Seq(
      scalaVersion := scala3Version,
      organization := "io.superposition",
      version := "0.1.0-SNAPSHOT",
      semanticdbEnabled := true,
      semanticdbVersion := scalafixSemanticdb.revision,
      scalacOptions ++= Seq(
        "-deprecation",
        "-feature",
        "-unchecked",
        "-Wunused:all",
        "-Wvalue-discard"
      ),
      libraryDependencies += Dependencies.Test.munit % Test,
      Test / fork := true,
      Test / parallelExecution := false
    )
}
