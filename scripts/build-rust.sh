#!/usr/bin/env bash
# Cross-compile the Rust core for Android and copy the shared libraries into jniLibs.
#
# Requirements:
#   - rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
#   - Android NDK (default: $ANDROID_HOME/ndk/29.0.14206865 or $ANDROID_NDK_HOME)
#
# Usage: scripts/build-rust.sh [--debug]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CRATE="$ROOT/rust-core"
OUT="$ROOT/app/src/main/jniLibs"
API=30
PROFILE=release
CARGO_FLAGS=("--release")

if [[ "${1:-}" == "--debug" ]]; then
  PROFILE=debug
  CARGO_FLAGS=()
fi

NDK="${ANDROID_NDK_HOME:-${ANDROID_HOME:-$HOME/Android/Sdk}/ndk/29.0.14206865}"
if [[ ! -d "$NDK" ]]; then
  echo "Android NDK not found at: $NDK" >&2
  echo "Set ANDROID_NDK_HOME to your NDK directory." >&2
  exit 1
fi

TOOLCHAIN="$NDK/toolchains/llvm/prebuilt/linux-x86_64"
if [[ ! -d "$TOOLCHAIN" ]]; then
  TOOLCHAIN="$NDK/toolchains/llvm/prebuilt/darwin-x86_64"
fi
BIN="$TOOLCHAIN/bin"
export CARGO_HOME="${CARGO_HOME:-$HOME/.cargo}"
export RUSTUP_HOME="${RUSTUP_HOME:-$HOME/.rustup}"
export PATH="$CARGO_HOME/bin:$PATH"
# 16 KB page-size friendly ELF segments for Android 15+ devices (all ABIs).
export RUSTFLAGS="${RUSTFLAGS:-} -C link-arg=-Wl,-z,max-page-size=16384"

build_target() {
  local rust_target="$1" abi="$2" cc="$3"
  echo "==> Building $rust_target ($abi)"
  local upper
  upper="$(echo "$rust_target" | tr '[:lower:]-' '[:upper:]_')"
  export "CARGO_TARGET_${upper}_LINKER=$BIN/${cc}${API}-clang"
  export "CC_${rust_target//-/_}=$BIN/${cc}${API}-clang"
  export "AR_${rust_target//-/_}=$BIN/llvm-ar"
  (cd "$CRATE" && cargo build "${CARGO_FLAGS[@]}" --locked --target "$rust_target")
  mkdir -p "$OUT/$abi"
  cp "$CRATE/target/$rust_target/$PROFILE/libtodaycourse_core.so" "$OUT/$abi/libtodaycourse_core.so"
}

build_target aarch64-linux-android arm64-v8a aarch64-linux-android
build_target armv7-linux-androideabi armeabi-v7a armv7a-linux-androideabi
build_target x86_64-linux-android x86_64 x86_64-linux-android

echo "Rust libraries copied to $OUT"
find "$OUT" -name 'libtodaycourse_core.so' -exec ls -lh {} \;