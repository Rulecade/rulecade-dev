# Contributing

1. Open an issue with the matching template.
2. Branch from `main` as `<type>/<issue>-<slug>`, e.g. `feat/12-lane-choice-game`.
3. Commit with [Conventional Commits](https://www.conventionalcommits.org): `feat(game): add lane choice runner`.
4. Open a PR titled the same way with `Closes #<issue>`. Squash merge only.
5. After merge, run `scripts/sync.sh`.

Types: `feat` `fix` `docs` `refactor` `test` `chore` `ci`

Once after cloning: `git config core.hooksPath .githooks`. On Windows, run `.sh` scripts with Git Bash.

No personal names, handles, or AI attribution in commits, PRs, or code.
