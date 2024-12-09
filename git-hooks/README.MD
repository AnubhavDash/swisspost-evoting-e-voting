# Git Hooks

This folder contains a collection of useful git hooks for validating and fixing commits.
The goal is to avoid common errors.

## Usage

Copy the file [pre-commit](pre-commit) into the git directory (`.git/hooks`) of all the vote projects.

Then, when you commit, for the files which have been modified and added to the git index, the script will:

1. remove all the resolved link from the package-lock.json.
2. reorder alphabetically all _dependencies_ and _devDependencies_ in the package.json.
3. prevent an empty commit if the above steps lead to an empty commit.