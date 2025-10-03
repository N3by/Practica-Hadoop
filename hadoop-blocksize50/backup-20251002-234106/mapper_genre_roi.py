#!/usr/bin/env python3
import csv
import sys

HEADER_FILE = "movies_header.csv"
NEEDED_COLS = [
    "Genre",
    "BudgetUSD",
    "Global_BoxOfficeUSD",
    "NumVotesIMDb",
]


def load_header(path):
    try:
        with open(path, "r", encoding="utf-8") as fh:
            reader = csv.reader(fh)
            header = next(reader)
            return [col.strip() for col in header]
    except FileNotFoundError:
        sys.stderr.write("Header file {} not found. Did you copy it with the job?\n".format(path))
        sys.exit(1)
    except StopIteration:
        sys.stderr.write("Header file {} is empty.\n".format(path))
        sys.exit(1)


header = load_header(HEADER_FILE)
indexes = {}
for col in NEEDED_COLS:
    try:
        indexes[col] = header.index(col)
    except ValueError:
        sys.stderr.write("Column '{}' missing in header: {}\n".format(col, header))
        sys.exit(1)


def to_float(value: str) -> float:
    try:
        return float(value)
    except (TypeError, ValueError):
        return 0.0


def to_int(value: str) -> int:
    try:
        return int(float(value))
    except (TypeError, ValueError):
        return 0


def get_value(row, idx):
    return row[idx] if idx < len(row) else ""


reader = csv.reader(sys.stdin)
for row in reader:
    if not row:
        continue
    if [col.strip() for col in row] == header:
        continue

    genre = (get_value(row, indexes["Genre"]) or "").strip()
    budget = to_float(get_value(row, indexes["BudgetUSD"]))
    gbo = to_float(get_value(row, indexes["Global_BoxOfficeUSD"]))
    votes = to_int(get_value(row, indexes["NumVotesIMDb"]))

    if not genre or budget <= 0 or votes < 1000:
        continue

    roi = (gbo - budget) / budget
    for raw_genre in genre.split("|"):
        g = raw_genre.strip()
        if g:
            print("{}\t{}".format(g, roi))
