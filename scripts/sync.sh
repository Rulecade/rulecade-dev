#!/usr/bin/env bash
# Switches to main, pulls, and deletes local branches whose remote branch is gone.
set -euo pipefail

git switch main
git pull --ff-only --prune
git for-each-ref --format='%(refname:short) %(upstream:track)' refs/heads |
  awk '$2 == "[gone]" { print $1 }' |
  while read -r branch; do git branch -D "$branch"; done
