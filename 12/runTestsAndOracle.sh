#!/usr/bin/env bash
set -euo pipefail

ROOT="../Feedback/11/Tests"
EXEC="./xlink"
FAIL_LOG="./failed-tests.log"

: > "$FAIL_LOG"

if [[ ! -x "$EXEC" ]]; then
  echo "Error: $EXEC not found or not executable. Build first with 'make'."
  exit 1
fi

set +e
shopt -s nullglob

for dir in "$ROOT"/*/; do
  [[ -d "$dir" ]] || continue
  folder=$(basename "$dir")

  for infile in "$dir"/*-in.ss; do
    base=$(basename "$infile" -in.ss)
    outfile="${dir}${base}-out.ss"
    [[ -f "$outfile" ]] || { echo "Skipping $folder/ test $base (no matching out file)"; continue; }

    output="$("$EXEC" < "$infile" 2>&1)"
    expected="$(<"$outfile")"
    output_clean=$(printf "%s" "$output" | tr -d '\r')
    expected_clean=$(printf "%s" "$expected" | tr -d '\r')

    if [[  "$output_clean" == "$expected_clean" ]]; then
      # echo "$folder/ test $base passed"
      continue
    else
      diff_output=$(diff --strip-trailing-cr <(printf "%s" "$output_clean") <(printf "%s" "$expected_clean"))
      echo "$folder/ test $base failed:"
      echo "$diff_output"
      echo "${dir}${base}" >> "$FAIL_LOG"
    fi
  done
done
