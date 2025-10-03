#!/usr/bin/env python3
import sys

current_key = None
sum_roi = 0.0
count = 0

for line in sys.stdin:
    parts = line.rstrip("\n").split("\t")
    if len(parts) != 2:
        continue
    key, val = parts
    try:
        roi = float(val)
    except:
        continue

    if current_key is None:
        current_key = key
        sum_roi = roi
        count = 1
    elif key == current_key:
        sum_roi += roi
        count += 1
    else:
        avg = sum_roi / count if count else 0.0
        print("{}\t{:.6f}\t{}".format(current_key, avg, count))
        current_key = key
        sum_roi = roi
        count = 1

if current_key is not None and count:
    avg = sum_roi / count
    print("{}\t{:.6f}\t{}".format(current_key, avg, count))
