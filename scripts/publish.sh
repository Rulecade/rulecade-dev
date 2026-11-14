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

# Korean patterns need a UTF-8 locale. grep exits 1 when nothing matches; any other status aborts.
status=0; LC_ALL=C.UTF-8 grep -rIinE -f "$patterns" --exclude-dir=.git "$work" || status=$?
[ "$status" = 1 ] || { echo "Personal data found or the check failed ($status). Aborting."; exit 1; }
status=0
found=$(LC_ALL=C.UTF-8 grep -rIhoE '[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}' --exclude-dir=.git "$work") || status=$?
[ "$status" -le 1 ] || { echo "Email check failed ($status). Aborting."; exit 1; }
emails=$(printf '%s\n' "$found" | grep -vx -e 'rulecade@users.noreply.github.com' -e '' || true)
[ -z "$emails" ] || { echo "Unexpected emails:"; echo "$emails"; exit 1; }
sdk=${ANDROID_HOME:-$HOME/Library/Android/sdk}
if command -v cygpath >/dev/null; then sdk=$(cygpath -u "$sdk"); fi
signer=$(ls "$sdk"/build-tools/*/apksigner "$sdk"/build-tools/*/apksigner.bat 2>/dev/null | tail -n 1 || true)
[ -n "$signer" ] || { echo "No apksigner in $sdk/build-tools. Aborting."; exit 1; }
"$signer" verify --print-certs "$work/$apk" | tr -d '\r' | grep 'certificate DN: CN=Rulecade$' >/dev/null ||
  { echo "APK is not signed by CN=Rulecade"; exit 1; }

git -C "$work" add -A
git -C "$work" "${identity[@]}" commit -q -m "Rulecade $tag"
git -C "$work" log -1 --format='%h %an <%ae> / %cn <%ce> | %s'
if [ "$push" = --push ]; then
  git -C "$work" push -q origin HEAD:main && echo "Pushed $tag to $target"
else
  echo "Dry run: $work"
fi
