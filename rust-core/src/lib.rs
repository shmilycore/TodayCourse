//! TodayCourse domain core.
//!
//! The Android app keeps all persistent data on-device. This crate owns the pure logic:
//! week/period resolution, schedule snapshots, grade statistics and parsers for the
//! school's JWC JSON payloads and CAS login pages.

pub mod cas;
pub mod jni_bridge;
pub mod jwc;
pub mod model;
pub mod schedule;
pub mod weeks;

pub fn json_error(message: &str) -> String {
    serde_json::json!({ "ok": false, "message": message }).to_string()
}
