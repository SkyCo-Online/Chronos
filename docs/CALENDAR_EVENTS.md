# Calendar events and public-holiday data

## Current bundled dataset

The app currently bundles the Ministry of Home Affairs (MOHA), Government of Nepal, **Government and Public Holidays in 2083** notice. The snapshot covers BS 2083 (14 April 2026–13 April 2027) and is stored at:

- `app/src/main/assets/calendar/public_holidays_2083.txt`

The official MOHA page hosts the downloadable notice PDF:

- [MOHA — Government and Public Holidays in 2083](https://www.moha.gov.np/en/page/government-and-public-holidays-in-2083)

The individual rows, dates and audience/region remarks in the asset were transcribed from the dated English-language publication by Pradhan & Associates:

- [Pradhan & Associates — List of Public Holidays, 2083 (2026/27)](https://pradhanlaw.com/publications/list-of-public-holidays-2083-202627)

That publication states that the MOHA notice was issued on 2082/11/18 (2 March 2026), applies to government offices and public entities from 2083/01/01 through 2083/12/31, and presents the list excluding Saturdays. It also transcribes the notice's national, regional and eligibility-limited remarks.

## Data representation and validation

The pipe-delimited asset stores, for each row:

1. Stable record ID and notice wording for the holiday/observance.
2. BS start/end dates and the corresponding Gregorian start/end dates when fixed.
3. Whether the date is fixed in the notice or remains `TO_BE_ANNOUNCED`.
4. Coverage (`NATIONAL`, `REGIONAL` or `LIMITED`), the notice's audience/region remark, and source ID `moha-2083`.

The 31 rows with fixed dates are tested against the bundled `CalendarEngine`: both BS endpoints must convert to the Gregorian dates transcribed from the notice. Multi-day periods remain ranges (Dashain: seven days; Tihar: five days). The six entries whose dates were listed as “to be determined” have no BS or Gregorian date in the asset. The parser rejects a pending row if any date is inserted without changing its status.

The Events screen is offline-first and displays national, regional and eligibility-limited scope rather than implying every listed holiday applies to everyone.

## Boundaries and follow-up

- This is a government/public-holiday snapshot, not a complete religious or customary festival almanac.
- The notice applies to government offices and public entities; this dataset does not claim the same leave rules apply to all private employers, schools or institutions.
- The notice transcription says provincial governments may declare additional local holidays. Those are not included in this national snapshot.
- Do not assign dates to the six pending entries until the competent authority publishes them and the dataset is reviewed.
- Do not extrapolate these records to BS 2084 or later years. Add another year only from a reviewed source-backed notice and retain the source/notice ID with every row.
- Weekly Saturdays are not duplicated as named festival records.

## Changelog

- 27 December 2026: Added the 2083 MOHA public-holiday snapshot, offline Events screen, parser invariants and automated BS/AD cross-checks against the bundled calendar table.
