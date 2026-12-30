#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
python_bin=python3
if ! "$python_bin" -c 'import tomllib' 2>/dev/null; then
    python_bin=python
    "$python_bin" -c 'import tomllib' || { echo "Python 3.11+ required" >&2; exit 1; }
fi
mc=${MINECRAFT_TARGET:-1.21.1}
args=()
for option in "$@"; do
    case "$option" in
        -PminecraftTarget=*) mc="${option#*=}" ;;
        *) args+=("$option") ;;
    esac
done
"$python_bin" scripts/prepare_release.py --minecraft "$mc" "${args[@]}"
