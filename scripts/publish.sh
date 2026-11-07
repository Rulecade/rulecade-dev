#!/usr/bin/env bash
# Publishes a tagged release to the submission repo as a clean commit by Rulecade.
# Personal-data patterns live outside the repo (one regex per line).
set -euo pipefail
cd "$(dirname "$0")/.."

tag=${1:?usage: scripts/publish.sh vX.Y.Z [--push]}
push=${2:-}
dev=${DEV_REPO:-Rulecade/rulecade-dev}
target=${PUBLISH_REPO:-Rulecade/rulecade}
patterns=${PRIVATE_PATTERNS:-$HOME/.config/rulecade/private-patterns.txt}
identity=(-c user.name=Rulecade -c user.email=rulecade@users.noreply.github.com)
apk=apk/Rulecade_Rulecade_release.apk

[ -s "$patterns" ] || { echo "Missing $patterns"; exit 1; }
git rev-parse -q --verify "refs/tags/$tag" >/dev/null || { echo "Unknown tag $tag"; exit 1; }

work=$(mktemp -d)/repo
# A renamed repo keeps redirecting its old name, so require an exact match.
if [ "$(gh repo view "$target" --json nameWithOwner -q .nameWithOwner 2>/dev/null)" = "$target" ]; then
  git clone -q "https://github.com/$target.git" "$work"
  if git -C "$work" rev-parse -q --verify HEAD >/dev/null &&
    git -C "$work" log --format='%ae%n%ce' | grep -vxq 'rulecade@users.noreply.github.com'; then
    echo "$target has commits not made by Rulecade. Aborting."; exit 1
  fi
elif [ "$push" = --push ]; then
  echo "Create it first: gh repo create $target --private"; exit 1
else
  git init -q -b main "$work"
fi
find "$work" -mindepth 1 -maxdepth 1 ! -name .git -exec rm -rf {} +
git archive --worktree-attributes "$tag" | tar -x -C "$work"
for f in "$work"/README*.md; do sed -i.bak '/<!-- dev -->/,/<!-- \/dev -->/d' "$f" && rm "$f.bak"; done
mkdir -p "$work/apk"
gh release download "$tag" -R "$dev" -p '*.apk' -O "$work/$apk"

if grep -rIinE -f "$patterns" --exclude-dir=.git "$work"; then echo "Personal data found. Aborting."; exit 1; fi
emails=$(grep -rIhoE '[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}' --exclude-dir=.git "$work" | grep -vx 'rulecade@users.noreply.github.com' || true)
[ -z "$emails" ] || { echo "Unexpected emails:"; echo "$emails"; exit 1; }
signer=$(ls "${ANDROID_HOME:-$HOME/Library/Android/sdk}"/build-tools/*/apksigner 2>/dev/null | tail -n 1 || true)
if [ -n "$signer" ] && ! "$signer" verify --print-certs "$work/$apk" | grep -q 'certificate DN: CN=Rulecade$'; then
  echo "APK is not signed by CN=Rulecade"; exit 1
fi

git -C "$work" add -A
git -C "$work" "${identity[@]}" commit -q -m "Rulecade $tag"
git -C "$work" log -1 --format='%h %an <%ae> / %cn <%ce> | %s'
if [ "$push" = --push ]; then
  git -C "$work" push -q origin HEAD:main && echo "Pushed $tag to $target"
else
  echo "Dry run: $work"
fi
