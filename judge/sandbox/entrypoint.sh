#!/bin/sh
set -eu

ip link set lo up
printf '%s\n' "${EXAM_IPS:?}" | tr ',' '\n' | while IFS= read -r address; do
    case "$address" in
        ''|*[!0-9.]*) exit 2 ;;
        127.0.0.1) continue ;;
    esac
    ip addr add "$address/32" dev lo
done

exec setpriv --inh-caps=-all --bounding-set=-net_admin --no-new-privs \
    /usr/bin/python3 -I /opt/judge/launcher.py supervise "$@"
