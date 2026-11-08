# Contributing

1. Open an issue with the matching template.
2. Branch from `main` as `<type>/<issue>-<slug>`, e.g. `feat/12-lane-choice-game`.
3. Commit with [Conventional Commits](https://www.conventionalcommits.org): `feat(game): add lane choice runner`.
4. Open a PR titled the same way with `Closes #<issue>`. `feat` and `fix` PRs need one screenshot of the result, app window only (`scripts/emu.sh shot`). Squash merge only.
5. After merge, run `scripts/sync.sh`.

Types: `feat` `fix` `docs` `refactor` `test` `chore` `ci`

The first Gradle build enables the commit hooks. On Windows, run `.sh` scripts with Git Bash.

Release: `scripts/bump.sh [patch|minor|major]` in a `chore` PR. Merging it tags `vX.Y.Z` and publishes a signed APK.

Submission: `scripts/publish.sh vX.Y.Z` (dry run), then `--push` to the submission repo.

No personal names, handles, or AI attribution in commits, PRs, or code.

## Content

Wrong legal information must never ship, in any build.

- Check every fact against the current law text on [law.go.kr](https://www.law.go.kr), including its effective date, before it lands.
- Each question cites the article in `basis`, sets `checked` to the date of that comparison, and has a `difficulty`.
- If a fact cannot be confirmed, leave it out.
- Choices are shuffled every round, so no choice may depend on its position ("all of the above" and the like).
