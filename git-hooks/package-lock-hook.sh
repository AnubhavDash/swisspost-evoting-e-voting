#!/bin/bash
#
# (c) Copyright 2024 Swiss Post Ltd.
#
files=$(git diff --cached --name-only | grep package-lock.json$)

for file in $files; do
   sed -i '/"resolved": "http.*/d' $file
   if command -v jq > /dev/null 2>&1; then
     jq '
       del(
         .packages["node_modules/@nx/nx-linux-x64-gnu"].os,
         .packages["node_modules/@nx/nx-win32-x64-msvc"].os,
         .packages["node_modules/nx/node_modules/@nx/nx-linux-x64-gnu"].os,
         .packages["node_modules/nx/node_modules/@nx/nx-win32-x64-msvc"].os
       )
     ' $file > temp.json && mv temp.json $file
   fi
   git add $file
done

exit 0