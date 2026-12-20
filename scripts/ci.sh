#!/usr/bin/env bash
# Local mirror of .github/workflows/ci.yml.
# Usage: scripts/ci.sh [--rust-only]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

RUST_ONLY=0
if [[ "${1:-}" == "--rust-only" ]]; then
  RUST_ONLY=1
fi

export PATH="${CARGO_HOME:-$HOME/.cargo}/bin:$PATH"

echo "==> Rust format (cargo fmt --check)"
(cd rust-core && cargo fmt --all -- --check)

echo "==> Rust clippy (-D warnings)"
(cd rust-core && cargo clippy --all-targets --locked -- -D warnings)

echo "==> Rust unit tests"
(cd rust-core && cargo test --locked)

if [[ "$RUST_ONLY" == "1" ]]; then
  echo "Rust-only checks passed (--rust-only)."
  exit 0
fi

if [[ -z "${ANDROID_HOME:-}" && -z "${ANDROID_SDK_ROOT:-}" && ! -f local.properties ]]; then
  echo "Android SDK is not configured: set ANDROID_HOME or create local.properties." >&2
  echo "Run 'scripts/ci.sh --rust-only' for Rust-only checks." >&2
  exit 1
fi

echo "==> Build Rust core for Android (3 ABIs)"
scripts/build-rust.sh

echo "==> Android unit tests, lint and debug build"
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-daemon --stacktrace

echo "All CI checks passed."