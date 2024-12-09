#!/bin/sh
#
# (c) Copyright 2024 Swiss Post Ltd.
#

current_script_dir=$(dirname "$(realpath "$0")")

# Clean the package-lock.json file when commit
sh "$current_script_dir/package-lock-hook.sh"
if [ $? -ne 0 ]; then
    echo "Error in cleaning package-lock."
    exit "$?"
fi

# Sort alphabetically the dependencies in the package.json
sh "$current_script_dir/package-sort-dependencies.sh"
if [ $? -ne 0 ]; then
    echo "Error in formating package.json."
    exit "$?"
fi

# Avoid commiting empty commit (must always be executed last)
sh "$current_script_dir/abort-empty-commit.sh"

exit "$?"