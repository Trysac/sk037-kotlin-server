#!/bin/sh
set -eu

if [ "$#" -lt 1 ]; then
    echo "usage: scan-pro.sh <path>" >&2
    exit 2
fi

target="$1"
if [ ! -e "$target" ]; then
    echo "error: path does not exist: $target" >&2
    exit 2
fi

script_dir=$(dirname "$0")
awk_file="$script_dir/scan-pro.awk"

found=0
if [ -f "$target" ]; then
    case "$target" in
        *.kt) ;;
        *) echo "error: expected .kt file: $target" >&2; exit 2 ;;
    esac
    if ! awk -f "$awk_file" "$target"; then
        found=1
    fi
else
    for file in $(find "$target" -type f -name '*.kt' | sort); do
        if ! awk -f "$awk_file" "$file"; then
            found=1
        fi
    done
fi

exit "$found"
