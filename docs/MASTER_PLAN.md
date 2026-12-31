# CHRONOS — authoritative P1–P9 master plan

**Last reviewed:** 28 December 2026  
**Repository:** [SkyCo-Online/Chronos](https://github.com/SkyCo-Online/Chronos)  
**Current branch for active work:** `feature/personal-events`  
**Application ID:** `chronos.skyco.online`  
**Project owner:** SkyCo

This is the single delivery-status record for CHRONOS. Update it whenever a material implementation, verification result, risk, or scope decision changes. The product requirements remain defined by the CHRONOS product specification; this document records the evidence-based delivery plan against those requirements.

## 1. Project identification and classification

CHRONOS is an independent Android Bikram Sambat and Gregorian calendar/date-utility application. Its intended operating model is local-first and offline for core calendar functions, with bundled calendar data and user-owned device storage.

**Maturity classification: EXISTING — work underway.** The repository is not a blank starter. It already contains a Kotlin/Jetpack Compose application, a year-table-based BS/AD conversion engine, a bundled calendar dataset, initial dashboard/month/converter screens, JVM unit tests, CSV validation, and a GitHub Actions build pipeline. Preserve this implementation and extend it incrementally.

**Current project status: IN PROGRESS.** CI has successfully validated the bundled CSV, run the current JVM unit-test task, assembled a debug APK, and uploaded that APK as a workflow artifact. This is not proof of device installation, runtime correctness on a physical device, or production readiness.

## 2. Baseline inventory — inspected 27 December 2026

| Area | Evidence in repository | Baseline status |
|---|---|---|
| Android project | Kotlin, Jetpack Compose, Gradle Kotlin DSL; namespace/application ID `chronos.skyco.online`; min API 26 | COMPLETE — UNVERIFIED on device |
| Main navigation | Home, Calendar, Convert, Events, Settings tabs | PARTIAL |
| Home dashboard | Current Gregorian date and a BS mapping with evidence/source information | IMPLEMENTED |
| Monthly calendar | BS monthly grid with Gregorian day equivalents and month navigation | IMPLEMENTED; selected-date detail added on feature branch |
| Date conversion | BS↔AD using explicit annual month lengths and Gregorian anchors | IMPLEMENTED |
| Calendar data | 109 rows, BS 1975–2083; annual evidence and source fields | PARTIAL against planned 1975–2100 scope |
| Calendar engine | Rejects unsupported dates; validates year sequence, anchor continuity, month counts, day lengths and evidence values | IMPLEMENTED; broader validation required |
| Events and public holidays | Offline Events screen and 2083 source-labelled public-holiday snapshot (39 rows) | PARTIAL — federal notice, later date announcements and two provincial additions; wider festival and multi-year coverage pending |
| Age/date-difference calculators | AD/BS age and date-difference tools implemented on open draft PR #3 | IMPLEMENTED ON PR #3; CI VERIFIED; DEVICE QA PENDING |
| Personal events/bookmarks | Room-backed create/view/delete for one-time personal dates on draft PR #5; bookmarks, recurrence and backup/restore remain pending | IN PROGRESS — EXACT-HEAD CI RUNS #72/#73 PASSED; DEVICE QA PENDING |
| Database/preferences | Room local personal-event database on draft PR #5; settings DataStore remains on draft PR #4 | ROOM BUILD AND UNIT CI VERIFIED ON PR #5; DEVICE QA PENDING |
| Home-screen widgets | No Glance widget implementation found in inspected source tree | NOT STARTED |
| Localisation | Persistent English/Nepali language setting, localized current screens/calendar labels/numerals on draft PR #4; Events screen remains on PR #1 | IN PROGRESS — EXACT-HEAD CI VERIFIED; DEVICE QA PENDING |
| Themes | Initial Compose theme exists; full Light/Dark/AMOLED selection not implemented | PARTIAL |
| Backup/restore | No local export/restore implementation found | NOT STARTED |
| Privacy | Initial manifest requests no internet, location, contacts or account permissions | GOOD BASELINE; review again as features are added |
| Automated checks | Python CSV validator, JVM tests, debug APK assembly and artifact upload pass on the exact heads of draft PRs #1–#3 | CI VERIFIED ON OPEN PRS; MAIN INTEGRATION PENDING |
| Device validation/release | Debug APK CI artifact exists; no evidence of emulator/physical-device install, signed release APK or release acceptance | NOT STARTED |

### Existing source and verification evidence

- Main branch commit inspected: `c2f84275a6ed4758588310043b587474985c96f3` (`docs: align setup guide with Android SDK 37.0`).
- The most recent inspected Android CI run was run 18; all job steps completed successfully, including calendar CSV validation, unit tests, debug APK assembly and artifact upload.
- The uploaded CI artifact was named `chronos-debug-apk`. It is a debug build artifact, not a signed production release.
- The current asset has 109 consecutive BS year rows (1975–2083).
- A comparison of the twelve monthly lengths for every overlapping year against `amitgaru/nepali-datetime` found no month-length differences for 1975–2083. This is an independent cross-check, not proof that every disputed year is officially correct.
- The current data documentation identifies five disputed years: 1989, 1991, 1993, 2004 and 2062. The app must continue to disclose the stored evidence status and must not turn consensus/disputed data into an “officially verified” claim.
- The data currently labels BS 2081–2083 as verified against cited panchangs; retain those year-level source references.

## 3. Scope and non-negotiable decisions

### Mandatory product outcomes

1. Accurate BS/AD conversion using explicit, sourced calendar tables; invalid and out-of-range dates must be rejected clearly.
2. A usable home dashboard, navigable BS monthly calendar, selected-date details and bidirectional converter.
3. A locally available festival and holiday catalogue which distinguishes officially declared holidays from estimated/customary dates.
4. Age and date-difference tools, upcoming-event views, and personal important dates.
5. English and Nepali interface/localisation, including Nepali month/day names and numerals.
6. Four configurable Android widgets: compact 1×1, today, monthly calendar, and upcoming events.
7. Local persistence, settings, bookmarks, backup and restore.
8. Offline operation for core features, privacy-conscious permissions, responsive layouts, and accessible visual themes.
9. A signed, installable APK tested on a supported Android device or emulator.

### Calendar data gate — do not fabricate support

The product specification targets 1975–2100 BS. The inspected CHRONOS table currently ends at 2083 BS. The separate `nepali-datetime` Apache-2.0 table contains month lengths through 2100 and matches the existing CHRONOS month lengths for the overlapping 1975–2083 rows, but the extra rows do not currently have the annual official provenance required by CHRONOS's accuracy policy.

As of this review, the Nepal Panchanga Nirnayak Bikas Samiti had published a notice seeking submissions for the BS 2084 panchang. No approved BS 2084 panchang was located in the inspected official material. Therefore:
- do not append 2084–2100 values and label them verified;
- keep the currently supported table bounded by its actual data;
- when official annual panchangs become available, add each year only after independent checking and record its source and evidence status;
- if provisional/consensus future mappings are ever added, keep them visibly distinct from official/verified mappings and obtain an explicit product decision before doing so.

### Reference-product boundary

The public Nepali Gatey repository inspected is a product/reference page, not an open-source Android code repository. Its licence is proprietary and restricts copying and reverse engineering. CHRONOS must not copy its implementation, source, APK, brand assets or proprietary design. Use only broad product-level requirements already in CHRONOS's own specification; use independently licensed/open sources with attribution when incorporating third-party code or data.

## 4. P1–P9 delivery roadmap and gates

Gate labels: **PASS**, **CONDITIONAL PASS**, **HOLD**, **NOT APPLICABLE**. Task statuses use **NOT STARTED**, **IN PROGRESS**, **COMPLETE — UNVERIFIED**, **COMPLETE — VERIFIED**, **BLOCKED**, **ON HOLD**, **NOT APPLICABLE**.

### P1 — Discovery, inspection and baseline audit
**Objective:** Understand the real implementation and preserve sound existing work.  
**Current gate: CONDITIONAL PASS.**

Completed from accessible evidence:
- inspected the product specification and this repository's file tree, app configuration, manifest, calendar engine, repository parser, UI, tests, CSV asset, build workflow, README and data/third-party notices;
- confirmed an existing codebase and successful CI history;
- identified missing product areas and the current dataset/provenance boundary.

Remaining:
- inspect and run the app on an Android emulator/device;
- inspect the actual rendered user journey at representative screen sizes;
- verify the delivered CI artifact can be installed and launched.

P1 exit evidence: source inventory, current CI run, and this baseline. The gate is conditional because runtime/device inspection is unavailable in the current connected environment.

### P2 — Strategy, requirements and master planning
**Objective:** Convert the existing product specification into a sequenced, measurable delivery plan.  
**Current gate: CONDITIONAL PASS.**

This document consolidates the current baseline, stage order, priorities, acceptance criteria, risks and release requirements. The original CHRONOS specification remains the product scope authority. Refine this plan when product decisions or new official calendar sources change the supported scope.

### P3 — Architecture, design and foundations
**Objective:** Complete foundations without rewriting working code.  
**Current gate: HOLD.**

Required work:
- retain the Kotlin/Compose + MVVM direction and existing calendar engine;
- decide and implement the local data model for festivals, holidays, personal events and bookmarks;
- add Room for structured user/event data and DataStore for preferences as specified;
- establish repository/view-model boundaries where required by growing features;
- establish English/Nepali string resources, numeral formatting and theme tokens;
- plan Android Glance widget data/update architecture and safe backup format;
- record source/licence provenance for every bundled external dataset and dependency.

Exit evidence: architecture and data decisions documented, required build foundations present, and foundation tests pass.

### P4 — Core implementation and execution
**Objective:** Build the primary user-facing functionality.  
**Current gate: HOLD.**

Work packages, in dependency order:
1. Calendar-engine and dataset boundary/round-trip coverage is implemented and CI-verified; keep the supported table bounded to BS 1975–2083.
2. Date selection, date details and the 2083 source-labelled Events catalogue are implemented on draft PR #1; exact-head CI run #41 passed. Device QA remains outstanding.
3. Public-holiday parser hardening is implemented on draft PR #2, stacked on PR #1; exact-head pull-request CI run #55 passed. Device QA remains outstanding.
4. Age and date-difference calculators are implemented on draft PR #3; exact-head CI run #57 passed. Device QA remains outstanding.
5. Current UI localization, persisted English/Nepali selection, Nepali calendar labels and numerals are implemented on draft PR #4; exact-head CI run #65 passed. The source-labelled Events screen is still on PR #1 and must be localized after integration.
6. Complete remaining source-backed festivals, annual notices, upcoming-event summaries and personal important dates. The bundled 2083 catalogue has 39 source-labelled records: 37 dated and two pending; see `docs/CALENDAR_EVENTS.md`.
7. Add persistence, bookmarks and local backup/restore.
8. Implement the four widgets and configuration.

Build in small feature branches/PRs; do not merge an unverified feature to `main`.

### P5 — Feature completeness, integration and functional validation
**Objective:** Make the required components work together end to end.  
**Current gate: HOLD.**

Acceptance work:
- test both conversion directions and round-trips across every supported day;
- validate year/month transitions and range boundaries;
- verify event dates, event categories, source labels, holiday status and countdowns;
- verify personal events/bookmarks persist through process restart;
- verify backup/restore integrity and failure handling;
- verify widgets render the same dates/events as the app and refresh after time/date changes and device restart;
- verify every required main and secondary navigation flow;
- verify missing/out-of-range/invalid data produces safe, understandable UI.

### P6 — Comprehensive quality and risk assurance
**Objective:** Test the actual app against quality and risk requirements.  
**Current gate: HOLD.**

Required evidence:
- automated unit/integration tests for the calendar engine, data parsing, persistence, calculators and event resolution;
- emulator and physical-device journey checks where available;
- Android 8.0+ compatibility sampling and layout checks;
- accessibility review (contrast, touch targets, labels, text scaling and screen reader basics);
- offline/airplane-mode operation;
- permissions/privacy audit after each new dependency or feature;
- startup, scrolling, conversion and widget refresh performance checks;
- backup/restore and restart/recovery checks;
- severity-ranked defect register with retest results.

The existing CI pass is a useful baseline, not a P6 pass.

### P7 — Optimisation, polish and final acceptance
**Objective:** Deliver a coherent, accessible and polished experience.  
**Current gate: HOLD.**

Required work:
- review Home, Calendar, Convert, Events, calculators, Settings and widgets as one coherent product;
- finish theme selection (Light, Dark, AMOLED/pitch black) and customisation;
- review small-screen layouts, larger screens, text scaling, empty/error/loading states and navigation;
- remove unfinished placeholders and inconsistent copy;
- complete final acceptance journeys in both languages;
- record residual limitations and obtain product acceptance.

### P8 — Release, deployment and delivery
**Objective:** Produce and verify the installable Android release.  
**Current gate: HOLD.**

Required work:
- validate release configuration, versioning, package identity, signing and permissions;
- produce a signed APK (and optional AAB only if distribution requires it);
- install the release on a real device or emulator;
- test first launch, updates/upgrade where applicable, offline operation, widgets, persistence and backup restore;
- publish release notes, checksums and required third-party notices;
- retain a reproducible build record and rollback/recovery instructions.

A CI debug artifact does not satisfy this gate.

### P9 — Final verification and closeout
**Objective:** Verify the full project and establish maintenance.  
**Current gate: HOLD.**

Required work:
- audit all mandatory requirements against evidence;
- confirm all applicable P1–P8 gates and close or formally accept remaining issues;
- consolidate documentation and change history;
- establish responsibility for calendar-data updates, official holiday updates, security/dependency updates and user feedback;
- separate post-release enhancements from original release requirements;
- publish a final acceptance/closeout report.

## 5. Immediate priority queue

| Priority | Work item | Why it comes next | Status |
|---|---|---|---|
| P0 | Complete calendar date selection and details; run CI | Directly completes already-specified calendar interactions without rework | COMPLETE — CI VERIFIED; DEVICE QA PENDING |
| P0 | Expand data/engine boundary and round-trip tests | Calendar accuracy is the highest-risk core dependency | COMPLETE — VERIFIED IN CI |
| P0 | Keep future years blocked pending official source validation | Prevents a false 1975–2100 accuracy claim | ON HOLD |
| P0 | Harden public-holiday BS date parsing and range ordering | Prevents malformed or reversed BS ranges entering the offline event catalogue | COMPLETE — CI VERIFIED; independent focused and broader verification still required |
| P1 | Source and implement official/expected festival and holiday records | Required for Events and Home summaries | IN PROGRESS — 2083 federal notice plus later announcements and province gazettes bundled; 39 records (37 dated, 2 pending); wider festival and annual coverage remains pending |
| P1 | Add age and date-difference calculators | Required date utilities using the existing engine | IMPLEMENTED ON OPEN DRAFT PR #3 — EXACT-HEAD CI VERIFIED; DEVICE QA PENDING |
| P1 | Add Nepali/English localisation and numerals | Required core experience | IN PROGRESS — DRAFT PR #4 EXACT-HEAD CI VERIFIED; EVENT SCREEN AND DEVICE QA PENDING |
| P1 | Add local persistence, personal dates, bookmarks and backup/restore | Required for offline user-owned data | IN PROGRESS — PR #5 adds one-time personal dates; bookmarks and backup/restore remain pending |
| P1 | Add the four Android widgets and refresh/restart tests | Major product requirement | NOT STARTED |
| P2 | Device QA, accessibility/performance review and signed release | Required to move from buildable source to a verified APK | NOT STARTED |

## 6. Acceptance criteria

CHRONOS is not release-ready until all mandatory criteria below have evidence:

- **Calendar accuracy:** Every supported date has a source-backed mapping. BS→AD and AD→BS round-trip correctly for every supported day; invalid month/day and out-of-range inputs fail explicitly. Year anchors and adjacent dates are continuous. Known published reference dates pass.
- **Data integrity:** Calendar, event and holiday records retain source/evidence/status metadata. Official holidays are distinguishable from expected/customary observances. No fabricated future dates. The 2083 source-labelled catalogue has 39 records: 37 dated and two to-be-announced (federal Eid al-Fitr and federal Siruwa Pawani). Automated tests cross-check both BS endpoints of every dated record against the bundled calendar engine and reject guessed pending dates.
- **Core experience:** Dashboard, monthly calendar, selection/details, converter, events, calculators, personal dates and settings work as complete journeys.
- **Localisation:** English and Nepali are complete for all release screens, including month names, weekdays, event names and numerals.
- **Offline/privacy:** Core app works in airplane mode. No account, remote calendar dependency or unnecessary permission is introduced. Any optional update mechanism must be clearly separated from core operation and documented.
- **Persistence:** Personal data and settings survive process/device restart. Export/restore preserves data and fails safely on invalid backups.
- **Widgets:** All four widgets render correct data, respect configured theme/appearance, update appropriately, open the right app screen and recover after restart.
- **Quality:** Critical/high issues resolved or explicitly accepted; accessibility, representative device layouts, performance and error handling reviewed.
- **Release:** Signed APK installs and launches on supported Android; smoke tests pass; release notes and third-party notices are included.

## 7. Risks, dependencies and decisions

| ID | Risk / dependency | Severity | Control / current decision |
|---|---|---|---|
| R1 | Product target 1975–2100 exceeds the currently verified CHRONOS dataset (1975–2083) | CRITICAL | Do not claim full target coverage; extend only with sourced and validated annual data |
| R2 | Future BS panchangs may not yet be approved/published | HIGH | Check NPNS and Ministry of Home Affairs publications before adding future mappings/holidays |
| R3 | Five historical years are marked disputed in the existing source data | HIGH | Preserve disputed status; research and document adjudication before changing the selected mapping |
| R4 | Current CI success could be mistaken for device/release validation | HIGH | Require emulator/physical install and runtime QA before P8 |
| R5 | Event/holiday dates can change and carry different official status | HIGH | Store status, authority/source, publication date and last review; distinguish official from expected |
| R6 | New widgets/background update work can introduce battery/performance issues | MEDIUM | Use efficient scheduling; measure real widget refresh behaviour |
| R7 | Local backup can expose personal data if handled carelessly | HIGH | Keep export local, avoid remote upload, document format and protect temporary files |

### Key technical decisions

- Continue with Kotlin, Jetpack Compose, Gradle and the existing table-driven conversion engine.
- Retain bundled/offline calendar data. Do not replace it with a runtime API.
- Keep evidence/source metadata visible in diagnostics or date details.
- Keep the current 1975–2083 range until later years pass the same provenance and validation gate.
- Use a feature branch and CI for meaningful changes; no direct, unreviewed main-branch commits.
- No code or assets from proprietary Nepali Gatey will be copied.

## 8. Sources of truth

- Product requirements: CHRONOS project specification supplied for this project.
- Process and gate policy: Universal P1–P9 Project Excellence Framework supplied for this project.
- Repository implementation and status: [SkyCo-Online/Chronos](https://github.com/SkyCo-Online/Chronos).
- Existing dataset provenance: `docs/CALENDAR_DATA.md` and `THIRD_PARTY_NOTICES.md` in the repository.
- Current cross-check source: [amitgaru/nepali-datetime](https://github.com/amitgaru/nepali-datetime) (Apache-2.0; use as a comparator, not as proof that unapproved future years are official).
- Official panchang authority to monitor: [Nepal Panchanga Nirnayak Bikas Samiti](https://npns.gov.np/).
- Public holiday sources to monitor: Nepal Ministry of Home Affairs official notices and applicable provincial gazettes; retain scope and source provenance when provincial dates are included.

## 9. Change log

- **27 Dec 2026:** Initial evidence-based P1–P9 baseline consolidated from the supplied requirements and inspected GitHub repository. Confirmed the existing 1975–2083 table has identical month-length rows to the independent `nepali-datetime` table for the overlapping years. Recorded the 2084+ provenance hold. Added selected-date interaction and exhaustive dataset round-trip/reference tests on `feature/calendar-date-selection`. CI run 51990746868 passed CSV validation, JVM unit tests, debug APK assembly and artifact upload for commit `1c805e086280f7dcefde04eca6b572e0983d8790`; UI interaction still requires device QA.
- **27 Dec 2026:** Added the offline Events screen, 2083 federal public-holiday snapshot, parser validation and full BS/AD tests. Android CI run 51993617190 passed on commit `f411f1b41a495cbc9fff64ae926d952dc7306c27`. Later government announcements, published date information and provincial gazettes were reconciled in the source-labelled 39-record catalogue (37 dated, two pending). The complete revised code/data snapshot passed Android CI run **#40 / 51994282885** on commit `4fb51b5ebdabb2f4c21497f01130a6f73dbb15c9`: CSV validation, JVM unit tests, debug APK assembly and artifact upload. The master-plan-only evidence update is a later PR head and is rechecked by its own workflow run.

- **27 Dec 2026:** Hardened the public-holiday parser against non-canonical BS date strings, impossible month/day components and reversed BS ranges; added three focused regression tests. Changes are on `feature/holiday-date-validation` in [draft PR #2](https://github.com/SkyCo-Online/Chronos/pull/2) and await a fresh Android CI result. PR #2 is stacked on draft PR #1 because the parser and test files were introduced by that parent change. No calendar mappings or holiday dates were changed. Device QA remains outstanding.
- **27 Dec 2026 — verification routing:** Draft PR #2 is open against `feature/calendar-date-selection`, the base branch of draft PR #1. The current Android CI workflow filters pull requests to `main` only, so no workflow run or commit status was created for PR #2's head. The parent PR #1's successful run does not verify PR #2. Do not mark this increment verified or merge it until a CI run covers its exact final head; after PR #1 is integrated, retarget/revalidate this increment against `main`, or deliberately adjust CI branch routing and trigger a fresh run.


## Execution update — 28 December 2026

- **CI routing correction implemented on `feature/holiday-date-validation`:** the Android CI workflow now runs on pushes to this feature branch and on pull requests targeting `feature/calendar-date-selection`, in addition to the existing `main` triggers. This allows the stacked holiday-validation PR to receive CI on its own head instead of relying on the parent PR's result.
- Workflow change commit: `adf048c112d98079c35ce70174e17c10c29be49d`.
- The workflow change created a new PR #2 head. GitHub Actions run #43 (push) and run #44 (pull_request) both completed successfully with conclusion `success` for commit `48902365df99002b8202356052f30b8671b9cc34`. Run #44 is the PR verification event. The earlier `947b7c0` result is not used as evidence for this final head.
- Focused tests and a broader local Android build were not executable in this connected GitHub-only environment. Device/emulator QA remains outstanding.
- BS support remains bounded to 1975–2083. No calendar mappings, month lengths or holiday dates were modified.
- Next priority: inspect the new head and CI run, then complete focused tests, broader regression/build verification and device QA. Keep PR #2 draft until all gates are satisfied.


- **28 Dec 2026 — CI follow-up:** Rechecked GitHub Actions for exact head `48902365df99002b8202356052f30b8671b9cc34`. Android CI run #43 (push) and run #44 (pull_request) both completed successfully. The workflow executes bundled CSV validation, JVM unit tests and debug APK assembly. This is positive CI evidence for the current head, but it does not replace the required independently recorded focused-test and broader-regression passes; no emulator/physical-device QA was available. PR #2 remains draft and unmerged. Calendar support remains BS 1975–2083.


## Execution update — 28 December 2026 (automation run 5)

- Re-inspected repository branches, open PRs, issues, current master plan and recent Actions runs. PR #1 remains open/draft against `main`; PR #2 remains open/draft and stacked on `feature/calendar-date-selection`. The default branch remains unchanged. PR #2 head before this increment was `d141d59ebe8731d541caca31037fff6c373bbae2`; Android CI runs #45 (push) and #46 (pull_request) both succeeded for that exact head.
- **Implementation:** `PublicHolidayRepository.load` now loads the bundled `CalendarEngine` and passes it into parsing. Every fixed holiday BS start and end date is checked through `CalendarEngine.toAd`, enforcing the actual supported year and exact month length rather than the previous generic day 1–32 bound. This also rejects BS dates outside the bundled range. Existing ordering and Gregorian-date checks remain.
- **Regression coverage:** updated `PublicHolidayRepositoryTest` to supply the bundled engine to parsing and added a test that derives a month whose actual length is shorter than 32 days and verifies that the next day is rejected. Existing malformed-format, invalid-month, reversed-range, pending-date and BS/AD cross-check tests remain.
- Changed files: `app/src/main/java/chronos/skyco/online/data/PublicHolidayRepository.kt`; `app/src/test/java/chronos/skyco/online/data/PublicHolidayRepositoryTest.kt`.
- Commits: parser `da2a921761e32f71794de553b782acef0bbe7606`; regression test `85fe03ae30917c627b4635668c667e56adf131a5`.
- A new GitHub Actions run is required for the new final head. Focused local tests and a separate broader local build were not executable through the connected GitHub interface. Device/emulator QA remains outstanding. Do not treat runs #45/#46 as evidence for these later code commits.
- Calendar data and event dates were not changed. Supported range remains BS 1975–2083; no future year or holiday date was inferred.
- Next priority: inspect the new head's push and PR CI results; then independently verify tests/build and complete Android device QA. Keep PR #2 draft and unmerged until every required gate and review is satisfied.

- Follow-up integrity hardening: parser now also requires each fixed holiday's BS start/end conversion to equal the corresponding stored Gregorian start/end date. This makes the source pair consistency check active at runtime, not only in the unit test. Commit `8b7cbe1e6db1b901d02aa2b4f665885ed9d70d2f`. The earlier runs #51/#52 covered preceding head `b82e14198195639d5be497a53cde98f5cea93cce` only and do not verify this follow-up commit; fresh CI is required.
## Execution update — 28 December 2026 (calculator delivery)

- Rechecked the exact current heads and pull-request CI. PR #1 (`110f0d753a9372de7cca7fd0e3b3a8f0456dbb4c`) passed Android CI run #41. PR #2 (`3bd038ffaa969a550e44501207c0ac6b9fa436ce`) passed push run #54 and pull-request run #55. PR #3 (`54b393faa7bb323bf88d92d4c7971dcc0e3b6331`) passed pull-request run #57.
- PR #3 adds Gregorian age in years/months/days, total days lived, a next-birthday countdown, BS birthday handling bounded by the verified calendar table, and AD/BS date-difference inputs. Run #56 first exposed missing date-format helpers; they were added in the follow-up commit and run #57 then passed CSV validation, unit tests, debug APK assembly and artifact upload.
- All three PRs remain open, draft, unmerged and mergeable. PR #2 is stacked on PR #1. Device/emulator QA remains outstanding.
- The local workspace has no Java/Gradle/Android SDK, so verification is from GitHub Actions; no physical-device result is claimed.
- Supported BS data remains 1975–2083. No calendar mappings or holiday dates were extrapolated.
- Next P1 implementation item: English/Nepali localisation and Nepali numeral/month/weekday rendering, after review and integration of the current draft PRs.

## Execution update — 28 December 2026 (localization)

- Draft PR #4 adds a persisted English/Nepali language preference using Preferences DataStore 1.3.0, translations for the current app screens, Nepali month/weekday names and numerals, Nepali-numeral parsing for AD/BS inputs, and tests for language mapping and numeral conversion.
- Current PR #4 head is `1d2c6a4e83c98385c795628654716cbf7aa49818`. Android CI push run #64 and pull-request run #65 both passed for this exact head: CSV validation, JVM unit tests, debug APK assembly and artifact upload.
- The README limits its claim to the current screens. The Events screen is still on separate draft PR #1 and is not yet localized.
- PR #4 is stacked on draft PR #3; all four current project PRs remain open and unmerged. Device/emulator language-switch and persistence QA remains outstanding.
- Next localization action after PR #1 integration: localize the source-labelled Events screen and verify language switching/persistence on device. Remaining release work includes personal dates/storage, widgets, full functional/device QA and a signed release APK.

## Execution update — personal dates

- A new `feature/personal-events` branch is stacked on PR #2. It adds offline Room storage for one-time personal dates, supports validated BS and Gregorian entry, lists saved dates with both calendar representations where the bundled engine supports them, and includes confirmed deletion.
- The data model stores dates as timezone-independent Gregorian epoch days. BS entry is converted through the bundled calendar engine; Gregorian dates outside the supported BS table remain saveable and are shown with their Gregorian date only.
- CI is associated with PR #5; device QA remains outstanding. Recurrence, reminders, bookmarks, backup/restore and broader event browsing remain unfinished.


## Verification follow-up — personal dates

- Personal-event code commit `4133e7d6aabce705e69d2e68d7bdc822cbf9a105` passed Android CI push run #72 and pull-request run #73. Both validated the bundled CSV, ran JVM unit tests, assembled the debug APK and uploaded the artifact.
- CI first exposed the AGP 9.5/KSP generated-source registration conflict; the branch records the documented compatibility setting in `gradle.properties`. The next compile pass found a duplicate Compose annotation, which was removed before the successful runs.
- The KSP compatibility setting is a toolchain workaround to revisit when KSP uses the built-in Kotlin Android source-set API. Persistence-after-restart and other device QA remain unverified.

## 2026-12-28 18:44 Brisbane — scheduled execution 6

- Repository state rechecked: main remains `c2f84275a6ed4758588310043b587474985c96f3`; active personal-events branch was `ad0b11d3bde2b70f5cb6ef3439e75274e023bb40` before this run.
- Draft PR #5 (`feature/personal-events` → `feature/holiday-date-validation`) is open, stacked, and has no submitted reviews. Its exact prior head passed Android CI run #74; this validates that head only.
- Added two focused parser regression tests: impossible Gregorian leap-day rejection and rejection of BS 2084 outside the bundled supported range. The calendar dataset remains unchanged at BS 1975–2083.
- Test change commit: `8d6815a0659de95ba6c9ad2cbe4c81927d2b0cf3`. This new head resets exact-head CI verification; no test/build/CI result is claimed for it yet.
- Device QA for Room persistence across process restart and personal-date create/delete remains pending.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. No PR merge or release was attempted.
- Next: run focused parser tests and the full Android CI on the new exact head; then inspect Room migration/schema and Events-screen localisation integration before expanding personal-date behaviour.

## Execution record — 28 December 2026, 21:38 Brisbane

- Inspected the active feature/personal-events branch, authoritative roadmap, five open draft PRs, branch list, and personal-events exact-head CI.
- PR #5 head at inspection: 1f3488206ecaa8707880e7dbc23e6f4432352ebb; GitHub Actions run #81 completed successfully for that exact commit (pull_request event).
- Added two focused parser regression tests in PersonalEventDateParserTest.kt: surrounding whitespace is trimmed for Gregorian input, and a BS day of 33 is rejected by the bundled CalendarEngine. No production parser behavior or calendar data changed.
- Test commit: cf83ba230d9135d8e98bb573f89344637a9acba2 on feature/personal-events.
- The new test commit has not yet been independently executed; exact-head CI is required. Run #81 predates this new commit and does not verify it.
- PR #5 remains open and draft, stacked on PR #2. PRs #1–#5 remain open drafts; no merges or releases were performed.
- Calendar range remains BS 1975–2083. No new mappings, month lengths, or holiday dates were added.
- Next: inspect exact-head CI for the new test commit, then complete focused and broader tests. Device QA for personal-date create/delete/restart and language switching remains outstanding.

## Execution record — 29 December 2026, 00:46 Brisbane

- Rechecked repository metadata, all six branches, all five open pull requests, open issues, the active personal-events PR and recent Actions history. No open issues were returned. PRs #1–#5 remain open drafts; PR #5 is stacked on PR #2 and has no submitted reviews.
- Corrected the previous execution's CI status: Android CI run #85 completed successfully for exact personal-events head `a4f36e01478f633dde7dcc91a0add51295c31a78`. Earlier runs #82–#84 are not substituted for this exact-head result.
- Inspected the Room repository and found its title constraints (trim, non-empty, maximum 80 characters) and deletion delegation lacked direct repository unit tests.
- Added `app/src/test/java/chronos/skyco/online/data/PersonalEventRepositoryTest.kt` with five tests: trimmed title + epoch-day storage, blank-title rejection without DAO write, over-limit rejection without DAO write, exact-limit acceptance, and deletion by stable ID. The tests use a recording DAO; they do not claim to test Room disk persistence or process restart.
- Test commit: `afa8ef0bbec53b10dc81a882057e6e7a34a0b76c` on `feature/personal-events`. This new commit requires fresh focused and full CI; no local Gradle execution or CI success is claimed yet.
- Updated the current execution record after the implementation commit. Calendar data and supported range remain unchanged at BS 1975–2083.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. PR #5 remains draft and unmerged. Device QA (Room persistence across restart, create/delete, language switching) remains outstanding.
- Next: inspect the new CI run, fix any compile/test failures, then add an Android Room instrumentation test or an appropriate in-memory database test before claiming persistence behavior is verified.


## Execution record — 29 December 2026, 03:42 Brisbane

- Rechecked repository metadata, active personal-events branch, authoritative master plan, PR #5 changed-file list and exact recent CI evidence. PR #5 remains open/draft and stacked on PR #2; no merge or release was attempted.
- Corrected prior run reporting using connected GitHub Actions evidence: Android CI push run #87 passed for implementation commit `afa8ef0bbec53b10dc81a882057e6e7a34a0b76c`; Android CI push run #88 passed for the documentation commit `d13e087ca304db0d789a21ddc21996bfb05af37b`. Both completed CSV validation, JVM unit tests, debug APK assembly and artifact upload.
- Inspected Room DAO and repository. The DAO exposes a Flow ordered by date, title and stable ID; the repository returns that Flow directly. Existing repository tests used an empty Flow and did not assert that UI subscribers receive subsequent DAO updates.
- Added a sixth repository test, `exposesLivePersonalEventUpdatesFromDao`, using a MutableStateFlow-backed recording DAO. It verifies that a subscriber sees the initial empty list and subsequently sees a published event list through the repository Flow. No production code, schema, calendar mapping or dependency changed.
- Test commit: `53142a882192c40ea0ca748149df4c9951d741ce` on `feature/personal-events`. This commit resets exact-head verification; no result is claimed until a new CI run completes.
- Supported calendar range remains BS 1975–2083. No new annual mappings, month lengths or holiday records were introduced.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. Room persistence across process restart, in-memory/Android database integration tests, emulator/physical-device QA and Events-screen localisation remain outstanding.
- Next: inspect exact-head CI for this test commit, then add a Room in-memory DAO test (or Android instrumentation test if the current build configuration supports it) to verify ordering, insertion, observation and deletion against the actual Room implementation.


## Execution record — 29 December 2026, 06:38 Brisbane

- Re-inspected repository metadata, all five open draft PRs, branches, current master plan and exact-head Android CI. PR #5 remains open/draft, stacked on PR #2, and has no submitted reviews. No issues were returned by the recent-issues query. Main remains unchanged.
- Android CI run #91 passed for implementation/test commit `53142a882192c40ea0ca748149df4c9951d741ce`; run #93 passed for exact PR #5 head `f7e4d3c4d9e482dc1df99b4c43704440c0f7104d`. Both completed calendar CSV validation, JVM unit tests, debug APK assembly and artifact upload. These are CI passes, not device QA.
- Code review found the prior live-flow test published an update before obtaining the second Flow value, so it did not prove that an already-active subscriber received an update. Strengthened `PersonalEventRepositoryTest.exposesLivePersonalEventUpdatesFromDao` to start collection undispatched before publishing and await the matching update from that same collector. This closes a test-quality gap without changing production behaviour or calendar data.
- Test commit: `5e2110ef941ff12951900b7994fcd06f0d87d00e` on `feature/personal-events`. A fresh exact-head CI run is required; earlier runs do not verify this new commit.
- The current PR #5 implementation includes Room database version 1, a date-indexed personal-events table, stable date/title/ID ordering, insert/delete DAO operations and timezone-independent epoch-day storage. Room in-memory integration tests, schema migration strategy, process-restart verification and device QA remain outstanding. The current Gradle configuration has JUnit only in local unit tests; no Room testing or Android instrumentation dependencies are configured.
- Supported BS range remains 1975–2083. No mappings, month lengths, holiday dates or provenance were changed.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. PRs #1–#5 remain draft and unmerged. No release was published.
- Next priority: run CI on the strengthened flow test, then add a genuine Room in-memory/instrumentation test using supported Android test dependencies and verify insertion, ordering, observation and deletion against SQLite. Follow with process-restart and emulator QA.

## 9. Execution update — 29 December 2026

**Active implementation:** PR #5, `feature/personal-events`, stacked on PR #2. PR #5 remains open and draft; its current head after this increment is `3b15eea4d474598342aea4e4b1bc7e5a5a91f745`. No changes were made to `main`.

### Room integration-test increment

Implemented:
- Added Room testing, AndroidX Test runner and AndroidX JUnit dependencies to `gradle/libs.versions.toml`.
- Configured `AndroidJUnitRunner` and Android instrumentation test dependencies in `app/build.gradle.kts`.
- Added `PersonalEventRoomIntegrationTest.kt` using a real file-backed SQLite database in the instrumentation environment.
- The integration test inserts events with earlier/later dates and equal-date titles, checks the DAO's chronological/title ordering, closes and reopens the database to verify persistence, then deletes an event and verifies the observed list.

CI:
- Updated `.github/workflows/android-ci.yml` to run `:app:connectedDebugAndroidTest` on an API 35 x86_64 emulator using `reactivecircus/android-emulator-runner@v2`.
- The new exact-head push and pull-request workflow lookups returned no runs at the time of this update. Treat instrumentation and full CI as **PENDING**, not passed.
- Previous exact-head PR #5 runs #95 (push) and #96 (pull_request) passed on `64a58808c9d3498563419121b737d22d84bdf72b`; they predate this test-infrastructure change and do not verify it.

Changed files:
- `gradle/libs.versions.toml`
- `app/build.gradle.kts`
- `.github/workflows/android-ci.yml`
- `app/src/androidTest/java/chronos/skyco/online/data/PersonalEventRoomIntegrationTest.kt`

Commits on `feature/personal-events`:
- `90b8711a8ba65b9aab43446ef97a537d984bdfd1` — Android test dependencies.
- `b50594d2600225fee4dd5770d6c7fc1d0a17b20a` — instrumentation runner/dependencies.
- `4338335fcef9833a7413c5ac6e1f4980d34042f4` — emulator CI step.
- `3b15eea4d474598342aea4e4b1bc7e5a5a91f745` — Room SQLite integration test.

### Current gates and next actions

- P1 Discovery: CONDITIONAL PASS.
- P2 Requirements: CONDITIONAL PASS.
- P3 Architecture: HOLD.
- P4 Implementation: HOLD pending CI and integration evidence.
- P5 Integration: HOLD.
- P6 Quality assurance: HOLD.
- P7 Polish: HOLD.
- P8 Release: HOLD.
- P9 Final verification: HOLD.

Next: confirm CI is triggered for the new head; fix any emulator/Gradle/test failures; inspect the instrumentation report; then add separate tests for repository-level restart/recovery and validate on a physical device or emulator. Do not merge PR #5 until focused tests, fresh broader verification, exact-final-commit CI, complete diff review, required approvals and all branch protection requirements pass.

Calendar policy unchanged: supported BS range remains 1975–2083; no mappings, month lengths or holiday dates were added.


## Execution update — 29 December 2026, 12:43 Brisbane

- Re-inspected repository metadata, branch list, all five open draft PRs, open issues, PR #5 metadata, its current head and the authoritative master plan. Repository is public and writable by the connected SkyCo-Online account. PR #5 remains open/draft, based on `feature/holiday-date-validation`, head `9ecdd7b254b31d6eb6a38efd5a2c11e85ba69ab3`; main remains unchanged. No open issues were returned.
- Inspected exact-head Android CI runs #105 (push) and #106 (pull_request) for PR #5 head. Both completed with failure at the new emulator step. Calendar CSV validation, JVM unit tests and debug APK assembly all passed; artifact upload was skipped because the emulator step failed.
- Retrieved and inspected the failed job logs. Root cause is infrastructure configuration, not an Android test assertion: the GitHub hosted Linux VM has no hardware CPU accelerator; the emulator action launches with `-accel off`, and the emulator explicitly exits with: `Software CPU emulation (-accel off) is not supported. A hardware CPU accelerator is required (or set ANDROID_I_WANT_MY_TCG=yes to force TCG software emulation).` The ADB device never appears and the action times out waiting for boot.
- Fixed the CI configuration by passing `ANDROID_I_WANT_MY_TCG: "yes"` to the emulator action step. This uses the emulator's explicitly documented TCG software fallback rather than incorrectly disabling acceleration without opting into TCG. No product code, calendar data, dependencies, signing credentials or production configuration changed.
- CI workflow commit: `d200fa2b8695f2a80c582270664cf534e0f2df34` on `feature/personal-events`. A new exact-head push/pull-request run is required; the workaround remains unverified until the emulator actually boots and the Room instrumentation test executes.
- Room integration test currently exercises actual file-backed SQLite insert/order/close/reopen/delete operations. Its successful execution is still pending. The current test does not yet prove a long-lived Flow collector receives invalidation after deletion; treat that as a future test-strengthening task, not a verified behavior.
- PR #5 remains draft and unmerged. The three merge verification passes are not satisfied: instrumentation is pending; fresh broad regression/build must be rerun on the corrected head; exact-head CI must pass. No merge attempted.
- Calendar policy unchanged: supported BS range remains 1975–2083; no mappings, month lengths, holiday dates or provenance were changed. P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. Device/physical QA remains outstanding.
- Next: inspect CI for `d200fa2`; if TCG boots, verify Room instrumentation and artifacts. If not, replace emulator-based gating with a reliable supported hosted runner or retain emulator QA as an explicitly blocked gate rather than masking it. Then strengthen invalidation observation and test app-level create/delete/restart flows.


## Execution update — 29 December 2026, 18:46 Brisbane

- Current public SkyCo information was checked: the FAQ describes Chronos as a browser-based calendar tool that runs locally; the public Status page last updated 20 December 2026 says the Chronos web route is published and explicitly distinguishes published status from continuous uptime monitoring. These public web statements do not establish Android release status.
- Rechecked the active `feature/personal-events` branch, the authoritative roadmap, the Android CI workflow, all six repository branches, and open issue/PR searches. The searches returned no open issues or PR results in this connector query; the known PR #5 remains the active draft from the prior repository record. No main-branch change was made.
- Verified the corrected emulator workflow on exact head `0e81cc1a0c8260b3497529fdf49b0b8aa52f5c82`: Android CI pull-request run #110 completed successfully. Job steps explicitly show calendar validation, JVM tests, debug APK assembly, emulator startup, `:app:connectedDebugAndroidTest`, and artifact upload all succeeded. The artifact `chronos-debug-apk` is present (18,300,700 bytes; SHA-256 `f32d72edc17a82df957c1532598e52d12c71b341ff44874b67938adc580b0095`). This verifies that head only; it does not verify later commits.
- Identified a remaining weakness in `PersonalEventRoomIntegrationTest`: after deletion it queried a fresh Flow subscription, which proved the database result but not invalidation delivery to an already-active observer.
- Strengthened the instrumentation test to start a collector undispatched before deletion, collect exactly two emissions, and assert the original snapshot followed by the deletion-updated snapshot. This specifically verifies Room Flow invalidation for an active subscriber after reopening the on-disk database.
- Test commit: `31a28b76b4069787a6ccbfedd29e22b820b0b67f` on `feature/personal-events`. The test change has not yet run in CI; exact-head focused, broader and pull-request verification are pending.
- Files changed in this implementation: `app/src/androidTest/java/chronos/skyco/online/data/PersonalEventRoomIntegrationTest.kt`. No production code, database schema, calendar mappings, month lengths or holiday records changed.
- The prior CI #109/#110 success is evidence for `0e81cc1` only. The new test commit resets verification. P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. PR #5 remains draft and unmerged; no merge was considered because the latest code has no verification and full PR/review/branch-protection checks are outstanding.
- Calendar support remains BS 1975–2083. No unsupported annual data or inferred observances were added.
- Next: verify CI on `31a28b7` and the subsequent roadmap commit; inspect instrumentation reports; if green, extend coverage to repository/Compose create-delete-restart flows and then address Events-screen localization. Physical-device QA, bookmarks, backup/restore, recurrence/reminders, widgets, accessibility/performance and signed release acceptance remain outstanding.


## Execution update — 29 December 2026, 21:41 Brisbane

- Rechecked the current public SkyCo status page. It was last updated 20 December 2026 and describes Chronos as a published browser route; it explicitly says published status is not continuous uptime monitoring. This is not Android release evidence.
- Re-read this master plan and inspected the active personal-events PR, its diff, current Android CI workflow, branch/PR state and the latest exact-commit workflow runs.
- The previous execution's report overstated the result: CI runs #111/#112 for the Room Flow test did not pass. Both completed with failure. The emulator itself booted successfully; the failure occurred at `:app:compileDebugAndroidTestKotlin`.
- Inspected the failed job log. Kotlin reported unresolved reference `first` at both Flow read sites in `PersonalEventRoomIntegrationTest.kt`, followed by cascading unresolved `it` and `id` errors. Root cause: the test called the Flow terminal operator `first()` without importing `kotlinx.coroutines.flow.first`. This was a test-source compilation defect, not an emulator-startup or Room runtime failure.
- Fixed the instrumentation test in commit `7bb2699a6c1d5a2cdb33a15b931a1394e71699ad` on `feature/personal-events`. Added the missing Flow import and made the live-invalidation assertion deterministic: the test now waits (with a 10-second timeout) for the already-subscribed collector's initial snapshot before deleting, then waits for the deletion emission. The collector is cancelled and joined in a `finally` block.
- Changed file: `app/src/androidTest/java/chronos/skyco/online/data/PersonalEventRoomIntegrationTest.kt`. No production code, database schema, dependencies, calendar mappings, month lengths, holidays, signing material or production settings changed.
- CI runs #111/#112 are failed evidence for the preceding test commit, not a pass. Fresh focused, broader and exact-head CI verification for `7bb2699` is required and has not yet been observed. Do not claim the Room instrumentation test passes until the new workflow executes it successfully.
- PR #5 remains open and draft; no merge was attempted. P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. The merge gates are not met.
- Calendar safeguard unchanged: supported BS range remains 1975–2083. No unsupported annual rows or inferred festival/holiday dates were added.
- Next: verify fresh push and pull-request CI for `7bb2699`; inspect the emulator instrumentation report. If it passes, add separate repository/Compose journey coverage. Physical-device QA and the remaining product requirements (Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed release acceptance) remain open.


## Execution update — 30 December 2026, 00:43 Brisbane

- Rechecked current public SkyCo information. The status page remains last updated 20 December 2026 and says Chronos is a published browser route, not a continuous uptime check; it does not establish Android release status.
- Inspected the current feature/personal-events master plan, six branch names, open-issue search, latest test source and exact-head GitHub Actions runs. The repository search returned no open issue results; branch inventory includes the five feature branches and main.
- Corrected the previous execution record: CI runs #115 (push) and #117 (pull request) both failed on commit 7bb2699. Calendar validation, JVM tests, APK assembly and emulator boot succeeded; the Room instrumentation test failed at Kotlin compilation.
- Retrieved the actual job log. In addition to the missing kotlinx.coroutines.flow.first import, it reported unresolved launch and a suspension call outside a coroutine body. The previous fix was therefore incomplete.
- Corrected PersonalEventRoomIntegrationTest.kt in commit 5d52c4d175b08cf7a6bc884501de77bb1a43f90d: added explicit imports for flow.first, launch, and cancelAndJoin; retained deterministic initial/deletion emission synchronization; simplified the collector to complete the initial and deletion deferred values exactly once; and uses cancelAndJoin() in cleanup.
- The latest commit is on feature/personal-events. No production code, schema, dependencies, calendar rows, month lengths, holidays, signing material or production settings changed.
- Focused test compilation, emulator execution, broader build and exact-head CI for 5d52c4d are not yet verified. Prior runs #115/#117 are failed evidence and cannot be reused.
- PR #5 remains open/draft; no merge. P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. No merge gate is satisfied for the corrected head.
- Calendar boundary remains BS 1975–2083. No unsupported mappings or inferred observances were added.
- Next: inspect fresh CI for 5d52c4d; if the instrumentation test compiles and passes, inspect its XML/report artifact and proceed to repository/Compose create-delete-restart coverage. Physical-device QA, Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.

## Execution update — 30 December 2026, 03:45 Brisbane

- Rechecked the public SkyCo status page. It was crawled this week and still says the Chronos web route is published; the page itself was last updated 20 December 2026 and explicitly says published status is not continuous uptime monitoring. It does not establish Android release status.
- Inspected the active feature/personal-events branch, current PR #5 metadata and full changed-file list, repository branch inventory, current master plan, latest ten Android CI runs, and the Room instrumentation test source.
- Confirmed the latest feature branch head is `5dda5d846d389940169f587cdcd150fe44226526`. PR #5 remains open and draft, based on `feature/holiday-date-validation`; no review submissions are present. The branch remains separate from main (`c2f84275a6ed4758588310043b587474985c96f3`). No merge or main-branch change was made.
- Corrected the previous execution report with current CI evidence: runs #119 (push) and #120 (pull request) both passed on implementation commit `5d52c4d175b08cf7a6bc884501de77bb1a43f90d`. Run #122 (pull request) passed on the latest head `5dda5d846d389940169f587cdcd150fe44226526`; its job steps show calendar validation, JVM unit tests, debug APK assembly, Android emulator startup, `:app:connectedDebugAndroidTest`, and APK artifact upload all succeeded.
- Run #121 (push) on the same documentation head failed while run #122 (pull request) succeeded. Preserve this discrepancy in the run history; do not describe all triggers as green. The successful exact-head PR workflow provides the required GitHub CI evidence for the current PR head, but an independent push-trigger success is not established.
- Reviewed the complete PR #5 changed-file list and the 101-line Room integration test. The test exercises real file-backed Room/SQLite, ordering, close/reopen persistence, and an already-subscribed Flow collector receiving the deletion emission. The existing repository unit tests already cover title trimming, blank/overlong title rejection, max-length acceptance, stable-ID deletion delegation, and live Flow updates. Avoid duplicating those tests.
- No new production-code edit was justified in this cycle: the just-corrected Room test is now verified by successful exact-head emulator CI, and repository validation coverage already exists. Do not add speculative test code merely to create a commit. Next implementation increment should be a distinct Compose-level personal-event create/delete journey test after inspecting the actual Events UI and its semantics, with focused assertions and no calendar-data changes.
- Master-plan status is updated by this execution record. No calendar data, month lengths, holiday dates, dependencies, signing material or production settings changed. Supported BS range remains 1975–2083.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. PR #5 remains draft and unmerged. Merge verification is not complete: although the current exact-head PR CI passed, an independent focused Compose journey test, a fresh broader regression pass after that implementation, branch dependency/review checks, and required review acceptance remain outstanding.
- Next: inspect Events/Personal Events Compose UI and test infrastructure; implement a focused UI-level add/delete test; run focused tests, a fresh broad build/regression pass, and exact-head GitHub CI. Physical-device QA, Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed release acceptance remain outstanding.
- Follow-up log inspection of failed push run #121 found a hosted-emulator/ADB failure after the emulator reported boot complete: `adb shell settings put global window_animation_scale 0.0` returned `Broken pipe (32)` and the action exited with code 224. This was not a Room assertion failure. PR run #122 on the same SHA completed the instrumentation step successfully. Treat this as an intermittent emulator infrastructure failure; retain the passing exact-head PR run and monitor repeatability rather than weakening or skipping instrumentation.


## Execution update — 30 December 2026, 06:45 Brisbane

- Checked current public SkyCo information. The status page states Chronos is a published browser route, not continuous uptime monitoring, and was last updated 20 December 2026. The public changelog lists the 19–20 December 2026 hub/showroom improvements. These pages do not establish Android release readiness.
- Re-inspected the current authoritative master plan, active feature branch, personal-event parser, parser tests, Room instrumentation test, Gradle test configuration, PR #5 review submissions, and latest exact-head GitHub Actions run.
- Verified Android CI run #126 completed successfully for commit `7c0bae4dcb309f788c321f84501d569c1d22575b`. All nine substantive steps passed: calendar CSV validation, JVM tests, debug APK assembly, Android emulator startup, `:app:connectedDebugAndroidTest`, and debug APK upload (plus setup steps). This is evidence for that exact commit only.
- Confirmed `PersonalEventDateParserTest.kt` already exists on the active feature branch and has eight focused tests covering canonical ISO parsing, whitespace trimming, malformed input, impossible Gregorian dates, BS conversion through the bundled engine, unavailable engine handling, out-of-range BS years, and invalid BS day values. A proposed additional parser test would duplicate existing coverage, so no duplicate test or unnecessary code change was made.
- Inspected the Events implementation in `ChronosApp.kt`: personal-date creation, live list rendering, and delete confirmation are currently embedded in the main app composable. Compose UI test dependencies and stable test semantics are not currently configured in `app/build.gradle.kts`. The next meaningful increment is to introduce targeted stable semantics and Compose test infrastructure only after confirming the project's Compose BOM-compatible test artifact and existing test conventions; avoid broad UI refactoring.
- PR #5 remains open and draft; no review submissions were returned. No merge or main-branch modification was performed. A separate test branch was created for inspection but no commit or PR was created because the relevant parser tests already exist.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. Device QA, Compose-level create/delete/restart verification, Events localisation, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.
- Calendar safeguard unchanged: supported BS range remains 1975–2083. No mappings, month lengths, festivals or holiday records were added or altered.
- Next: add Compose-level personal-event journey coverage with stable semantics and compatible test dependencies, then run focused tests, broader regression/build and exact-head GitHub CI. Physical-device QA remains required.


## Execution update — 30 December 2026, 09:43 Brisbane

- Fresh public lookup: SkyCo's status page still lists Chronos as a published browser route and explicitly says this is not continuous uptime monitoring; the page states it was last updated 20 December 2026. This is web-product status only and does not prove Android release readiness.
- Connected GitHub inspection confirmed seven branches, five open draft PRs (#1–#5), no open non-PR issues in the recent-issues result, and PR #5 head 51767a76ca5837fec0c8c9cf31117ad72461acaa on feature/personal-events. PR #5 remains stacked on feature/holiday-date-validation and draft. No reviews or merges were performed.- Verified GitHub Actions run #128 (pull_request) and #127 (push) both completed successfully for exact commit 51767a76ca5837fec0c8c9cf31117ad72461acaa. The successful run evidence applies to that commit, not to subsequent commits in this execution.
- Created feature branch test/personal-event-compose from the current personal-events head. Added Compose UI instrumentation test dependencies using the existing Compose BOM (androidx.compose.ui:ui-test-junit4 and androidx.compose.ui:ui-test-manifest) through version-catalog aliases; no independent Compose version was pinned. Changed gradle/libs.versions.toml and app/build.gradle.kts.- This is test-infrastructure enablement only. No Compose user-journey test has been authored yet because the Events composable source path and stable semantics still need to be inspected. Previous fetch attempts against guessed source paths returned 404; do not infer UI test tags or claim UI coverage. The next step is to locate the actual Events source file, add stable semantics at the real controls, then write the first Compose test.
- The dependency/configuration changes have not yet been built or tested. Exact-head CI is required; do not mark Compose testing infrastructure verified until dependency resolution and emulator instrumentation pass.
- Calendar policy unchanged: supported BS range remains 1975–2083. No calendar mappings, month lengths, festival dates or holiday records changed.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. PR #5 remains open/draft and unmerged. This branch is separate from main; no main-branch change, release, signing change, production setting or destructive operation occurred.
- Next: locate the actual Events/Personal Events composable source, add semantic identifiers to the create/delete controls, implement a focused Compose create/delete/cancel test, then run focused instrumentation, broader regression/build, and exact-head GitHub CI. Device QA, Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.


- Follow-up after opening draft PR #6: PR #6 (https://github.com/SkyCo-Online/Chronos/pull/6) is open as draft from test/personal-event-compose into feature/personal-events. Its initial head was bd077e009b608adfab6d0ca2a0684246b6c54881. GitHub returned no workflow runs for that head at the time checked; dependency resolution, compilation, and emulator instrumentation remain pending. PR #6 is test-infrastructure preparation only and is not merge-ready.


## Execution update — 30 December 2026, 12:42 Brisbane

- Rechecked current public SkyCo pages. The status page still lists Chronos as a published browser route and explicitly says published status is not continuous uptime monitoring; its stated last update is 20 December 2026. The FAQ describes Chronos as a browser-based tool whose calculations run locally. These are web-product facts, not Android release evidence.
- Re-read the authoritative master plan and inspected the actual ChronosApp.kt, personal-event repository, Gradle configuration, PR #5 changed-file inventory, PR #6 changed-file inventory, and workflow runs for PR #6's initial head. PR #6's initial head had no returned push or pull-request workflow runs at inspection time.
- Confirmed PR #6 is test-infrastructure preparation only. The Compose BOM-aligned UI test dependencies are already present in gradle/libs.versions.toml and app/build.gradle.kts; no independent Compose version is pinned.
- Located the actual Events screen in app/src/main/java/chronos/skyco/online/ui/ChronosApp.kt. Added stable Compose test tags to the Events navigation item, personal-event title/date fields, save action, delete action, and delete confirmation/cancellation actions.
- Added app/src/androidTest/java/chronos/skyco/online/ui/PersonalEventComposeTest.kt. The test drives the real app composable, creates a uniquely named AD personal date, waits for it to appear, cancels a deletion and verifies it remains, then confirms deletion and waits for it to disappear. It uses the existing Compose UI test dependency and does not add a new library.
- Implementation commits on test/personal-event-compose: a90f7e23ed8449f0ce92ce6217d6e28edd4205d8 (stable semantics), 8a1163e4e0b57d99f560735476bcb534f6c86262 (Compose journey test), and 6cb8141338fbbe7615e95d9f6e5c9dcbffed452a (same-package test import correction).
- No local Gradle execution or Android emulator is available through the connected GitHub workflow actions used in this run. Therefore the new test has not yet been compiled or executed. Focused instrumentation, broader regression/build, and exact-final-head CI remain pending; do not describe the test as passing.
- PR #6 remains the draft vehicle for this work, based on feature/personal-events. Its head has advanced and must receive fresh workflow runs. PR #5 remains open/draft. No PR was merged, no main-branch change was made, and no signing/release/production setting was touched.
- P1/P2 remain CONDITIONAL PASS; P3–P9 remain HOLD. Compose UI journey coverage is now implemented but UNVERIFIED. Physical-device QA, application restart persistence, Events localisation, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.
- Calendar safeguards unchanged: supported BS range remains 1975–2083. No calendar mappings, month lengths, festivals or holiday dates were changed or inferred.
- Next: run exact-head CI for the updated PR #6 branch; fix any Kotlin/Compose test compilation or runtime issues; inspect instrumentation results. Then add application-restart persistence coverage and proceed to Events localisation and remaining product requirements.


## Scheduled execution 11 — 30 December 2026

**Evidence refresh:** The current public SkyCo status page was checked on 30 December 2026. It still labels Chronos a published browser route and explicitly says published status is not continuous uptime monitoring. This is web-product status only; it does not establish Android release readiness.

**GitHub verification:** The latest previously reported Compose implementation commit is `506094d29b8a6ef34b13dcd73bc78efc68ad374c`. GitHub's commit-specific workflow lookup returned no push or pull-request workflow runs for that SHA. PR #6 has no submitted reviews. The current PR head could not be independently established with the available connected read actions during this execution; therefore no claim is made that the latest Compose test compiled or ran.

**Current gate:** P4 implementation remains CONDITIONAL PASS; P5 integration and P6 quality assurance remain HOLD. The Compose create/cancel/delete journey is implemented in the prior recorded change but remains COMPLETE — UNVERIFIED until exact-head CI and emulator evidence are available.

**Next action:** Establish PR #6's current head and changed-file list, inspect the Compose test source and workflow runs for that exact SHA, then fix any compile/runtime failures. Do not merge while focused tests, fresh regression verification, exact-head CI, and required review gates are incomplete.

**No application source or calendar dataset was changed in this execution.** The BS support boundary remains 1975–2083; no new mappings or holiday claims were added.


## Scheduled execution 11 follow-up — 30 December 2026, 18:41 Brisbane

- Fresh public check: the SkyCo status page was crawled on 30 December 2026 and still lists Chronos as a published browser route; it explicitly says this is not continuous uptime monitoring. The page's own last-updated date remains 20 December 2026. This is not Android release evidence.
- Connected GitHub verification established the exact PR #6 head as `8dbf202636c6f0d6108843f5092645ada697e836`, base `feature/personal-events` at `51767a76ca5837fec0c8c9cf31117ad72461acaa`. PR #6 remains open and draft, mergeable according to metadata, with no requested reviewers and no submitted reviews. The PR's existing description is stale: its diff already contains the Compose journey test and stable semantics; the body still says those are not included. Corrected the PR description during this execution.
- The exact-head workflow lookup returned no push-event or pull_request-event workflow runs for `8dbf202636c6f0d6108843f5092645ada697e836`. Therefore the Compose test remains COMPLETE — UNVERIFIED; no focused instrumentation, broader regression, or exact-head CI success is claimed. The lack of runs is an evidence/trigger gap, not a test failure.
- The PR diff confirms the UI test currently drives `ChronosApp(engine = null)`, creates a unique Gregorian personal date, cancels deletion and confirms deletion. It does not yet cover application restart. The test and stable tags are already in PR #6; avoid recreating them. Next determine why CI did not trigger for this branch/PR and obtain an actual emulator result before adding more coverage.
- Repository default branch is `main`; PR #6 is stacked on `feature/personal-events`. Eight branches were returned. Open PRs #1–#6 are all drafts; no non-PR issue was surfaced by the open-PR search. PR #5 remains open/draft. No merge or main-branch change occurred.
- P1/P2 remain CONDITIONAL PASS; P3–P5 and P7–P9 remain HOLD; P6 remains HOLD pending UI instrumentation. Calendar boundary remains BS 1975–2083, unchanged; no calendar data was altered.
- Next: establish why no Actions run was created for the exact PR #6 head, run focused Compose instrumentation plus broader build/regression, then add restart persistence coverage. Physical-device QA, localization completion, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and release acceptance remain outstanding.


## Scheduled execution 11 — 30 December 2026, 21:38 Brisbane

- Fresh public lookup on 30 December 2026 confirms SkyCo's homepage still lists Chronos among its live browser products. This is web-product availability only, not Android release evidence.
- Re-read the authoritative master plan and the actual PersonalEventComposeTest.kt from test/personal-event-compose. The prior test waited for deletion, then called onFirst() on an empty onAllNodes(...) collection before asserting nonexistence. That is an unsafe assertion pattern because the collection may contain no first node.
- Corrected the test to use onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() for the asynchronous disappearance condition, then onNodeWithText(title).assertDoesNotExist() for the final absence assertion. The cancellation path uses onNodeWithText(title).assertExists(). This keeps the test's intent explicit and avoids selecting the first item from an empty collection.
- Commits on test/personal-event-compose: f2ede70210cc0a4b3e0d7b6b0049003b464aed5e (initial direct-node assertion correction) and 003368ce3d5b9bce4f17e94ec9e8f231fd078f70 (final stable collection wait plus direct absence assertion). The second commit is the final test-file revision for this execution.
- Exact commit workflow lookups for 003368ce3d5b9bce4f17e94ec9e8f231fd078f70 returned no push-event or pull_request-event runs. No local Android SDK/Gradle execution channel was available in this connected run. Therefore the Compose instrumentation test remains COMPLETE — UNVERIFIED; compilation, emulator execution and broader regression are not claimed.
- PR #6 remains the draft vehicle on test/personal-event-compose; no merge, main-branch modification, release/signing change, or calendar data change was made. The prior recorded PR state was open/draft; fresh PR metadata/review state could not be retrieved through the available GitHub actions in this execution.
- P1/P2 remain CONDITIONAL PASS; P3–P5 and P7–P9 remain HOLD; P6 remains HOLD pending actual Compose instrumentation. Supported BS range remains 1975–2083.
- Next: diagnose why GitHub Actions is not creating push/PR runs for the branch, obtain exact-head focused Compose instrumentation and broad regression evidence, then add restart-persistence coverage. Physical-device QA, full Events localisation, bookmarks, recurrence/reminders, backup/restore, four widgets, accessibility/performance and signed-release acceptance remain outstanding.



## Scheduled execution — 31 December 2026, 00:43 Brisbane

- Fresh public lookup: SkyCo's status page was checked on 31 December 2026. It continues to list Chronos as a published browser route and explicitly says this is not continuous uptime monitoring; its stated last update remains 20 December 2026. This is web-product status only, not Android release evidence.
- Connected GitHub inspection re-established the repository branch inventory and PR #6. PR #6 is open and draft, from `test/personal-event-compose` into `feature/personal-events`. The branch tip before this execution was `221011816d7659736b73d0ea1b948ebd184c03d2`. The Compose UI journey remains unverified.
- Root cause of missing CI runs was found in `.github/workflows/android-ci.yml`: the push branch allow-list omitted `test/personal-event-compose`, and the pull_request base-branch allow-list omitted `feature/personal-events`, the target branch of PR #6. Therefore neither event was eligible to trigger Android CI for this stacked PR.
- Updated `.github/workflows/android-ci.yml` on `test/personal-event-compose` to include the test branch in push triggers and `feature/personal-events` in pull_request target-branch triggers. Commit: `c4662a8557359f2902f581aec1c7abfed4b2eeff`. This is a CI trigger correction; it does not change app code or calendar data.
- The push-trigger correction is present in the newly committed workflow and should allow a push run for the workflow update. The pull_request filter correction is in the PR head; GitHub evaluates pull_request workflow triggers from the base branch, so PR #6 may still need the base branch's workflow updated before that event can fire. Do not claim a PR workflow pass from the head-only edit. Check exact-head push CI and, if needed, deliver the base-branch trigger correction as a separate stacked PR or other repository-approved change.
- No workflow run result was available at the moment of this commit. Compose test compilation and emulator execution remain COMPLETE — UNVERIFIED. Focused instrumentation, broad regression, and exact-final-head CI must pass before merge consideration.
- P1/P2 remain CONDITIONAL PASS; P3–P5 and P7–P9 remain HOLD; P6 remains HOLD. PR #6 remains draft. No merge, main-branch modification, signing/release change, or production setting change occurred.
- Calendar boundary remains BS 1975–2083. No mappings, month lengths, festivals, or holiday records were changed or inferred.
- Next: inspect the workflow run for `c4662a8557359f2902f581aec1c7abfed4b2eeff`, diagnose any test compilation/emulator failures from job logs, then obtain a successful exact-head regression run. Physical-device QA, application-restart persistence, Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance, and signed-release acceptance remain outstanding.


## Scheduled execution — 31 December 2026, 03:40 Brisbane

- Fresh public lookup: SkyCo's status page was checked on 31 December 2026. It continues to list Chronos as a published browser route and explicitly says published status is not continuous uptime monitoring; the page's stated last update is 20 December 2026. This is browser-product status only, not Android release evidence.
- Re-inspected PR #6 and the authoritative master plan through the connected GitHub account. PR #6 remains open and draft, base `feature/personal-events`, head `test/personal-event-compose`, mergeable according to GitHub metadata. The PR head at inspection was `e3f5322dd904c16d1af945ec4a3f5c50b8583c19`; no submitted reviews were present in the returned PR metadata.
- Retrieved workflow runs and decoded job logs for Android CI #129 (push), #130 (pull_request), and #131 (push). All three failed in `:app:mergeDebugAndroidTestAssets`; calendar validation, JVM unit tests, and debug APK assembly passed. The failure is not emulator instability and not a Compose test assertion: Gradle could not resolve `androidx.compose.ui:ui-test-junit4:` because the Android instrumentation dependency configuration did not receive a Compose BOM constraint.
- Root cause: the Compose BOM was declared only on `implementation`, while `androidx.compose.ui:ui-test-junit4` is declared on `androidTestImplementation`. The instrumentation runtime classpath therefore had no version for the Compose UI test artifact. The catalog alias intentionally has no independent version because it is BOM-managed.
- Corrected `app/build.gradle.kts` by adding `androidTestImplementation(platform(libs.androidx.compose.bom))` before the Compose UI test dependency. Commit: `8697011048ba5e96987b2ad7992bb450c0af7e56` on `test/personal-event-compose`. This keeps Compose versions centrally aligned and avoids pinning a separate UI-test version.
- A fresh workflow result for the fix commit is not yet available in this execution. The corrected dependency resolution, Compose test compilation, emulator execution, and broad regression therefore remain UNVERIFIED. Inspect exact-head push and pull_request runs for `8697011048ba5e96987b2ad7992bb450c0af7e56` on the next check. If GitHub does not trigger the PR event because the base branch lacks the workflow filter, the push event is still expected to exercise the branch's workflow; do not claim a PR check pass without an actual run.
- The previous run logs show the new Compose test was not compiled or executed: failure occurred earlier while resolving `debugAndroidTestRuntimeClasspath`. Existing unit tests and debug APK assembly did pass on the failing runs. This distinction is recorded to avoid treating the test as failed when it had not started.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P5 and P6 remain HOLD pending exact-head integration/instrumentation; P3, P7, P8 and P9 remain HOLD. PR #6 remains draft. No merge, main-branch change, release/signing change, or production setting change occurred.
- Calendar safeguard unchanged: supported BS range remains 1975–2083. No mappings, month lengths, festivals or holiday records were changed or inferred.
- Next: inspect exact-head CI for `8697011048ba5e96987b2ad7992bb450c0af7e56`; confirm dependency resolution, compile and execute `PersonalEventComposeTest`; address any real runtime/test defects; then run fresh broader regression/build and update PR #6 with evidence. Physical-device QA, restart-persistence coverage, Events localisation, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and release acceptance remain outstanding.


## Scheduled execution — 31 December 2026, 06:39 Brisbane

- Fresh public lookup: SkyCo status page checked 31 December 2026; Chronos remains a published browser route, explicitly not continuous uptime monitoring. Its stated last update is 20 December 2026. This is not Android release evidence.
- Connected GitHub workflow records for Gradle/BOM fix commit 8697011048ba5e96987b2ad7992bb450c0af7e56 show push run #133 and pull_request run #134 both completed with failure. Calendar validation, JVM unit tests, debug APK assembly and emulator startup/setup completed; failure occurred in :app:compileDebugAndroidTestKotlin.
- Retrieved job #133 logs. Exact compiler errors in PersonalEventComposeTest.kt: unresolved imports androidx.compose.ui.test.assertDoesNotExist, assertExists, and waitUntil. These are Compose test interaction/rule member APIs in the configured library version, not top-level imports. The earlier BOM correction succeeded: dependency resolution and Android-test compilation reached Kotlin source compilation. The emulator itself booted; no test method executed because test source compilation failed.
- Corrected app/src/androidTest/java/chronos/skyco/online/ui/PersonalEventComposeTest.kt by removing the three invalid top-level imports while retaining calls through composeRule and node interactions. Commit: 19cff582c8f5546cc43bd81c19e1d00dd0820749 on test/personal-event-compose.
- Compose test compilation, actual instrumentation execution, and broader regression are still UNVERIFIED for the corrected commit. No workflow run for the new head has yet been observed. This change resets verification; do not use runs #133/#134 as evidence for the corrected head.
- PR #6 remains the draft vehicle; no merge or main-branch change occurred. No release, signing, production setting or destructive repository operation occurred. No local Gradle/Android execution was available outside GitHub Actions.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P5/P6 and P3/P7/P8/P9 remain HOLD. Calendar support remains BS 1975–2083; no mappings, month lengths, festivals or holidays changed.
- Next: obtain exact-head push and PR CI for 19cff582c8f5546cc43bd81c19e1d00dd0820749; inspect Kotlin compilation and emulator test results. Then add process-restart persistence coverage only after the current create/cancel/delete journey passes. Physical-device QA, full Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.


## Scheduled execution — 31 December 2026, 09:43 Brisbane

- Fresh public lookup: SkyCo's current status page was checked on 31 December 2026. It continues to list Chronos as a published browser route, but explicitly says this is not continuous uptime monitoring; the page's stated last update is 20 December 2026. This does not establish Android readiness.
- Connected GitHub inspection: repository `SkyCo-Online/Chronos`, default branch `main`; PR #6 remains open, draft and mergeable according to GitHub metadata, from `test/personal-event-compose` into `feature/personal-events`. The PR head at inspection was `ef440f254a98847fdefebaf9cf9974265118aa2e`. Open draft PRs #1–#6 remain present; no merge or review was performed.
- Retrieved Android CI run #137 (push) for commit `19cff582c8f5546cc43bd81c19e1d00dd0820749`. Calendar validation, JVM unit tests, debug APK assembly, emulator boot, Android-test Kotlin compilation and test APK packaging all succeeded. The run failed only in `:app:connectedDebugAndroidTest` after the instrumentation suite started. This is the first evidence that the Compose test source compiles and the emulator test runner launches; it is not a passing test result.
- The workflow job log ended with a generic “There were failing tests” message and a path to `app/build/reports/androidTests/connected/debug/index.html`. The workflow did not upload test reports when instrumentation failed, and the run returned no artifacts. Therefore the specific failing test/assertion or runtime exception cannot be established from the retained logs. Do not infer that the newly added Compose journey itself was the failing test; the task name also runs the existing Room instrumentation suite.
- Implemented a CI diagnostics improvement in `.github/workflows/android-ci.yml`: always upload the connected Android instrumentation HTML/XML reports as `chronos-android-test-reports`, even when tests fail; keep the debug APK upload on successful jobs. This preserves failure evidence for the next run and avoids another blind failure. Commit: `be222c2f0a582c12181591c6f093c5afbd085f26` on `test/personal-event-compose`.
- The workflow change is not yet verified by a new CI run. The report artifact path is based on the exact report location emitted by Gradle in run #137; artifact upload and the resulting report content must be confirmed on a fresh run. No application source or calendar data changed in this increment.
- PR #6 remains draft. No merge, main-branch change, signing/release change, production setting change or destructive operation occurred. Exact-head focused instrumentation, broader regression, and final-head CI remain incomplete; all merge gates remain closed.
- P1/P2 remain CONDITIONAL PASS; P3–P5 and P7–P9 remain HOLD; P6 remains HOLD. The Compose test is COMPLETE — UNVERIFIED: Kotlin compilation succeeded in run #137, but instrumentation failed and its detailed report was not retained.
- Calendar boundary remains BS 1975–2083. No mappings, month lengths, festival dates or holiday records were changed or inferred.
- Next: run CI on `be222c2f0a582c12181591c6f093c5afbd085f26`, download and inspect the new `chronos-android-test-reports` artifact if instrumentation fails, identify the exact failing test and repair it. Then repeat focused instrumentation and a fresh broader regression on the exact final PR head. Physical-device QA, restart-persistence coverage, complete Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.


## Scheduled execution — 31 December 2026, 12:36 Brisbane

- Fresh public lookup: SkyCo homepage checked 31 December 2026; it lists Chronos among three published browser tools. This confirms public web-product listing only, not Android release readiness.
- Connected GitHub inspection of Android CI run #141 for exact commit be222c2f0a582c12181591c6f093c5afbd085f26: workflow completed successfully. All steps passed, including calendar validation, JVM unit tests, debug APK assembly, Room instrumentation step, instrumentation-report upload, and debug APK upload.
- Downloaded and inspected the retained instrumentation report artifact. Important qualification: TEST-test(AVD).xml reports tests=0, failures=0, errors=0, skipped=0; Gradle HTML summary likewise reports zero tests. Exit code is 0. Therefore the CI job succeeded, but this artifact does NOT prove any Android instrumentation test was discovered or executed. The previous assumption that CI #141 verified the Compose create/cancel/delete journey would be incorrect. Treat instrumentation as BLOCKED / NOT VERIFIED until test discovery is fixed and the report shows the expected test count.
- Artifact evidence: run #141 artifact chronos-android-test-reports (artifact ID 18288517054); debug APK artifact chronos-debug-apk (artifact ID 18289560132). Both are unexpired at inspection. The instrumentation report's zero-test result is the key finding.
- Current run #141 job status is completed/success for commit be222c2f0a582c12181591c6f093c5afbd085f26 on test/personal-event-compose. This is exact-head CI success for workflow execution, but not focused instrumentation success because zero tests were reported. It is not sufficient for merge.
- No application code or calendar data changed in this execution. No merge, main-branch modification, release/signing change, or destructive repository operation occurred. The master plan is updated to record evidence and the zero-test blocker.
- P1/P2 remain CONDITIONAL PASS; P3–P5 and P7–P9 remain HOLD; P6 remains HOLD. Supported BS range remains 1975–2083.
- Next highest priority: inspect Android test source-set paths, class/method annotations, test runner configuration and Gradle task filters to determine why the connected test task reports zero tests. Fix discovery, then require the XML report to show the expected tests and a successful execution before broader regression or merge consideration. Physical-device QA, restart-persistence coverage, complete Events localisation, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.

## Scheduled execution — 31 December 2026, 15:36 Brisbane

- Fresh public lookup: SkyCo's current Status page was checked on 31 December 2026. It continues to list Chronos as a published browser route and explicitly says this is not continuous uptime monitoring; the page's last-updated date is 20 December 2026. This is browser-product status only, not Android release evidence.
- Re-inspected the authoritative roadmap, PR #6, its exact head, test source, Gradle configuration, workflow definition, current open PRs, reviews and exact-commit CI. PR #6 remains open/draft/mergeable, head `8a0f751cc0da49e98c97450d00444bf763d3aee9`, base `feature/personal-events` at `51767a76ca5837fec0c8c9cf31117ad72461acaa`; no submitted reviews were returned. Open draft PRs #1–#6 remain unmerged.
- Retrieved Android CI run #145 for exact PR #6 head `8a0f751cc0da49e98c97450d00444bf763d3aee9`. Calendar validation, JVM tests, debug APK assembly, emulator startup and Kotlin instrumentation compilation succeeded. Room instrumentation passed. The Compose journey test failed. The retained XML report shows 2 tests total, 1 failure, 0 errors, 0 skipped; this corrects the earlier zero-test result from run #141. Artifact `chronos-android-test-reports`, ID `18298144655`, SHA-256 `dc79158cd0d38345df4f731890fc1e2682ecfae0b691f0bffac3312718e72392`.
- Exact failure: `PersonalEventComposeTest.createEvent_cancelDeletion_thenConfirmDeletion` failed at line 32 because no node with test tag `delete-personal-event` existed. The test's previous wait condition only waited for the title text, which was already present in the title input field and therefore did not prove that a persisted event row had rendered.
- Corrected the test to wait for the actual delete-action semantics node before interacting with the saved row. It now uses the presence/absence of `delete-personal-event` as the row-rendered/deleted signal, verifies the action remains after deletion cancellation, and verifies the action disappears after confirmed deletion. Changed file: `app/src/androidTest/java/chronos/skyco/online/ui/PersonalEventComposeTest.kt`. Commit: `64c6037e6609f4b6a4c1a1f2bb0e9f60242d9229` on `test/personal-event-compose`.
- The new commit has not yet been verified by CI. Run #145 is evidence for the prior head only and must not be reused. Focused instrumentation, broader regression/build and exact-final-head CI remain pending.
- No application production code, Room schema, dependencies, calendar data, signing credentials, release settings or main branch were changed. Supported BS range remains 1975–2083. No mapping or holiday data was inferred.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P3/P5/P6/P7/P8/P9 remain HOLD pending test success and integration/device evidence. PR #6 remains draft and unmerged. No merge attempted.
- Next: run CI on `64c6037e6609f4b6a4c1a1f2bb0e9f60242d9229`, inspect the new XML report and fix any remaining UI behavior/test synchronization defect. Only after a non-zero successful focused test and a fresh broader regression should merge gates be reconsidered. Physical-device QA, app-restart persistence, complete Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.

## Scheduled execution — 31 December 2026, 15:36 Brisbane (continued)

- Follow-up inspection of Android CI #145's retained XML and HTML reports resolved the exact failure. Two instrumentation tests were discovered: the Room integration test passed; `PersonalEventComposeTest.createEvent_cancelDeletion_thenConfirmDeletion` failed because the delete-row tag did not exist at the first delete click (test line 32). The initial wait for the event title was not a reliable persisted-row signal.
- Root cause found in the actual UI/test setup: `ChronosApp(engine = null)` starts the personal-event form in BS mode. The test typed a Gregorian ISO date but never selected the AD mode chip. Save is intentionally disabled when BS mode is selected and the calendar engine is unavailable. The title remained in the input field, making the previous title-text wait pass even though no event was saved.
- Corrected the real UI's AD selector with a stable test tag `personal-event-calendar-ad`, and updated the Compose journey to tap that selector before entering the Gregorian date. The test also now waits for the saved row's delete action before cancelling/confirming deletion and checks that action disappears after deletion.
- Changed files: `app/src/main/java/chronos/skyco/online/ui/ChronosApp.kt`; `app/src/androidTest/java/chronos/skyco/online/ui/PersonalEventComposeTest.kt`. Commits on `test/personal-event-compose`: `d863cc870e50dd6bfb65daca37b27894d14659fe` (AD selector test semantics), `a9ff4d3e3c3f1bd62a609c67d8dd37c77744d323` (test selects AD mode before input). Earlier in this cycle, commit `64c6037e6609f4b6a4c1a1f2bb0e9f60242d9229` replaced the premature title-only wait with a wait for the persisted row's delete action.
- CI #145 is failed evidence for the previous head `8a0f751cc0da49e98c97450d00444bf763d3aee9`; it cannot verify these later commits. No exact-head run for the latest source commits was returned at the time of this record. Focused Compose instrumentation, broader regression/build and exact-final-head CI remain pending.
- Master-plan evidence is maintained in this file. No production calendar data, database schema, dependencies, signing credentials, release settings or main branch were changed. Supported BS range remains 1975–2083; no mappings or holiday dates were added or inferred.
- PR #6 remains open/draft. Its latest mergeability metadata changed to false; this must be investigated before any merge consideration. No submitted reviews were returned. No merge attempted.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P3/P5/P6/P7/P8/P9 remain HOLD pending exact-head test success and integration/device evidence.
- Next: inspect the exact-head CI run for `a9ff4d3e3c3f1bd62a609c67d8dd37c77744d323` and the subsequent master-plan commit; verify the XML report shows both Room and Compose tests passing. Then run fresh broader regression and investigate PR #6 mergeability/base-branch drift. Physical-device QA, restart persistence, complete Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding.


## Scheduled execution — 31 December 2026, 18:36 Brisbane

- Fresh public lookup: SkyCo homepage and Status page checked on 31 December 2026. Chronos remains listed as one of three published browser tools; Status explicitly says published is not a continuous uptime check and was last updated 20 December 2026. This is public web-product status only, not Android release evidence.
- Connected GitHub inspection confirmed PR #6 is open and draft, head `57e96dad8281765309bdb9ba5a4471303acdcd08`, base `feature/personal-events` at `51767a76ca5837fec0c8c9cf31117ad72461acaa`, and GitHub currently reports mergeable/clean. No submitted reviews were returned. Repository default branch is `main`; feature/test branches remain separate.
- Retrieved Android CI pull-request run #155 for exact PR head `57e96dad8281765309bdb9ba5a4471303acdcd08`. Workflow completed successfully. Checkout, JDK 17, Gradle 9.6.0, Android SDK, calendar validation, JVM tests/debug APK build, Room and Compose connected instrumentation, report upload and APK upload all passed.
- Downloaded and inspected exact run #155 artifact `chronos-android-test-reports` (artifact ID `18308455940`). XML reports `tests="2" failures="0" errors="0" skipped="0"`: `PersonalEventRoomIntegrationTest.eventsAreOrderedPersistedAcrossReopenAndDeletedFromObservedFlow` and `PersonalEventComposeTest.createEvent_cancelDeletion_thenConfirmDeletion` both passed on `emulator-5554`. This verifies the Compose create/cancel/confirm-delete journey on head `57e96dad8281765309bdb9ba5a4471303acdcd08`.
- Added a second focused Compose test, `savedEventRemainsAfterLeavingAndReturningToEvents`, which creates a unique AD personal event, waits for the saved row, navigates to Calendar and back to Events, and verifies the event title renders again. This covers persistence through screen navigation/recomposition; it does not claim process-death/application-restart persistence. Changed file: `app/src/androidTest/java/chronos/skyco/online/ui/PersonalEventComposeTest.kt`. Commit: `6b3821239b6a8e12b591ae30f7ea5246ff41723e` on `test/personal-event-compose`.
- The new navigation-persistence test has not yet been compiled or run. Run #155 verifies the previous head only; focused and broader verification for commit `6b3821239b6a8e12b591ae30f7ea5246ff41723e` is pending. Do not claim the new test passes until exact-head CI reports three or more tests with zero failures.
- No application production behavior, Room schema, calendar dataset, signing credentials, release settings or `main` branch were changed. Calendar boundary remains BS 1975–2083; no mappings, month lengths, festivals or holidays were added or altered.
- PR #6 remains open/draft and unmerged. No merge was attempted: the latest test commit has no CI evidence yet, no submitted reviews were returned, and focused/broader/exact-head verification is incomplete.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P3/P5/P6/P7/P8/P9 remain HOLD pending validation and broader product evidence. The personal-event create/cancel/delete Compose journey is COMPLETE — VERIFIED for head `57e96dad8281765309bdb9ba5a4471303acdcd08`; the new tab-navigation persistence test is IN PROGRESS / UNVERIFIED.
- Next: obtain push and PR CI for `6b3821239b6a8e12b591ae30f7ea5246ff41723e`, inspect its XML and confirm the new navigation test plus existing Room/Compose tests pass. Then add true process-restart persistence coverage, complete Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and physical-device QA. Keep PR #6 draft until all gates and required reviews are satisfied.


## Scheduled execution — 31 December 2026, 21:38 Brisbane

- Fresh public lookup: SkyCo Status page checked 31 December 2026. Chronos remains listed as a published browser route; the page says published status is not continuous uptime monitoring and states last update 20 December 2026. This is not Android release evidence.
- Re-read this master plan and the current Compose instrumentation source. Inspected PR #6 and exact-commit push/PR workflow records for `669175480725e7eafe1a8ef14801407d20cc80a0`. PR #6 remains open, draft, unmerged and GitHub reports mergeable; base `feature/personal-events`, head `test/personal-event-compose`, head SHA `669175480725e7eafe1a8ef14801407d20cc80a0`. Its description was stale: it claimed no CI had been returned for that head, but both push run #158 and pull-request run #159 exist and failed.
- Inspected both workflow job records and downloaded run #158 instrumentation artifact (artifact ID `18318000611`; SHA-256 `7ed9f3afe6583c239466e309fd6ad28d434c2f1bd26f1418759984356a8e3b94`). Calendar validation, JVM tests and debug APK assembly passed; connected instrumentation failed. The retained XML reports 3 tests, 1 failure, 0 errors, 0 skipped. Room integration passed. `savedEventRemainsAfterLeavingAndReturningToEvents` passed. `createEvent_cancelDeletion_thenConfirmDeletion` failed because `onNodeWithTag("delete-personal-event")` found two matching nodes. This is caused by the test app database retaining the unique event created by the navigation test; each event card had the same generic delete test tag. The failure is selector ambiguity, not a calendar conversion or Room persistence failure.
- Implemented a scoped correction on `test/personal-event-compose`: the delete action now receives an event-specific semantics tag derived from its title, and the create/cancel/delete test targets the tag for its own UUID-based title. This preserves existing events and avoids test-order dependence. Changed files: `app/src/main/java/chronos/skyco/online/ui/ChronosApp.kt` and `app/src/androidTest/java/chronos/skyco/online/ui/PersonalEventComposeTest.kt`. Commits: `f34f30cee9e52407de62ac15dfe234b647a577f3` (test selector) and `058c360e0ba14cc98fc63776ddfd70b112fd74ad` (unique UI semantics).
- The correction has not yet been run. Both #158 and #159 are failed evidence for the preceding commit and cannot verify these changes. A fresh exact-head push/PR CI result is required; confirm all three instrumentation tests pass with zero failures before treating navigation persistence and deletion as verified on the new head.
- No main-branch changes, calendar data changes, signing/release changes, destructive repository operations or new dependencies. Supported BS range remains 1975–2083. No month lengths, mappings, festivals or holidays were added or altered.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P3/P5/P6/P7/P8/P9 remain HOLD. The earlier two-test Compose/Room result is verified only for its prior exact head. New navigation test was present and passed in #158, but the complete suite failed due to duplicate semantics matching; current fix is COMPLETE — UNVERIFIED.
- Next: run fresh CI on the current branch head, inspect XML and confirm 3 tests/0 failures. Then add process-death/application-restart persistence coverage, not merely another navigation test. Physical-device QA, complete Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding. PR #6 must remain draft until focused tests, broader regression, exact-final-head CI and required review/branch-protection gates are satisfied.

## Scheduled execution — 1 January 2027, 00:36 Brisbane

- Fresh public lookup on 1 January 2027: SkyCo homepage and Status page checked. Chronos remains listed as a published browser tool; Status says publication is not continuous uptime monitoring and carries a 20 December 2026 last-updated date. This is not Android release evidence.
- Connected GitHub inspection confirmed repository default branch main remains at c2f84275a6ed4758588310043b587474985c96f3; active PR #6 remains open and draft, head branch test/personal-event-compose, head SHA d82fb2e5ef110b407925a2780c56057687df5c5b, base feature/personal-events at 51767a76ca5837fec0c8c9cf31117ad72461acaa. Six open PRs/issues are present; PR #5 remains draft and stacked on earlier work. No PR was merged.
- Fresh exact-head GitHub Actions verification was found for the previously unverified selector correction: push run #163 (ID 52957879166) and pull-request run #164 (ID 52957884667) both completed successfully on d82fb2e5ef110b407925a2780c56057687df5c5b. Run #164's job shows successful calendar validation, JVM unit tests/debug APK assembly, Android emulator instrumentation task, report upload and APK upload. Run #163 also completed successfully. Artifacts are retained: instrumentation report artifact ID 18328407982 (128,874 bytes) and debug APK artifact ID 18328631284 (18,301,084 bytes). Artifact contents were not independently extracted in this run, so do not assert a test count or claim process-restart coverage.
- The exact-head CI success verifies the workflow's connected instrumentation task completed on the selector-fix head, but it does not establish application process-death/restart persistence. The previous PR description still recorded the prior CI as pending and must be reconciled with this new evidence.
- Implemented a CI reliability guard in .github/workflows/android-ci.yml: after connected instrumentation, parse generated XML reports and fail if no report exists, zero tests execute, or failures/errors are reported. This closes the previously observed false-green condition where CI #141 succeeded with zero discovered tests. The report upload remains unconditional so failure evidence is retained. Commit: cdebc4b817beddda8c4eb34ed8bee1aa04dca29c on test/personal-event-compose. This new workflow change has not yet been run; it resets exact-head CI verification for the new head.
- No calendar data, month lengths, mappings, festival/holiday records, Room schema, signing credentials, release settings or main-branch content changed. Supported BS range remains 1975–2083.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P3/P5/P6/P7/P8/P9 remain HOLD. The earlier Compose deletion selector correction is CI-verified by successful exact-head push and PR workflows; the new zero-test guard is COMPLETE — UNVERIFIED pending fresh CI. Navigation persistence remains screen-navigation coverage only; true process-death/application-restart persistence is still IN PROGRESS.
- Next: inspect fresh CI for the zero-test guard and verify its report summary shows a non-zero test count and zero failures/errors. Then add a genuine process-recreation persistence test using the existing Room-backed repository without changing the calendar data. Physical-device QA, complete Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and signed-release acceptance remain outstanding. PR #6 stays draft; no merge attempted.


## Scheduled execution — 1 January 2027, 06:41 Brisbane

- Fresh public lookup: SkyCo Status page checked 1 January 2027; Chronos remains listed as a published browser route, explicitly not continuous uptime monitoring, with page last updated 20 December 2026. This is not Android release evidence.
- Connected GitHub recheck: repository default branch is main; PR #6 remains open, draft and mergeable, from test/personal-event-compose into feature/personal-events. Current PR head at start of this execution was 45544e0bb5d9ec0c93e16813ddd900bd1d6f7cf7. No review submissions were returned. No merge or main-branch change.
- Exact workflow results for that PR head: push CI #166 succeeded; PR CI #167 failed before instrumentation. The failed job log proves emulator boot completed, then the emulator-runner's default animation-disabling step failed on `adb shell settings put global window_animation_scale 0.0` with `Broken pipe (32)` / exit code 224. No instrumentation XML was generated; the zero-report guard correctly failed rather than reporting a false green. Calendar validation, JVM tests and debug APK assembly passed before emulator setup failed.
- Verified upstream android-emulator-runner's documented `disable-animations` input and implementation. It defaults true and performs three ADB settings writes after boot; setting it false skips those writes while still running the configured Gradle instrumentation script. This is a narrowly scoped, evidence-based fix for the observed failure, not a test bypass.
- Implemented `disable-animations: false` in `.github/workflows/android-ci.yml` on `test/personal-event-compose`. Commit: `716304c706827eca65949f28f6f3164fcceea3dc`. The emulator still boots and the action still invokes `:app:connectedDebugAndroidTest`; the XML guard still requires at least one test and zero failures/errors. This change is COMPLETE — UNVERIFIED until fresh CI.
- Updated this authoritative roadmap with the exact run evidence and next verification requirements. No app source, dependencies, calendar data, Room schema, signing credentials, release settings or main-branch content changed.
- P1/P2 remain CONDITIONAL PASS; P4 remains CONDITIONAL PASS; P3/P5/P6/P7/P8/P9 remain HOLD. PR #6 remains draft. The three merge verification passes are not met for the new head: focused Android instrumentation, broader fresh regression/build, and successful exact-final-head PR CI remain pending. Required review/branch-protection conditions also remain outstanding.
- Next: verify fresh push and PR CI for `716304c`, inspect XML test count and failures, then implement actual process-recreation persistence coverage. Physical-device QA, full Events localization, bookmarks, recurrence/reminders, backup/restore, widgets, accessibility/performance and release acceptance remain outstanding. Supported BS range remains 1975–2083; no mappings or observances changed.
