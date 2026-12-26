# Calendar events and public-holiday data

## Current bundled dataset

The app bundles a source-labelled snapshot for BS 2083 (14 April 2026–13 April 2027) at:

- `app/src/main/assets/calendar/public_holidays_2083.txt`

The starting federal source is the Ministry of Home Affairs (MOHA), Government of Nepal, **Government and Public Holidays in 2083**:

- [MOHA — Government and Public Holidays in 2083](https://www.moha.gov.np/en/page/government-and-public-holidays-in-2083)
- [Pradhan & Associates — List of Public Holidays, 2083 (2026/27)](https://pradhanlaw.com/publications/list-of-public-holidays-2083-202627)

The dated transcription states the federal notice was published on 2082/11/18 (2 March 2026), applies to government offices and public entities for BS 2083, and lists holidays excluding Saturdays. Its national, regional and eligibility-limited distinctions are preserved in the asset.

## Later date announcements and provincial additions

The original notice marked several observances “to be determined”. The data snapshot has been reconciled with later available information rather than treating the March list as the final word:

- **Bakar Eid / Eid al-Adha — 28 May 2026 (Jestha 14):** MOHA subsequently announced the date after receiving confirmation from the Muslim Commission. See [Nepal Register's record of the MOHA notice](https://nepalregister.com/governance-security/home-ministry-announces-public-holiday-for-bakra-eid-on-jestha-14/) and [Nepal Press's report](https://english.nepalpress.com/2026/05/22/government-declares-may-28-public-holiday-on-occasion-of-bakar-eid/).
- **Muhammad Jayanti — 26 August 2026 (Bhadra 10):** MOHA subsequently confirmed the date for Nepali Muslims. See [Nepal Register's record of the MOHA notice](https://nepalregister.com/governance-security/home-ministry-announces-public-holiday-for-nepali-muslims-on-mohammad-jayanti/) and [ShareSansar's report](https://www.sharesansar.com/newsdetail/government-declares-public-holiday-for-nepali-muslims-on-mohammad-jayanti-2026-08-25).
- **Bhoto Jatra — 20 June 2026 (Ashadh 6):** recorded as the date the ceremony was held in Jawalakhel, not as a date printed in the original March notice. See [The Rising Nepal's report](https://risingnepaldaily.com/news/82224).
- **Guru Nanak Jayanti — 24 November 2026 (Mangsir 8):** the date is shown in the published [Nepali Patro 2083 public-holiday calendar](https://nepalipatro.com.np/en/government-holiday). The asset keeps the Sikh-only scope. This row is sourced to that calendar rather than represented as a separate MOHA announcement.
- **Siruwa Pawani — 15 April 2026 (Baisakh 2):** provincial dates are recorded separately from the still-undated federal notice entry. The [Koshi Province government public-holiday notice](https://katari.dos.gov.np/content/12/2083-public-holidays-across-koshi-province/) and [Madhesh Province Gazette notice](https://ptuolahan.p2.gov.np/wp-content/uploads/2026/04/%E0%A4%AE%E0%A4%A7%E0%A5%87%E0%A4%B6-%E0%A4%AA%E0%A5%8D%E0%A4%B0%E0%A4%A6%E0%A5%87%E0%A4%B6%E0%A4%AE%E0%A4%BE-%E0%A5%A8%E0%A5%A6%E0%A5%AE%E0%A5%A9-%E0%A4%B8%E0%A4%BE%E0%A4%B2%E0%A4%AE%E0%A4%BE-%E0%A4%A5%E0%A4%AA-%E0%A4%B5%E0%A4%BF%E0%A4%A6%E0%A4%BE-1.pdf#page=2) each list Baisakh 2 as an additional provincial holiday.

The federal Siruwa Pawani row therefore remains `TO_BE_ANNOUNCED`; the two provincial entries have their own source IDs and regional coverage. Eid al-Fitr also remains undated in the latest reviewed information: [NepalHRM's 5 December 2026 review](https://nepalhrm.com/tools/holiday-calendar/eid-ul-fitr-2083/) confirms the federal notice had not fixed a date for it.

## Data representation and validation

The pipe-delimited asset stores, for each row:

1. Stable record ID and notice wording for the holiday/observance.
2. BS start/end dates and corresponding Gregorian start/end dates when fixed.
3. Date status (`FIXED` or `TO_BE_ANNOUNCED`).
4. Coverage (`NATIONAL`, `REGIONAL` or `LIMITED`), audience/region remark, and per-row source ID.

Current snapshot: **39 records — 37 dated and 2 undated**. The two undated entries are federal Eid al-Fitr and federal Siruwa Pawani. The province-specific Siruwa dates are separate fixed regional records.

Automated tests:
- cross-check both BS endpoints of every dated record against the bundled `CalendarEngine`;
- retain Dashain (seven days) and Tihar (five days) as ranges;
- verify later Bakar Eid, Bhoto Jatra, Muhammad Jayanti and Guru Nanak Jayanti dates;
- distinguish the two provincial Siruwa entries from the federal Siruwa row;
- reject any date inserted into a `TO_BE_ANNOUNCED` record.

The Events screen is offline-first, displays the audience/region scope and each row's source ID, and does not imply every holiday applies to everyone.

## Boundaries and follow-up

- This is a source-labelled public-holiday snapshot, not a complete festival, tithi or customary-observance almanac.
- The federal notice applies to government offices and public entities; the dataset does not claim the same leave rules apply to all private employers, schools or institutions.
- Provincial additions are represented only where a provincial notice was located. Local or employer-specific decisions are outside this federal/provincial snapshot.
- Eid al-Fitr and the federal Siruwa Pawani entry remain undated until the competent authority publishes the applicable date.
- Do not extrapolate records to BS 2084 or later years. Add another year only from reviewed, source-backed notices and retain the source/notice ID with every row.
- Weekly Saturdays are not duplicated as named festival records.

## Changelog

- 27 December 2026: Added the initial 2083 MOHA public-holiday snapshot, the offline Events screen, parser invariants and automated BS/AD cross-checks.
- 27 December 2026: Reconciled later Eid al-Adha and Muhammad Jayanti announcements, Bhoto Jatra's observed date, Guru Nanak Jayanti's published calendar date, and separate Koshi/Madhesh Siruwa dates. Kept the federal Siruwa and Eid al-Fitr rows undated.
