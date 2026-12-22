# Branching and releases

## Branches

| Branch | Role |
|---|---|
| `main` | Integration branch (default). Every feature lands here through a pull request linked to an issue (`Closes #N`). |
| `feature/<issue>-<topic>` | Short-lived work branch, created from `main`. |
| `hotfix/X.Y.Z` | Fix for the version running in production: created from the production tag, released as `vX.Y.Z` (patch + 1), then merged back into `main`. |

## Versions

[Semantic Versioning](https://semver.org): `MAJOR.MINOR.PATCH`.

| Tag | Meaning |
|---|---|
| `v1.4.0-rc.1`, `v1.4.0-rc.2`… | Release candidate of the version in progress (pre-release). |
| `v1.4.0` | Released version. |
| `v1.3.1` | Hotfix of `v1.3.0`. |

The `pom.xml` version on `main` stays a `-SNAPSHOT`; the release workflow sets the real version from the tag.

## Releasing

```bash
git tag v1.4.0-rc.1        # on the commit to release
git push origin v1.4.0-rc.1
```

The `Release` workflow then:

1. builds and tests the application with the tag's version;
2. builds the container image and pushes it to GitHub Container Registry:
   - `ghcr.io/<owner>/nida-i:1.4.0-rc.1` for a release candidate;
   - `ghcr.io/<owner>/nida-i:1.4.0` and `:1.4` for a release;
3. creates the GitHub Release (marked as pre-release for an RC).

An image is never rebuilt: the same image is promoted from one environment to the next, only the configuration changes.
