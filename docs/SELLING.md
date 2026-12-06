# Selling — archived

**Naghma is 100% free since v0.1.3 (2026-12-06).** There is no paid tier, no key
and no checkout anymore.

What happened:

- The Gumroad product (`gumroad.com/l/naghma-pro`, $6) was **unpublished** on
  2026-12-06 — it stays visible to the seller but no one can buy it.
- The desktop app's licence check, the Android key/rewarded-ad flow and the ad
  banners were removed from the code.
- The landing page sells a $0 download from GitHub Releases.

The key-issuing tooling still exists for historical installs
(`private/issue-key.ps1`, `private/LicenseTool`), but no new keys are needed:
everything a key unlocked is now in the free build.

If selling is ever resumed, the old plan lived in the git history of this file
(`git log --follow -- docs/SELLING.md`), and `docs/GUMROAD-PASTE.md` was removed
the same day.
