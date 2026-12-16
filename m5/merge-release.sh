#!/usr/bin/env bash
# Run on a clean checkout of the fork. Emit only a commit and tree hash to Actions.
set -euo pipefail
release=${1:?upstream release tag required}
[[ "$release" =~ ^v?[0-9][0-9a-zA-Z._-]*$ ]] || { echo 'Unexpected tag' >&2; exit 1; }
git fetch --quiet --no-tags https://github.com/side-suite/SideHome.git \
  "+refs/heads/master:refs/remotes/upstream/master" "+refs/tags/$release:refs/m5/release"
candidate=$(git rev-parse --verify 'refs/m5/release^{commit}')
git merge-base --is-ancestor "$candidate" refs/remotes/upstream/master || {
  echo 'The tag is outside upstream master. Review before merging.' >&2; exit 1
}
if git merge-base --is-ancestor "$candidate" HEAD; then
  echo "changed=false"
else
  # Neither release automation nor new workflows may self-modify via upstream sync.
  if ! git diff --quiet "HEAD...$candidate" -- .github m5 .gitmodules .gitattributes; then
    echo 'Upstream changed automation or Git configuration. Review manually.' >&2
    exit 1
  fi
  git -c user.name='github-actions[bot]' \
      -c user.email='41898282+github-actions[bot]@users.noreply.github.com' \
      merge --no-ff -m "Merge SideHome $release into M5" "$candidate" >&2
  echo "changed=true"
fi
echo "tree=$(git rev-parse HEAD^{tree})"
echo "upstream=$candidate"
