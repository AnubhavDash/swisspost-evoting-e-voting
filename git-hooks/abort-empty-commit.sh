#!/bin/bash
#
# (c) Copyright 2024 Swiss Post Ltd.
#

if [ -z "$(git diff --cached --name-only)" ]; then
    echo "Abort: the commit will be empty."
    exit 1
fi

exit 0