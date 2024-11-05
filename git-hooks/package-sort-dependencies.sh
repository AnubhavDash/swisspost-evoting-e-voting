#!/bin/bash
#
# (c) Copyright 2024 Swiss Post Ltd.
#

files=$(git diff --cached --name-only | grep package.json$)

for file in $files; do
   temp_file=$(mktemp)
   dependencies=$(jq -r '.dependencies | to_entries | sort_by(.key) | from_entries' "$file")
   devDependencies=$(jq -r '.devDependencies | to_entries | sort_by(.key) | from_entries' "$file")
   jq --tab --argjson dependencies "$dependencies" --argjson devDependencies "$devDependencies" '.dependencies = $dependencies | .devDependencies = $devDependencies' $file > $temp_file
   mv $temp_file $file
   git add $file
done

exit 0