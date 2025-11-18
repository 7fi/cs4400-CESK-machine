#!/usr/bin/env bash

# generated with chat gpt
# makeFlatCopiesFromFailures.sh
# Usage: ./makeFlatCopiesFromFailures.sh [path/to/failed-tests.log]
#
# For each line like: ../Feedback/8/Tests/34/3
# it creates: ./8/Tests/343-in.ss and ./8/Tests/343-out.ss
# where contents come from:
#   ../Feedback/8/Tests/34/3-in.ss  ->  ./8/Tests/343-in.ss
#   ../Feedback/8/Tests/34/3-out.ss ->  ./8/Tests/343-out.ss

set -euo pipefail

LOG_FILE="${1:-./failed-tests.log}"

# Resolve this script's directory so paths work no matter where you call it from.
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" >/dev/null 2>&1 && pwd)"

# Source tests live under Feedback by convention used in your runner:
#   ../Feedback/8/Tests/...
# Destination is the "flat" combined tests folder inside ./8/Tests (sibling to this script).
DEST_DIR="${SCRIPT_DIR}/Tests"

mkdir -p "$DEST_DIR"

if [[ ! -f "$LOG_FILE" ]]; then
  echo "No log file found at: $LOG_FILE"
  exit 1
fi

# Process each failing path prefix
while IFS= read -r pair_prefix; do
  # skip empty lines
  [[ -n "${pair_prefix// }" ]] || continue

  # Extract folder number and base number from the path
  # pair_prefix looks like: ../Feedback/8/Tests/34/3
  folder_num="$(basename "$(dirname "$pair_prefix")")"  # -> 34
  base_num="$(basename "$pair_prefix")"                 # -> 3

  # Build the flattened name like 343
  flat_name="${folder_num}${base_num}"                  # -> 343

  src_in="${pair_prefix}-in.ss"
  src_out="${pair_prefix}-out.ss"
  dst_in="${DEST_DIR}/${flat_name}-in.ss"
  dst_out="${DEST_DIR}/${flat_name}-out.ss"

  if [[ ! -f "$src_in" || ! -f "$src_out" ]]; then
    echo "Warning: missing input/output for ${pair_prefix} (skipping)"
    continue
  fi

  # Copy contents (overwrite if already present)
  cp -f -- "$src_in" "$dst_in"
  cp -f -- "$src_out" "$dst_out"
  echo "Wrote: $(realpath --relative-to="$SCRIPT_DIR" "$dst_in"), $(realpath --relative-to="$SCRIPT_DIR" "$dst_out")"
done < "$LOG_FILE"

echo "Done creating flattened copies under: $DEST_DIR"
