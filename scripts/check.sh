#!/usr/bin/env bash
set -euo pipefail

sbt compile
sbt test
sbt scalafmtCheckAll scalafmtSbtCheck
sbt "scalafixAll --check"
