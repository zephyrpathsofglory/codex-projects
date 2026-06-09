#!/usr/bin/env bash
# install.sh — build and install tailscale-port-forward as a LaunchDaemon
set -euo pipefail

BINARY=/usr/local/bin/tailscale-port-forward
PLIST_SRC="$(dirname "$0")/com.tailscale-port-forward.plist"
PLIST_DST=/Library/LaunchDaemons/com.tailscale-port-forward.plist
CONFIG_DIR=/etc/tailscale-port-forward
CONFIG_SRC="$(dirname "$0")/config.json"
CONFIG_DST=$CONFIG_DIR/config.json
LABEL=com.tailscale-port-forward

need_sudo() {
  if [[ $EUID -ne 0 ]]; then
    echo "Re-running with sudo..."
    exec sudo "$0" "$@"
  fi
}
need_sudo "$@"

# ── 1. Build ──────────────────────────────────────────────────────────────────
echo "Building binary..."
cd "$(dirname "$0")"
GOOS=darwin GOARCH=arm64 go build -o "${BINARY}.arm64" .
GOOS=darwin GOARCH=amd64 go build -o "${BINARY}.amd64" .
lipo -create -output "$BINARY" "${BINARY}.arm64" "${BINARY}.amd64"
rm -f "${BINARY}.arm64" "${BINARY}.amd64"
chmod 755 "$BINARY"
echo "  → $BINARY"

# ── 2. Config ─────────────────────────────────────────────────────────────────
mkdir -p "$CONFIG_DIR"
if [[ -f "$CONFIG_DST" ]]; then
  echo "Config already exists at $CONFIG_DST — skipping (edit manually to change ports)."
else
  cp "$CONFIG_SRC" "$CONFIG_DST"
  echo "  → $CONFIG_DST (edit this file to configure forwarded ports)"
fi

# ── 3. LaunchDaemon ───────────────────────────────────────────────────────────
cp "$PLIST_SRC" "$PLIST_DST"
chown root:wheel "$PLIST_DST"
chmod 644 "$PLIST_DST"
echo "  → $PLIST_DST"

# Unload first (ignore error if not loaded)
launchctl unload "$PLIST_DST" 2>/dev/null || true
launchctl load -w "$PLIST_DST"

echo ""
echo "Done. Service status:"
launchctl list | grep "$LABEL" || echo "(not yet listed — check /var/log/tailscale-port-forward.log)"
echo ""
echo "Useful commands:"
echo "  sudo launchctl start  $LABEL"
echo "  sudo launchctl stop   $LABEL"
echo "  sudo launchctl unload $PLIST_DST"
echo "  tail -f /var/log/tailscale-port-forward.log"
