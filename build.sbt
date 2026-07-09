import Dependencies._
import Settings._

ThisBuild / scalaVersion := Settings.scala3Version
ThisBuild / organization := "io.superposition"
ThisBuild / version := "0.1.0-SNAPSHOT"

def module(id: String, path: String): Project =
  Project(id, file(s"modules/$path"))
    .settings(commonSettings)
    .settings(name := s"superposition-$path")

lazy val root =
  project
    .in(file("."))
    .aggregate(
      coreDomain,
      graphModel,
      lifecycleEngine,
      graphNeo4j,
      eventKafka,
      commandApi,
      queryApi,
      protoContracts,
      grpcServer,
      appIngestor,
      appQuery,
      testkit,
      paymentRiskExample
    )
    .settings(
      name := "superposition",
      publish / skip := true
    )

lazy val coreDomain =
  module("coreDomain", "core-domain")

lazy val graphModel =
  module("graphModel", "graph-model")
    .dependsOn(coreDomain)

lazy val lifecycleEngine =
  module("lifecycleEngine", "lifecycle-engine")
    .dependsOn(coreDomain, graphModel)

lazy val graphNeo4j =
  module("graphNeo4j", "graph-neo4j")
    .dependsOn(coreDomain, graphModel, lifecycleEngine, queryApi)

lazy val eventKafka =
  module("eventKafka", "event-kafka")
    .dependsOn(coreDomain, lifecycleEngine, commandApi)

lazy val commandApi =
  module("commandApi", "command-api")
    .dependsOn(coreDomain)

lazy val queryApi =
  module("queryApi", "query-api")
    .dependsOn(coreDomain, graphModel)

lazy val protoContracts =
  module("protoContracts", "proto-contracts")

lazy val grpcServer =
  module("grpcServer", "grpc-server")
    .dependsOn(coreDomain, queryApi, commandApi, protoContracts)

lazy val appIngestor =
  module("appIngestor", "app-ingestor")
    .dependsOn(eventKafka, graphNeo4j, lifecycleEngine)
    .settings(publish / skip := true)

lazy val appQuery =
  module("appQuery", "app-query")
    .dependsOn(grpcServer, graphNeo4j, queryApi)
    .settings(publish / skip := true)

lazy val testkit =
  module("testkit", "testkit")
    .dependsOn(coreDomain, graphModel, lifecycleEngine)

lazy val paymentRiskExample =
  project
    .in(file("examples/payment-risk"))
    .dependsOn(coreDomain, lifecycleEngine, graphModel)
    .settings(commonSettings)
    .settings(
      name := "superposition-payment-risk-example",
      publish / skip := true
    )

addCommandAlias("fmt", "scalafmtAll; scalafmtSbt")
addCommandAlias("fmtCheck", "scalafmtCheckAll; scalafmtSbtCheck")
addCommandAlias("lint", "scalafixAll")
addCommandAlias("testAll", "test")
addCommandAlias("check", "compile; test; scalafmtCheckAll; scalafmtSbtCheck; scalafixAll --check")
