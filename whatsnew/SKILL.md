---
name: release-notes
description: Generate Google Play Console "What's new" release notes from git commit messages since the latest tag. Use when the user asks for release notes or what's new.
---

Run this single command and read only its output (no files, no diffs, no code):

git log $(git describe --tags --abbrev=0 2>/dev/null || git rev-list --max-parents=0 HEAD)..HEAD --no-merges --format=%s

Using only those commit messages, write Google Play "What's new" notes:
- Describe what users will notice: new features, fixes, improvements
- Ignore refactors, tests, CI, docs, dependency updates, version bumps
- Rewrite in simple, friendly language with no technical terms or prefixes
- 3 to 6 bullets, each starting with "• ", max 500 characters total
- Output only the notes, nothing else