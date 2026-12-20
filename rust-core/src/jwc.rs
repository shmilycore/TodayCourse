use crate::model::{
    color_for_name, display_weeks, normalize_spaces, normalize_wide, Course, Exam, Grade,
};
use regex::Regex;
use serde_json::{json, Value};

fn scalar_to_string(value: &Value) -> String {
    match value {
        Value::String(s) => s.trim().to_string(),
        Value::Number(n) => {
            if let Some(i) = n.as_i64() {
                i.to_string()
            } else if let Some(u) = n.as_u64() {
                u.to_string()
            } else if let Some(f) = n.as_f64() {
                if (f.fract()).abs() < f64::EPSILON {
                    format!("{f:.0}")
                } else {
                    f.to_string()
                }
            } else {
                String::new()
            }
        }
        Value::Bool(b) => b.to_string(),
        _ => String::new(),
    }
}

fn pick(obj: &Value, keys: &[&str]) -> String {
    for key in keys {
        if let Some(value) = obj.get(*key) {
            let text = scalar_to_string(value);
            if !text.is_empty() {
                return text;
            }
        }
    }
    String::new()
}

fn extract_items<'a>(value: &'a Value, keys: &[&str]) -> Vec<&'a Value> {
    match value {
        Value::Array(items) => items.iter().collect(),
        Value::Object(map) => {
            for key in keys {
                if let Some(Value::Array(items)) = map.get(*key) {
                    return items.iter().collect();
                }
            }
            Vec::new()
        }
        _ => Vec::new(),
    }
}

fn parse_day(obj: &Value) -> u8 {
    let raw = pick(obj, &["xqj", "day", "weekday"]);
    if let Ok(day) = raw.trim().parse::<i32>() {
        if (1..=7).contains(&day) {
            return day as u8;
        }
    }
    let name = pick(obj, &["xqjmc", "dayName"]);
    const NAMES: [(&str, u8); 14] = [
        ("星期一", 1),
        ("周一", 1),
        ("星期二", 2),
        ("周二", 2),
        ("星期三", 3),
        ("周三", 3),
        ("星期四", 4),
        ("周四", 4),
        ("星期五", 5),
        ("周五", 5),
        ("星期六", 6),
        ("周六", 6),
        ("星期日", 7),
        ("周日", 7),
    ];
    for (needle, day) in NAMES {
        if name.contains(needle) {
            return day;
        }
    }
    if name.contains("星期天") || name.contains("周天") {
        return 7;
    }
    0
}

fn parse_periods(obj: &Value) -> Option<(u8, u8)> {
    let raw = pick(obj, &["jcs", "jc", "jcsms", "period", "periods"]);
    if raw.is_empty() {
        return None;
    }
    let cleaned = normalize_wide(&raw);
    let re = Regex::new(r"(\d{1,2})\s*(?:-\s*(\d{1,2}))?").ok()?;
    let caps = re.captures(&cleaned)?;
    let mut start: i32 = caps.get(1)?.as_str().parse().ok()?;
    let mut end: i32 = caps
        .get(2)
        .and_then(|m| m.as_str().parse().ok())
        .unwrap_or(start);
    if !(1..=12).contains(&start) || !(1..=12).contains(&end) {
        return None;
    }
    if end < start {
        std::mem::swap(&mut start, &mut end);
    }
    Some((start as u8, end as u8))
}

pub fn parse_timetable(payload: &str) -> String {
    let value: Value = match serde_json::from_str(payload.trim()) {
        Ok(v) => v,
        Err(_) => {
            return json!({
                "ok": false,
                "courses": [],
                "message": "教务返回的不是有效课表数据，登录状态可能已失效"
            })
            .to_string();
        }
    };

    let mut items = extract_items(&value, &["kbList"]);
    if items.is_empty() {
        items = extract_items(&value, &["sjkList", "data", "items", "rows"]);
    }

    let mut courses: Vec<Course> = Vec::new();
    let mut seen = std::collections::HashSet::new();
    let mut skipped = 0usize;

    for item in items {
        if !item.is_object() {
            continue;
        }
        let name = pick(item, &["kcmc", "name", "courseName"]);
        if name.is_empty() {
            continue;
        }
        let day = parse_day(item);
        let Some((start, end)) = parse_periods(item) else {
            skipped += 1;
            continue;
        };
        if day == 0 {
            skipped += 1;
            continue;
        }
        let teacher = normalize_spaces(&pick(item, &["xm", "teacher", "jsxm"]));
        let room = normalize_spaces(&pick(item, &["cdmc", "room", "classroom"]));
        let weeks_raw = pick(item, &["zcd", "weeks", "weekSpec"]);
        let dedupe_key = format!("{name}|{day}|{start}|{end}|{weeks_raw}|{room}|{teacher}");
        if !seen.insert(dedupe_key) {
            continue;
        }
        let id = format!("jwc-{:03}", courses.len() + 1);
        courses.push(Course {
            id,
            color_index: color_for_name(&name),
            name: normalize_spaces(&name),
            teacher,
            room,
            day,
            start_period: start,
            end_period: end,
            weeks: display_weeks(&weeks_raw),
            note: String::new(),
            source: "sync".to_string(),
        });
    }

    if courses.is_empty() {
        return json!({
            "ok": false,
            "courses": [],
            "message": if skipped > 0 {
                "课表里有课程，但没有可用的上课时间"
            } else {
                "没有读到课程，请确认已选课或稍后再同步"
            }
        })
        .to_string();
    }

    json!({
        "ok": true,
        "courses": courses,
        "message": if skipped > 0 { format!("已导入 {} 门课程，另有 {} 条记录缺少时间已跳过", courses.len(), skipped) } else { String::new() }
    })
    .to_string()
}

/// Parse a date/time expression from JWC into date + start/end times.
pub fn parse_exam_time(raw: &str) -> (String, String, String) {
    let cleaned = normalize_wide(raw)
        .replace(['年', '月'], "-")
        .replace('日', " ")
        .replace('/', "-")
        .replace('T', " ");
    let date_re = Regex::new(r"(\d{4})\s*-\s*(\d{1,2})\s*-\s*(\d{1,2})").unwrap();
    let Some(caps) = date_re.captures(&cleaned) else {
        return (String::new(), String::new(), String::new());
    };
    let year: i32 = caps[1].parse().unwrap_or(0);
    let month: u32 = caps[2].parse().unwrap_or(0);
    let day: u32 = caps[3].parse().unwrap_or(0);
    let date = chrono::NaiveDate::from_ymd_opt(year, month, day);
    let date_text = match date {
        Some(d) => d.format("%Y-%m-%d").to_string(),
        None => String::new(),
    };
    let suffix = &cleaned[caps.get(0).unwrap().end()..];
    let time_re =
        Regex::new(r"(\d{1,2})\s*:\s*(\d{2})\s*(?:[-~至到]\s*(\d{1,2})\s*:\s*(\d{2}))?").unwrap();
    let mut start_time = String::new();
    let mut end_time = String::new();
    if let Some(tc) = time_re.captures(suffix) {
        let sh: u32 = tc[1].parse().unwrap_or(99);
        let sm: u32 = tc[2].parse().unwrap_or(99);
        if sh < 24 && sm < 60 {
            start_time = format!("{sh:02}:{sm:02}");
        }
        if let (Some(eh), Some(em)) = (tc.get(3), tc.get(4)) {
            let eh: u32 = eh.as_str().parse().unwrap_or(99);
            let em: u32 = em.as_str().parse().unwrap_or(99);
            if eh < 24 && em < 60 {
                end_time = format!("{eh:02}:{em:02}");
            }
        }
    }
    (date_text, start_time, end_time)
}

pub fn parse_exams(payload: &str) -> String {
    let value: Value = match serde_json::from_str(payload.trim()) {
        Ok(v) => v,
        Err(_) => {
            return json!({
                "ok": false,
                "exams": [],
                "message": "教务返回的不是有效考试数据，登录状态可能已失效"
            })
            .to_string();
        }
    };
    let items = extract_items(&value, &["items", "data", "rows"]);
    let mut exams: Vec<Exam> = Vec::new();
    let mut seen = std::collections::HashSet::new();
    for item in items {
        if !item.is_object() {
            continue;
        }
        let name = normalize_spaces(&pick(item, &["kcmc", "name"]));
        if name.is_empty() {
            continue;
        }
        let raw_time = normalize_spaces(&pick(
            item,
            &["kssj", "kssjms", "ksrq", "ksrqms", "examTime", "ksjxsj"],
        ));
        let (date, start_time, end_time) = parse_exam_time(&raw_time);
        let room = normalize_spaces(&pick(item, &["cdmc", "ksdd", "room"]));
        let seat = normalize_spaces(&pick(item, &["zwh", "zw", "seat"]));
        let kind = normalize_spaces(&pick(item, &["ksfsmc", "ksfs", "type"]));
        let key = format!("{name}|{date}|{start_time}|{room}");
        if !seen.insert(key) {
            continue;
        }
        let id = format!("exam-{:03}", exams.len() + 1);
        exams.push(Exam {
            id,
            name,
            date,
            start_time,
            end_time,
            raw_time,
            room,
            seat,
            kind,
        });
    }
    if exams.is_empty() {
        return json!({
            "ok": false,
            "exams": [],
            "message": "没有读到考试安排，这门学期可能还没有排考"
        })
        .to_string();
    }
    json!({ "ok": true, "exams": exams, "message": "" }).to_string()
}

pub fn parse_grades(payload: &str) -> String {
    let value: Value = match serde_json::from_str(payload.trim()) {
        Ok(v) => v,
        Err(_) => {
            return json!({
                "ok": false,
                "grades": [],
                "message": "教务返回的不是有效成绩数据，登录状态可能已失效"
            })
            .to_string();
        }
    };
    let items = extract_items(&value, &["items", "data", "rows"]);
    let mut grades: Vec<Grade> = Vec::new();
    let mut seen = std::collections::HashSet::new();
    for item in items {
        if !item.is_object() {
            continue;
        }
        let name = normalize_spaces(&pick(item, &["kcmc", "name"]));
        if name.is_empty() {
            continue;
        }
        let score = normalize_spaces(&pick(item, &["cj", "zzcj", "cjfx", "score"]));
        let credit = pick(item, &["xf", "credit"]);
        let point = pick(item, &["jd", "point"]);
        let kind = normalize_spaces(&pick(item, &["ksxz", "khfsmc", "kind"]));
        let term = normalize_spaces(&pick(item, &["xqmmc", "xnm", "term"]));
        if score.is_empty() && credit.is_empty() && point.is_empty() {
            continue;
        }
        let key = format!("{name}|{term}|{kind}");
        if !seen.insert(key) {
            continue;
        }
        let id = format!("grade-{:03}", grades.len() + 1);
        grades.push(Grade {
            id,
            name,
            score,
            credit,
            point,
            kind,
            term,
        });
    }
    if grades.is_empty() {
        return json!({
            "ok": false,
            "grades": [],
            "message": "还没有读到成绩，教务可能尚未发布"
        })
        .to_string();
    }
    json!({ "ok": true, "grades": grades, "message": "" }).to_string()
}

fn parse_f64(text: &str) -> Option<f64> {
    let cleaned = text.trim().trim_end_matches("分").trim();
    cleaned.parse::<f64>().ok().filter(|v| v.is_finite())
}

fn round2(value: f64) -> f64 {
    (value * 100.0).round() / 100.0
}

fn pass_state(score_text: &str, numeric: Option<f64>) -> Option<bool> {
    if let Some(n) = numeric {
        return Some(n >= 60.0);
    }
    let s = score_text.trim();
    if s.is_empty() {
        return None;
    }
    if s.contains("不及格")
        || s.contains("未通过")
        || s.contains("不合格")
        || s.eq_ignore_ascii_case("fail")
    {
        return Some(false);
    }
    if s.contains("优秀")
        || s.contains("良好")
        || s.contains("中等")
        || s.contains("及格")
        || s.contains("合格")
        || s.contains("通过")
        || s.eq_ignore_ascii_case("pass")
    {
        return Some(true);
    }
    None
}

/// Aggregate local grades for the summary card and distribution strip.
pub fn grade_insights(grades_json: &str) -> String {
    let value: Value = match serde_json::from_str(grades_json) {
        Ok(v) => v,
        Err(_) => {
            return json!({
                "ok": false, "message": "成绩数据格式不正确",
                "count": 0, "numericCount": 0, "weightedAverage": null,
                "simpleAverage": null, "averagePoint": null,
                "totalCredits": 0.0, "passedCredits": 0.0,
                "passedCount": 0, "failedCount": 0,
                "distribution": []
            })
            .to_string();
        }
    };
    let items = match value {
        Value::Array(items) => items,
        Value::Object(mut map) => match map.remove("grades") {
            Some(Value::Array(items)) => items,
            _ => Vec::new(),
        },
        _ => Vec::new(),
    };
    let grades: Vec<Grade> = items
        .into_iter()
        .filter_map(|v| serde_json::from_value::<Grade>(v).ok())
        .collect();

    let mut numeric_count = 0usize;
    let mut score_sum = 0.0f64;
    let mut score_credit_sum = 0.0f64;
    let mut credit_for_numeric = 0.0f64;
    let mut point_credit_sum = 0.0f64;
    let mut credit_for_point = 0.0f64;
    let mut total_credits = 0.0f64;
    let mut passed_credits = 0.0f64;
    let mut passed_count = 0usize;
    let mut failed_count = 0usize;
    let mut buckets = [0usize; 5]; // 90+, 80-89, 70-79, 60-69, <60

    for grade in &grades {
        let credit = parse_f64(&grade.credit).unwrap_or(0.0).max(0.0);
        total_credits += credit;
        let numeric = parse_f64(&grade.score);
        if let Some(score) = numeric {
            numeric_count += 1;
            score_sum += score;
            if credit > 0.0 {
                score_credit_sum += score * credit;
                credit_for_numeric += credit;
            }
            if score >= 90.0 {
                buckets[0] += 1;
            } else if score >= 80.0 {
                buckets[1] += 1;
            } else if score >= 70.0 {
                buckets[2] += 1;
            } else if score >= 60.0 {
                buckets[3] += 1;
            } else {
                buckets[4] += 1;
            }
        }
        if let Some(state) = pass_state(&grade.score, numeric) {
            if state {
                passed_count += 1;
                passed_credits += credit;
            } else {
                failed_count += 1;
            }
        }
        if let Some(point) = parse_f64(&grade.point) {
            if credit > 0.0 {
                point_credit_sum += point * credit;
                credit_for_point += credit;
            }
        }
    }

    let weighted = if credit_for_numeric > 0.0 {
        Some(round2(score_credit_sum / credit_for_numeric))
    } else {
        None
    };
    let simple = if numeric_count > 0 {
        Some(round2(score_sum / numeric_count as f64))
    } else {
        None
    };
    let average_point = if credit_for_point > 0.0 {
        Some(round2(point_credit_sum / credit_for_point))
    } else if !grades.is_empty() {
        // fall back to unweighted point average when credits are unavailable
        let points: Vec<f64> = grades.iter().filter_map(|g| parse_f64(&g.point)).collect();
        if points.is_empty() {
            None
        } else {
            Some(round2(points.iter().sum::<f64>() / points.len() as f64))
        }
    } else {
        None
    };

    let distribution = vec![
        json!({"label": "90+", "count": buckets[0]}),
        json!({"label": "80–89", "count": buckets[1]}),
        json!({"label": "70–79", "count": buckets[2]}),
        json!({"label": "60–69", "count": buckets[3]}),
        json!({"label": "<60", "count": buckets[4]}),
    ];

    json!({
        "ok": true,
        "message": "",
        "count": grades.len(),
        "numericCount": numeric_count,
        "weightedAverage": weighted,
        "simpleAverage": simple,
        "averagePoint": average_point,
        "totalCredits": round2(total_credits),
        "passedCredits": round2(passed_credits),
        "passedCount": passed_count,
        "failedCount": failed_count,
        "distribution": distribution
    })
    .to_string()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn parses_jwc_timetable_payload() {
        let payload = json!({
            "kbList": [
                {
                    "kcmc": " 计算机网络技术 ", "xqj": "1", "jcs": "1-2节",
                    "zcd": "1-16周(单)", "cdmc": "笃行楼T2-C211", "xm": "韦老师"
                },
                {
                    "kcmc": "数据库原理", "xqjmc": "星期三", "jcs": "5-6节",
                    "zcd": "2-16周(双)", "cdmc": "", "xm": "陈老师"
                },
                { "kcmc": " 计算机网络技术 ", "xqj": "1", "jcs": "1-2节", "zcd": "1-16周(单)", "cdmc": "笃行楼T2-C211", "xm": "韦老师" },
                { "kcmc": " 计算机网络技术 ", "xqj": "1", "jcs": "1-2节", "zcd": "1-16周(单)", "cdmc": "笃行楼T2-C211", "xm": "韦老师" },
                { "kcmc": "时间待定", "xqj": "2", "jcs": "", "zcd": "1-16周" }
            ]
        })
        .to_string();
        let result: Value = serde_json::from_str(&parse_timetable(&payload)).unwrap();
        assert_eq!(result["ok"], true);
        let courses = result["courses"].as_array().unwrap();
        assert_eq!(courses.len(), 2);
        assert_eq!(courses[0]["name"], "计算机网络技术");
        assert_eq!(courses[0]["day"], 1);
        assert_eq!(courses[0]["startPeriod"], 1);
        assert_eq!(courses[0]["endPeriod"], 2);
        assert_eq!(courses[0]["weeks"], "1-16周(单)");
        assert_eq!(courses[1]["day"], 3);
        assert_eq!(courses[1]["startPeriod"], 5);
    }

    #[test]
    fn parses_exam_time_variants() {
        assert_eq!(
            parse_exam_time("2026年12月30日 09:00-11:00"),
            ("2026-12-30".into(), "09:00".into(), "11:00".into())
        );
        assert_eq!(
            parse_exam_time("2026-12-31 14:30~16:30"),
            ("2026-12-31".into(), "14:30".into(), "16:30".into())
        );
        assert_eq!(
            parse_exam_time("2027/01/05 08:15"),
            ("2027-01-05".into(), "08:15".into(), "".into())
        );
        assert_eq!(
            parse_exam_time("时间待定"),
            ("".into(), "".into(), "".into())
        );
    }

    #[test]
    fn parses_exams_and_dedupes() {
        let payload = json!({
            "items": [
                {"kcmc": "高等数学", "kssj": "2026-12-30 09:00-11:00", "cdmc": "T2-101", "zwh": "12", "ksfsmc": "闭卷"},
                {"kcmc": "高等数学", "kssj": "2026-12-30 09:00-11:00", "cdmc": "T2-101"},
                {"kcmc": "大学英语", "kssj": "2027年1月5日 14:30-16:30", "cdmc": "T1-203", "zwh": "", "ksfsmc": "闭卷"}
            ]
        })
        .to_string();
        let result: Value = serde_json::from_str(&parse_exams(&payload)).unwrap();
        assert_eq!(result["ok"], true);
        let exams = result["exams"].as_array().unwrap();
        assert_eq!(exams.len(), 2);
        assert_eq!(exams[0]["date"], "2026-12-30");
        assert_eq!(exams[0]["startTime"], "09:00");
        assert_eq!(exams[0]["endTime"], "11:00");
        assert_eq!(exams[0]["seat"], "12");
    }

    #[test]
    fn parses_grades_and_computes_insights() {
        let payload = json!({
            "items": [
                {"kcmc": "计算机网络", "cj": "92", "xf": "4", "jd": "4.2", "ksxz": "考试", "xqmmc": "秋"},
                {"kcmc": "体育", "cj": "良好", "xf": "2", "jd": "3.3", "ksxz": "考查", "xqmmc": "秋"},
                {"kcmc": "高等数学", "cj": "55", "xf": "5", "jd": "0", "ksxz": "考试", "xqmmc": "秋"}
            ]
        })
        .to_string();
        let parsed: Value = serde_json::from_str(&parse_grades(&payload)).unwrap();
        assert_eq!(parsed["ok"], true);
        assert_eq!(parsed["grades"].as_array().unwrap().len(), 3);
        let grades_json = parsed["grades"].to_string();
        let insights: Value = serde_json::from_str(&grade_insights(&grades_json)).unwrap();
        assert_eq!(insights["count"], 3);
        assert_eq!(insights["numericCount"], 2);
        // weighted numeric average: (92*4 + 55*5) / 9 = 71.444 -> 71.44
        assert_eq!(insights["weightedAverage"], 71.44);
        assert_eq!(insights["failedCount"], 1);
        assert_eq!(insights["passedCount"], 2);
        assert_eq!(insights["passedCredits"], 6.0);
        assert_eq!(insights["distribution"][0]["count"], 1);
        assert_eq!(insights["distribution"][4]["count"], 1);
    }
}
