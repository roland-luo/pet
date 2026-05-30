#!/usr/bin/env sh
set -eu

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
MAVEN_BIN="${MAVEN_BIN:-}"
LOCAL_MAVEN="/Users/roland/Desktop/apache-maven-3.9.5/bin/mvn"
LOCAL_JAVA_HOME="/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home"

if [ -z "$MAVEN_BIN" ] && [ -x "$LOCAL_MAVEN" ]; then
  MAVEN_BIN="$LOCAL_MAVEN"
fi

if [ -z "$MAVEN_BIN" ]; then
  MAVEN_BIN="mvn"
fi

if [ -z "${JAVA_HOME:-}" ] && [ -d "$LOCAL_JAVA_HOME" ]; then
  export JAVA_HOME="$LOCAL_JAVA_HOME"
fi

exec "$MAVEN_BIN" -Dmaven.repo.local="$ROOT_DIR/.m2/repository" "$@"
