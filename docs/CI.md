# CI and dependency updates

Every pull request to main runs unit tests and assembles the debug APK. PRs receive a read-only token. Publishing runs in a separate job only on main, after successful verification.

Dependabot checks weekly. Minor/patch updates are grouped. Major updates require manual review. The guarded auto-merge workflow only accepts successful, unambiguous Dependabot PR runs with unchanged head and base and simple same-major version-only diffs on allowed paths. Unsupported formats remain manual. No PR artifacts or code are executed by the privileged merge job. After an automatic merge, it explicitly dispatches the main build because GITHUB_TOKEN merges do not trigger ordinary push workflows.

For stronger protection, require the Verify APK check and up-to-date branches in a main branch ruleset. The repository owner must enable those settings in GitHub.
