#!/usr/bin/env bash
# Run all tests in Tests directory for xclass

set -e

TEST_DIR="Tests"
EXEC="./xmodule"

if [ ! -x "$EXEC" ]; then
  echo "Error: $EXEC not found or not executable. Build first with 'make'."
  exit 1
fi

for infile in "$TEST_DIR"/*-in.ss; do
  base=$(basename "$infile" -in.ss)
  outfile="$TEST_DIR/$base-out.ss"

  if [ ! -f "$outfile" ]; then
    echo "Skipping $infile (no matching $outfile)"
    continue
  fi

  set +e
  diff_output=$($EXEC < "$infile" | diff - "$outfile")
  if [ $? -eq 0 ]; then
     # echo "Test $base passed"
    continue
  else
    echo "Test $base failed:"
    echo "$diff_output"
  fi
done
