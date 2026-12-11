#!/bin/zsh
set -eu
cd "${0:A:h}/.."
if [[ -z "${JAVA_HOME:-}" ]]; then
 if [[ -d ../work/tools/jdk-21.0.13.1+2/Contents/Home ]]; then export JAVA_HOME="$PWD/../work/tools/jdk-21.0.13.1+2/Contents/Home"; else export JAVA_HOME="$(/usr/libexec/java_home -v 21)"; fi
fi
if [[ -x ../work/tools/apache-maven-3.9.9/bin/mvn ]]; then
 exec ../work/tools/apache-maven-3.9.9/bin/mvn -B -Dmaven.repo.local="$PWD/../work/maven-repository" package
else exec mvn -B package; fi
