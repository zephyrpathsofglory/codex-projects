#!/usr/bin/env bash
# uninstall.sh — stop and remove tailscale-port-forward
set -euo pipefail

BINARY=/usr/local/bin/tailscale-port-forward
PLIST=/Library/LaunchDaemons/com.tailscale-port-forward.plist
LABEL=com.tailscale-port-forward

if [[ $EUID -ne 0 ]]; then
  echo "Re-running with sudo..."
  exec sudo "$0" "$@"
fi

if [[ -f "$PLIST" ]]; then
  launchctl unload -w "$PLIST" 2>/dev/null || true
  rm -f "$PLIST"
  echo "Removed $PLIST"
fi

if [[ -f "$BINARY" ]]; then
  rm -f "$BINARY"
  echo "Removed $BINARY"
fi

echo "Uninstall complete. Config at /etc/tailscale-port-forward/ was left intact."
