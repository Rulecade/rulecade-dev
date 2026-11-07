#!/usr/bin/env bash
# Bumps rulecade.version in gradle.properties. Merging the bump PR tags and releases it.
set -euo pipefail
cd "$(dirname "$0")/.."

current=$(sed -n 's/^rulecade.version=//p' gradle.properties)
IFS=. read -r major minor patch <<<"$current"
case "${1:-patch}" in
  patch) patch=$((patch + 1)) ;;
  minor) minor=$((minor + 1)); patch=0 ;;
  major) major=$((major + 1)); minor=0; patch=0 ;;
  *) echo "usage: $0 [patch|minor|major]"; exit 1 ;;
esac
next="$major.$minor.$patch"
sed -i.bak "s/^rulecade.version=.*/rulecade.version=$next/" gradle.properties && rm gradle.properties.bak
echo "v$current -> v$next"
