#!/bin/bash
# Script to remove all comments from Kotlin files
# Handles: // single-line comments, /* multi-line comments */, /** KDoc comments */

set -e

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

echo "Removing comments from Kotlin files in: $PROJECT_ROOT"
echo ""

# Counter for processed files
processed=0
modified=0

# Find all .kt files
while IFS= read -r -d '' file; do
    ((processed++))

    # Create temp file
    temp_file=$(mktemp)

    # Use perl for robust comment removal that handles:
    # 1. Multi-line block comments (/** ... */ and /* ... */)
    # 2. Single-line comments (//)
    # 3. Inline comments (/** text */ or /* text */)
    perl -0777 -pe '
        # Step 1: Remove multi-line block comments (start with /* or /** on own line)
        # Match: optional whitespace, /**, newline, anything, */, optional whitespace, newline
        s{^\s*/\*\*?\s*\n.*?\*/\s*$}{}gsm;

        # Step 2: Remove single-line block comments /** ... */ or /* ... */ (inline)
        s{/\*\*?[^*]*\*+(?:[^/*][^*]*\*+)*/}{}g;

        # Step 3: Remove // single-line comments (not in strings)
        s{^([^"]*(?:"[^"\\]*(?:\\.[^"\\]*)*"[^"]*)*)//.*$}{$1}gm;

        # Clean up trailing whitespace
        s/[ \t]+$//gm;

        # Collapse excessive blank lines (3+ -> 2), preserve intentional spacing
        s/\n{3,}/\n\n/g;
    ' "$file" > "$temp_file"

    # Check if file was modified
    if ! cmp -s "$file" "$temp_file"; then
        mv "$temp_file" "$file"
        ((modified++))
        echo "Modified: ${file#$PROJECT_ROOT/}"
    else
        rm "$temp_file"
    fi

done < <(find "$PROJECT_ROOT" -name "*.kt" -type f -print0)

echo ""
echo "Done! Processed: $processed files, Modified: $modified files"
