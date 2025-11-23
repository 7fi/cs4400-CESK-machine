#!/usr/bin/env bash
# robust test runner: compares either lenient JSON-array-as-set or normalized strings
set -e

TEST_DIR="Tests"
EXEC="./xlink"

if [ ! -x "$EXEC" ]; then
  echo "Error: $EXEC not found or not executable. Build first with 'make'."
  exit 1
fi

failed=0
total=0

# Return success if input contains a top-level array (allowing newlines)
looks_like_array() {
  input="$1"
  # collapse newlines so pretty-printed arrays still match
  collapsed=$(printf "%s" "$input" | tr -d '\r' | tr '\n' ' ')
  printf "%s" "$collapsed" | grep -q '^[[:space:]]*\[.*\][[:space:]]*$'
  return $?
}

# Normalize string for literal comparison:
# - trim leading/trailing whitespace
# - remove trailing CR
normalize_string() {
  # remove CR
  s=$(printf "%s" "$1" | tr -d '\r')

  # remove all trailing newlines
  while [ "${s%$'\n'}" != "$s" ]; do
    s="${s%$'\n'}"
  done

  # remove trailing spaces/tabs
  s=$(printf "%s" "$s" | sed 's/[[:space:]]*$//')

  printf "%s" "$s"
}


# Parse a JSON-ish array leniently and output one item per line,
# trimmed and with surrounding quotes removed. Duplicates removed and sorted.
parse_array_lenient() {
  raw="$1"
  # collapse CR/newlines into spaces so pretty-printed arrays become one line
  collapsed=$(printf "%s" "$raw" | tr -d '\r' | tr '\n' ' ')

  # Remove leading/trailing spaces, leading '[' and trailing ']' (if present)
  inner=$(printf "%s" "$collapsed" \
    | sed -E 's/^[[:space:]]*\[//; s/\][[:space:]]*$//; s/^[[:space:]]*//; s/[[:space:]]*$//')

  # Remove trailing comma(s) before the end or stray ',]'
  inner=$(printf "%s" "$inner" | sed -E 's/,\s*$//')

  # Now split on commas. We assume elements themselves don't contain commas.
  # Convert commas to newlines, then clean each line.
  printf "%s" "$inner" \
    | awk 'BEGIN{RS=","; ORS="\n"} {gsub(/^[[:space:]]+|[[:space:]]+$/,""); if(length($0)>0) print $0}' \
    | sed -E 's/^[[:space:]]*"(.*)"[[:space:]]*$/\1/; s/^[[:space:]]*//; s/[[:space:]]*$//' \
    | grep -v '^$' \
    | sort -u
}

# safe-run: run the executable while allowing nonzero exit without killing script
run_exec_capture() {
  infile="$1"
  set +e
  output="$($EXEC < "$infile" 2>&1)"
  status=$?
  set -e
  printf "%s" "$output"
  return $status
}

for infile in "$TEST_DIR"/*-in.ss; do
  base=$(basename "$infile" -in.ss)
  outfile="$TEST_DIR/$base-out.ss"

  if [ ! -f "$outfile" ]; then
    echo "Skipping $infile (no matching $outfile)"
    continue
  fi

  total=$((total + 1))

  # Run executable and capture status and stdout/stderr combined
  set +e
  actual="$($EXEC < "$infile" 2>/dev/null)"
  exec_status=$?
  set -e

  # Read expected
  expected="$(cat "$outfile")"

  # If both look like arrays, do lenient array-as-set comparison
  if looks_like_array "$actual" && looks_like_array "$expected"; then
    actual_set=$(parse_array_lenient "$actual")
    expected_set=$(parse_array_lenient "$expected")

    # Compare the sets (newline-separated sorted unique lists)
    set +e
    diff_output=$(diff -u <(printf "%s\n" "$actual_set") <(printf "%s\n" "$expected_set"))
    diff_status=$?
    set -e

    if [ $diff_status -ne 0 ]; then
      echo "Test $base failed:"
      echo "$diff_output"
      failed=$((failed + 1))
      # also print exec exit code if program crashed (nonzero expected sometimes but show it)
      if [ $exec_status -ne 0 ]; then
        echo "(program exited with status $exec_status)"
      fi
    else
      # matched as sets - still report nonzero exec status if you want (optional)
      if [ $exec_status -ne 0 ]; then
        printf "Test %s: program exited with status %d but output matches expected set\n" "$base" "$exec_status"
      fi
    fi
  else
    # Fallback: normalized string compare (trim leading/trailing whitespace)
    norm_actual=$(normalize_string "$actual")
    norm_expected=$(normalize_string "$expected")

    set +e
    diff_output=$(diff -u <(printf "%s\n" "$norm_actual") <(printf "%s\n" "$norm_expected"))
    diff_status=$?
    set -e

    if [ $diff_status -ne 0 ]; then
      echo "Test $base failed:"
      echo "$diff_output"
      failed=$((failed + 1))
#      if [ $exec_status -ne 0 ]; then
#        echo "(program exited with status $exec_status)"
#      fi
#    else
#      if [ $exec_status -ne 0 ]; then
#        printf "Test %s: program exited with status %d but output matches expected string\n" "$base" "$exec_status"
#      fi
    fi
  fi
done

echo ""
echo "Total tests: $total"
echo "Failed tests: $failed"
