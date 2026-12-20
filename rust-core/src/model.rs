use serde::{Deserialize, Serialize};
use std::collections::HashSet;

/// LZPU period start times (12 periods, 45 minutes each).
pub const PERIOD_START: [&str; 12] = [
    "08:20", "09:05", "10:05", "10:50", "11:35", "14:30", "15:15", "16:15", "17:00", "19:30",
    "20:15", "21:00",
];

/// LZPU period end times.
pub const PERIOD_END: [&str; 12] = [
    "09:00", "09:45", "10:45", "11:30", "12:15", "15:10", "15:55", "16:55", "17:40", "20:10",
    "20:55", "21:40",
];

pub const COLOR_COUNT: u8 = 6;

#[derive(Debug, Clone, Default, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "camelCase")]
pub struct Course {
    #[serde(default)]
    pub id: String,
    #[serde(default)]
    pub name: String,
    #[serde(default)]
    pub teacher: String,
    #[serde(default)]
    pub room: String,
    #[serde(default)]
    pub day: u8,
    #[serde(default)]
    pub start_period: u8,
    #[serde(default)]
    pub end_period: u8,
    #[serde(default)]
    pub weeks: String,
    #[serde(default)]
    pub color_index: u8,
    #[serde(default)]
    pub note: String,
    #[serde(default)]
    pub source: String,
}

impl Course {
    pub fn is_placeable(&self) -> bool {
        (1..=7).contains(&self.day)
            && (1..=12).contains(&self.start_period)
            && (1..=12).contains(&self.end_period)
            && self.start_period <= self.end_period
            && !self.name.trim().is_empty()
    }

    pub fn start_minute(&self) -> Option<u16> {
        period_start_minute(self.start_period)
    }

    pub fn end_minute(&self) -> Option<u16> {
        period_end_minute(self.end_period)
    }
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "camelCase")]
pub struct Exam {
    #[serde(default)]
    pub id: String,
    #[serde(default)]
    pub name: String,
    #[serde(default)]
    pub date: String,
    #[serde(default)]
    pub start_time: String,
    #[serde(default)]
    pub end_time: String,
    #[serde(default)]
    pub raw_time: String,
    #[serde(default)]
    pub room: String,
    #[serde(default)]
    pub seat: String,
    #[serde(default)]
    pub kind: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "camelCase")]
pub struct Grade {
    #[serde(default)]
    pub id: String,
    #[serde(default)]
    pub name: String,
    #[serde(default)]
    pub score: String,
    #[serde(default)]
    pub credit: String,
    #[serde(default)]
    pub point: String,
    #[serde(default)]
    pub kind: String,
    #[serde(default)]
    pub term: String,
}

pub fn hm_to_minute(hm: &str) -> Option<u16> {
    let mut parts = hm.trim().split(':');
    let h: u16 = parts.next()?.parse().ok()?;
    let m: u16 = parts.next()?.parse().ok()?;
    if h > 23 || m > 59 || parts.next().is_some() {
        return None;
    }
    Some(h * 60 + m)
}

pub fn period_start_minute(period: u8) -> Option<u16> {
    if !(1..=12).contains(&period) {
        return None;
    }
    hm_to_minute(PERIOD_START[(period - 1) as usize])
}

pub fn period_end_minute(period: u8) -> Option<u16> {
    if !(1..=12).contains(&period) {
        return None;
    }
    hm_to_minute(PERIOD_END[(period - 1) as usize])
}

pub fn period_label(start: u8, end: u8) -> String {
    if end > start {
        format!("第{start}-{end}节")
    } else {
        format!("第{start}节")
    }
}

/// Stable, deterministic color slot derived from the course name.
pub fn color_for_name(name: &str) -> u8 {
    let mut hash: u64 = 0xcbf29ce484222325;
    for byte in name.trim().bytes() {
        hash ^= byte as u64;
        hash = hash.wrapping_mul(0x100000001b3);
    }
    (hash % COLOR_COUNT as u64) as u8
}

pub fn normalize_spaces(input: &str) -> String {
    input.split_whitespace().collect::<Vec<_>>().join(" ")
}

/// Convert full-width digits, punctuation and common separators to ASCII forms.
pub fn normalize_wide(input: &str) -> String {
    let mut out = String::with_capacity(input.len());
    for ch in input.chars() {
        let mapped = match ch {
            '０'..='９' => char::from_u32(ch as u32 - '０' as u32 + '0' as u32).unwrap_or(ch),
            '，' | '、' | '；' => ',',
            '（' => '(',
            '）' => ')',
            '：' => ':',
            '－' | '—' | '–' | '〜' | '～' | '至' => '-',
            '　' => ' ',
            _ => ch,
        };
        out.push(mapped);
    }
    out
}

/// Parse a JWC-style week specification into concrete week numbers (1..=60).
/// An empty or unparseable spec returns `None`, which callers treat as "every week".
pub fn parse_weeks(spec: &str) -> Option<HashSet<u8>> {
    let cleaned = normalize_wide(spec);
    if cleaned.trim().is_empty() {
        return None;
    }
    let num_re = regex::Regex::new(r"\d+").ok()?;
    let mut weeks = HashSet::new();
    for raw in cleaned.split(',') {
        let token = raw.trim();
        if token.is_empty() {
            continue;
        }
        let parity = if token.contains('单') {
            1
        } else if token.contains('双') {
            2
        } else {
            0
        };
        let nums: Vec<u32> = num_re
            .find_iter(token)
            .filter_map(|m| m.as_str().parse::<u32>().ok())
            .collect();
        if nums.is_empty() {
            continue;
        }
        let mut a = nums[0];
        let mut b = nums.get(1).copied().unwrap_or(a);
        if b < a {
            std::mem::swap(&mut a, &mut b);
        }
        let a = a.clamp(1, 60);
        let b = b.clamp(1, 60);
        for w in a..=b {
            if parity == 1 && w % 2 == 0 {
                continue;
            }
            if parity == 2 && w % 2 == 1 {
                continue;
            }
            weeks.insert(w as u8);
        }
    }
    if weeks.is_empty() {
        None
    } else {
        Some(weeks)
    }
}

pub fn course_active_in_week(course: &Course, week: u32) -> bool {
    if !(1..=60).contains(&week) {
        return false;
    }
    match parse_weeks(&course.weeks) {
        Some(set) => set.contains(&(week as u8)),
        None => true,
    }
}

/// Human-friendly week text: `1-16周(单)` rather than raw JWC spacing.
pub fn display_weeks(spec: &str) -> String {
    let cleaned = normalize_wide(spec).trim().to_string();
    if cleaned.is_empty() {
        return "每周".to_string();
    }
    let parts: Vec<String> = cleaned
        .split(',')
        .map(|p| p.trim())
        .filter(|p| !p.is_empty())
        .map(|p| {
            let p = p.replace(' ', "");
            if p.contains('周') {
                p
            } else {
                format!("{p}周")
            }
        })
        .collect();
    if parts.is_empty() {
        "每周".to_string()
    } else {
        parts.join("、")
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn parses_plain_and_parity_weeks() {
        let odd = parse_weeks("1-16周(单)").unwrap();
        assert!(odd.contains(&1));
        assert!(!odd.contains(&2));
        assert!(odd.contains(&15));
        let mixed = parse_weeks("1-4周, 6-8周(双), 10周").unwrap();
        for w in [1, 2, 3, 4, 6, 8, 10] {
            assert!(mixed.contains(&w), "missing week {w}");
        }
        assert!(!mixed.contains(&5));
        assert!(!mixed.contains(&7));
    }

    #[test]
    fn empty_spec_means_every_week() {
        assert!(parse_weeks("").is_none());
        let course = Course {
            name: "测试".into(),
            day: 1,
            start_period: 1,
            end_period: 2,
            ..Default::default()
        };
        assert!(course_active_in_week(&course, 30));
    }

    #[test]
    fn color_hash_is_stable_and_bounded() {
        let a = color_for_name("计算机网络技术");
        let b = color_for_name("计算机网络技术");
        assert_eq!(a, b);
        assert!(a < COLOR_COUNT);
    }

    #[test]
    fn period_times_match_school_schedule() {
        assert_eq!(period_start_minute(1), Some(8 * 60 + 20));
        assert_eq!(period_end_minute(12), Some(21 * 60 + 40));
        assert_eq!(hm_to_minute("12:15"), Some(12 * 60 + 15));
    }
}
