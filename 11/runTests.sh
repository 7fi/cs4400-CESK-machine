#!/usr/bin/env bash

set -e

TEST_DIR="Tests"
EXEC="./xlink"

if [ ! -x "$EXEC" ]; then
  echo "Error: $EXEC not found or not executable. Build first with 'make'."
  exit 1
fi

failed=0
total=0

for infile in "$TEST_DIR"/*-in.ss; do
  base=$(basename "$infile" -in.ss)
  outfile="$TEST_DIR/$base-out.ss"

  if [ ! -f "$outfile" ]; then
    echo "Skipping $infile (no matching $outfile)"
    continue
  fi

  total=$((total + 1))

  set +e
  diff_output=$($EXEC < "$infile" | diff -w --strip-trailing-cr - "$outfile")
  if [ $? -eq 0 ]; then
    continue
  else
    echo "Test $base failed:"
    echo "$diff_output"
    failed=$((failed + 1))
  fi
done

echo ""
echo "Total tests: $total"
echo "Failed tests: $failed"
