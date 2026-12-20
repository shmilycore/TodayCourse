use crate::model::{course_active_in_week, period_label, Course, PERIOD_END, PERIOD_START};
use crate::weeks::{date_key, day_index, monday_of, parse_date, week_dates, week_label, week_of};
use chrono::{Duration, NaiveDate};
use serde_json::{json, Value};

fn empty_snapshot(message: &str) -> String {
    json!({
        "ok": false,
        "message": message,
        "currentWeek": 1,
        "viewedWeek": 1,
        "thisMonday": "",
        "viewedMonday": "",
        "weekDates": [],
        "weekLabel": "",
        "isCurrentWeek": true,
        "occurrences": [],
        "live": null,
        "next": null
    })
    .to_string()
}

fn parse_courses(courses_json: &str) -> Result<Vec<Course>, String> {
    let value: Value =
        serde_json::from_str(courses_json).map_err(|_| "本地课表数据格式不正确".to_string())?;
    let list = match value {
        Value::Array(items) => items,
        Value::Object(mut map) => match map.remove("courses") {
            Some(Value::Array(items)) => items,
            _ => return Err("本地课表数据缺少课程列表".to_string()),
        },
        _ => return Err("本地课表数据格式不正确".to_string()),
    };
    let mut courses = Vec::with_capacity(list.len());
    for item in list {
        let course: Course =
            serde_json::from_value(item).map_err(|_| "本地课程记录格式不正确".to_string())?;
        if course.is_placeable() {
            courses.push(course);
        }
    }
    Ok(courses)
}

fn event_json(course: &Course, date: NaiveDate, week: u32, now_minute: Option<u16>) -> Value {
    let start_min = course.start_minute().unwrap_or(0);
    let end_min = course.end_minute().unwrap_or(0);
    let start_period = course.start_period;
    let end_period = course.end_period;
    let mut obj = json!({
        "course": course,
        "date": date_key(date),
        "day": course.day,
        "week": week,
        "startTime": PERIOD_START[(start_period - 1) as usize],
        "endTime": PERIOD_END[(end_period - 1) as usize],
        "periodLabel": period_label(start_period, end_period),
        "isToday": false,
        "isTomorrow": false
    });
    if let Some(now) = now_minute {
        if now >= start_min && now < end_min {
            let total = (end_min - start_min).max(1) as f64;
            let elapsed = (now - start_min) as f64;
            obj["minutesLeft"] = json!(end_min.saturating_sub(now));
            obj["progress"] = json!(((elapsed / total) * 1000.0).round() / 1000.0);
        } else if now < start_min {
            obj["minutesUntil"] = json!(start_min - now);
        }
    }
    obj
}

/// Build everything the timetable screen needs for one viewed week and for "now".
///
/// * `courses_json` — local course array or `{ "courses": [...] }`
/// * `term_start_iso` — Monday of teaching week 1 (`YYYY-MM-DD`)
/// * `today_iso` — local date-time; only the leading date is used
/// * `now_minutes` — minutes since local midnight (0..1439)
/// * `viewed_monday_iso` — Monday of the week being viewed; empty means this week
pub fn schedule_snapshot(
    courses_json: &str,
    term_start_iso: &str,
    today_iso: &str,
    now_minutes: i32,
    viewed_monday_iso: &str,
) -> String {
    let today = match parse_date(today_iso) {
        Some(d) => d,
        None => return empty_snapshot("无法识别当前日期"),
    };
    let term_start = parse_date(term_start_iso)
        .map(monday_of)
        .unwrap_or_else(|| crate::weeks::default_term_start(today));
    let courses = match parse_courses(courses_json) {
        Ok(c) => c,
        Err(e) => return empty_snapshot(&e),
    };

    let this_monday = monday_of(today);
    let viewed_monday = parse_date(viewed_monday_iso)
        .map(monday_of)
        .unwrap_or(this_monday);
    let current_week = week_of(today, term_start);
    let viewed_week = week_of(viewed_monday, term_start);
    let now = now_minutes.clamp(0, 1439) as u16;

    // Courses active in the viewed week.
    let mut active: Vec<&Course> = courses
        .iter()
        .filter(|c| course_active_in_week(c, viewed_week))
        .collect();
    active.sort_by_key(|c| (c.day, c.start_period, c.end_period));

    let occurrences: Vec<Value> = active
        .iter()
        .map(|c| {
            json!({
                "course": c,
                "startTime": PERIOD_START[(c.start_period - 1) as usize],
                "endTime": PERIOD_END[(c.end_period - 1) as usize]
            })
        })
        .collect();

    // Live class right now.
    let mut live: Option<Value> = None;
    let mut live_start = u16::MAX;
    for c in &courses {
        if c.day != day_index(today) || !course_active_in_week(c, current_week) {
            continue;
        }
        if let (Some(s), Some(e)) = (c.start_minute(), c.end_minute()) {
            if now >= s && now < e && s < live_start {
                live_start = s;
                live = Some(event_json(c, today, current_week, Some(now)));
            }
        }
    }
    if let Some(obj) = live.as_mut() {
        obj["state"] = json!("live");
    }

    // Next class within the next 14 days.
    let mut next: Option<Value> = None;
    'outer: for offset in 0..=14_i64 {
        let date = today + Duration::days(offset);
        let week = week_of(date, term_start);
        let mut today_courses: Vec<&Course> = courses
            .iter()
            .filter(|c| c.day == day_index(date) && course_active_in_week(c, week))
            .collect();
        today_courses.sort_by_key(|c| (c.start_period, c.end_period));
        for c in today_courses {
            let Some(s) = c.start_minute() else { continue };
            if offset == 0 && s <= now {
                continue;
            }
            let mut event = event_json(c, date, week, Some(now));
            event["isToday"] = json!(offset == 0);
            event["isTomorrow"] = json!(offset == 1);
            event["state"] = json!("next");
            event["minutesUntil"] = json!((s as i32) + (offset as i32) * 1440 - (now as i32));
            next = Some(event);
            break 'outer;
        }
    }

    json!({
        "ok": true,
        "message": "",
        "currentWeek": current_week,
        "viewedWeek": viewed_week,
        "thisMonday": date_key(this_monday),
        "viewedMonday": date_key(viewed_monday),
        "weekDates": week_dates(viewed_monday),
        "weekLabel": week_label(viewed_monday),
        "isCurrentWeek": viewed_monday == this_monday,
        "occurrences": occurrences,
        "live": live,
        "next": next
    })
    .to_string()
}

#[cfg(test)]
mod tests {
    use super::*;

    fn sample_courses() -> String {
        json!([
            {
                "id": "c1", "name": "计算机网络基础", "teacher": "韦老师", "room": "T2-C211",
                "day": 1, "startPeriod": 1, "endPeriod": 2, "weeks": "1-18周",
                "colorIndex": 1, "note": "", "source": "sync"
            },
            {
                "id": "c2", "name": "数据库应用", "teacher": "陈老师", "room": "T3-B105",
                "day": 3, "startPeriod": 5, "endPeriod": 6, "weeks": "1-16周(单)",
                "colorIndex": 2, "note": "", "source": "sync"
            },
            {
                "id": "c3", "name": "体育", "teacher": "", "room": "田径场",
                "day": 7, "startPeriod": 3, "endPeriod": 4, "weeks": "2-16周(双)",
                "colorIndex": 3, "note": "", "source": "manual"
            }
        ])
        .to_string()
    }

    #[test]
    fn snapshot_filters_viewed_week_and_finds_next() {
        // 2026-12-20 is Sunday of week 16; 10:10 local (体育 started at 10:05).
        let raw = schedule_snapshot(&sample_courses(), "2026-08-31", "2026-12-20T10:10", 610, "");
        let v: Value = serde_json::from_str(&raw).unwrap();
        assert_eq!(v["ok"], true);
        assert_eq!(v["currentWeek"], 16);
        assert_eq!(v["viewedWeek"], 16);
        assert_eq!(v["viewedMonday"], "2026-12-14");
        assert_eq!(v["weekLabel"], "12月14日 – 12月20日");
        assert_eq!(v["occurrences"].as_array().unwrap().len(), 2); // c2 is odd week only
                                                                   // Sunday 10:10 falls inside 体育 (period 3-4, 10:05-11:30, even weeks).
        assert_eq!(v["live"]["course"]["id"], "c3");
        assert_eq!(v["next"]["course"]["id"], "c1");
        assert_eq!(v["next"]["date"], "2026-12-21");
        assert_eq!(v["next"]["week"], 17);
        assert_eq!(v["next"]["startTime"], "08:20");
        assert!(v["next"]["minutesUntil"].as_i64().unwrap() > 1300);
    }

    #[test]
    fn snapshot_reports_live_class_and_progress() {
        // 2026-11-25 is Wednesday of week 13 (odd), so c2 is active and live at 14:00.
        let raw = schedule_snapshot(
            &sample_courses(),
            "2026-08-31",
            "2026-11-25T14:00",
            14 * 60,
            "",
        );
        let v: Value = serde_json::from_str(&raw).unwrap();
        assert_eq!(v["currentWeek"], 13);
        assert_eq!(v["live"]["course"]["id"], "c2");
        assert_eq!(v["live"]["state"], "live");
        assert!(v["live"]["minutesLeft"].as_i64().unwrap() > 0);
    }

    #[test]
    fn snapshot_returns_error_for_bad_courses() {
        let raw = schedule_snapshot("not json", "2026-08-31", "2026-12-20T10:00", 600, "");
        let v: Value = serde_json::from_str(&raw).unwrap();
        assert_eq!(v["ok"], false);
        assert!(!v["message"].as_str().unwrap().is_empty());
    }
}
