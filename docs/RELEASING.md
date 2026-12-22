# Branching and releases

## Branches

```
feature/12-seeder ─┐   fix/20-typo ─┐
                   ▼                ▼
release-candidate/0.2.0 ── each merge ──► 0.2.0-rc.1, rc.2… ──► image ──► dev
        │ (version complete: PR)
        ▼
main ◄── 0.2.0 ──► images 0.2.0 + 0.2 ──► production
  ▲
hotfix/0.2.1 (from tag 0.2.0) ── PR ──► main ──► 0.2.1, then ported to the current release-candidate
```

| Branch | Role |
|---|---|
| `main` | Reflects production. Only receives finished versions and hotfixes. |
| `release-candidate/X.Y.Z` | Integration branch of the version in progress. Every merge produces a release candidate. |
| `feature/<issue>-<topic>`, `fix/<issue>-<topic>` | Work branches, created from the release-candidate branch, merged back through a pull request linked to an issue (`Closes #N`). |
| `hotfix/X.Y.Z` | Production fix (patch + 1), created from the latest stable tag. |

There is no `develop` branch: the release-candidate branch plays that role for its version.

## Versions and tags

[Semantic Versioning](https://semver.org), no `v` prefix, dot-separated release-candidate number (`0.2.0-rc.10` sorts after `0.2.0-rc.9`).

**Tags are created by CI, never by hand** (`Release` workflow):

| Event | Tag | Image(s) | GitHub Release |
|---|---|---|---|
| Merge into `release-candidate/X.Y.Z` | `X.Y.Z-rc.N` (N = last + 1) | `X.Y.Z-rc.N` | pre-release |
| Merge of `release-candidate/X.Y.Z` into `main` | `X.Y.Z` | `X.Y.Z`, `X.Y` | release |
| Merge of `hotfix/X.Y.Z` into `main` | `X.Y.Z` | `X.Y.Z`, `X.Y` | release |
| Any other push on `main` | none | none | none |

Creating a release-candidate branch publishes nothing: the first release candidate comes with the first merge.

The `pom.xml` version is informational; the workflow sets the real version before building, so the jar and the image always carry the same version.

## Snapshots (temporary test images)

To try work in progress in the dev environment without creating a release candidate:

- add the **`snapshot`** label to the pull request: an image is built, then rebuilt on every push while the label stays;
- or run **Actions › Snapshot › Run workflow** on any branch (once the workflow is on `main`).

| Condition | `pom.xml` version ends with `-SNAPSHOT` (convention: `X.Y.Z-SNAPSHOT` on `release-candidate/X.Y.Z`) |
|---|---|
| Image | `X.Y.Z-SNAPSHOT-<short sha>` |
| Git tag / release / RC counter | none / none / unchanged |
| Lifetime | deleted after 7 days (repository variable `SNAPSHOT_MAX_AGE_DAYS` to change it) |

## Day-to-day

```bash
# Start a version
git checkout main && git pull
git checkout -b release-candidate/0.2.0
git push -u origin release-candidate/0.2.0
# first PR into it: set the pom.xml version to 0.2.0-SNAPSHOT

# Work on a feature of that version
git checkout -b feature/12-seeder release-candidate/0.2.0
# ... commits, push, PR into release-candidate/0.2.0 -> merge -> 0.2.0-rc.N in dev

# Ship the version
# PR release-candidate/0.2.0 -> main, merge -> 0.2.0 for production

# Hotfix
git checkout -b hotfix/0.2.1 0.2.0
# ... fix, PR into main -> 0.2.1, then PR (or cherry-pick) into the current release-candidate
```

An image is never rebuilt: the same image is promoted from one environment to the next, only the configuration changes.

## Branch protection

Rulesets on `main` and `release-candidate/**`: pull request required, CI (`build-and-test`) must pass, no force push, no deletion of `main`.
