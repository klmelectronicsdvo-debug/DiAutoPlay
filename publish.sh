#!/usr/bin/env bash
# One-click (Linux/macOS/Termux): create GitHub repo, push, build in cloud, download APK.
set -e
cd "$(dirname "$0")"
command -v git >/dev/null || { echo "Install git first"; exit 1; }
command -v gh  >/dev/null || { echo "Install GitHub CLI first: https://cli.github.com"; exit 1; }
gh auth status >/dev/null 2>&1 || gh auth login --web --git-protocol https

[ -d .git ] || git init -b main >/dev/null
git config core.autocrlf false
git add -A 2>/dev/null
git -c user.name=DiAutoPlay -c user.email=dilauncher@users.noreply.github.com commit -m "DiAutoPlay" >/dev/null 2>&1 || true

REPO=DiAutoPlay
if gh repo view "$REPO" >/dev/null 2>&1; then
  git remote | grep -q . || git remote add origin "$(gh repo view $REPO --json url -q .url)"
  git push -u origin main --force
else
  gh repo create "$REPO" --public --source . --remote origin --push
fi

echo "Waiting for cloud build..."
SHA=$(git rev-parse HEAD)
wait_run() { for i in $(seq 24); do sleep 5; r=$(gh run list --repo "$REPO" --commit "$SHA" --limit 1 --json databaseId -q '.[0].databaseId'); [ -n "$r" ] && { echo "$r"; return; }; done; }
ID=$(wait_run)
if [ -z "$ID" ]; then echo "Starting build manually..."; gh workflow run build.yml --repo "$REPO"; ID=$(wait_run); fi
[ -n "$ID" ] || { echo "No build started; check the Actions tab"; exit 1; }
gh run watch "$ID" --repo "$REPO" --exit-status || { gh run view "$ID" --repo "$REPO" --log-failed > build-error.txt; grep -E "e: |error:|FAILED|What went wrong" build-error.txt | head -40; echo "Full error saved to build-error.txt"; exit 1; }
rm -rf out
gh run download "$ID" --repo "$REPO" -n DiAutoPlay-apk -D out
echo; echo "Done. APK: $(pwd)/out/DiAutoPlay.apk"
echo "Phone download link:"; gh release view --repo "$REPO" --json url -q .url
