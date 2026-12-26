#!/usr/bin/env python3
"""Validate the bundled CHRONOS Bikram Sambat year table."""

import csv
from datetime import date, timedelta
from pathlib import Path

CALENDAR = Path(__file__).resolve().parents[1] / "app/src/main/assets/calendar/calendar.csv"
MONTH_COLUMNS = [f"m{i:02d}" for i in range(1, 13)]
ALLOWED_EVIDENCE = {"verified", "consensus", "disputed"}


def main() -> None:
    with CALENDAR.open(encoding="utf-8", newline="") as handle:
        rows = list(csv.DictReader(handle))

    if not rows:
        raise SystemExit("Calendar CSV is empty.")

    previous = None
    for row in rows:
        year = int(row["bs_year"])
        anchor = date.fromisoformat(row["baisakh1_ad"])
        lengths = [int(row[column]) for column in MONTH_COLUMNS]
        evidence = row["evidence"]

        if any(days < 29 or days > 32 for days in lengths):
            raise SystemExit(f"BS {year}: month length outside 29–32 days.")
        if sum(lengths) not in (365, 366):
            raise SystemExit(f"BS {year}: expected 365 or 366 days.")
        if evidence not in ALLOWED_EVIDENCE:
            raise SystemExit(f"BS {year}: unknown evidence label {evidence!r}.")

        if previous is not None:
            previous_year, previous_anchor, previous_days = previous
            if year != previous_year + 1:
                raise SystemExit(f"Missing year between BS {previous_year} and {year}.")
            expected_anchor = previous_anchor + timedelta(days=previous_days)
            if anchor != expected_anchor:
                raise SystemExit(
                    f"BS {year}: anchor {anchor} does not follow prior year end {expected_anchor}."
                )

        previous = (year, anchor, sum(lengths))

    first_year = int(rows[0]["bs_year"])
    last_year = int(rows[-1]["bs_year"])
    print(f"Validated {len(rows)} BS year rows ({first_year}–{last_year}).")


if __name__ == "__main__":
    main()
