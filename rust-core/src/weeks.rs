use chrono::{Datelike, Duration, NaiveDate};

/// Parse a leading `YYYY-MM-DD` date from an ISO-like string.
pub fn parse_date(input: &str) -> Option<NaiveDate> {
    let trimmed = input.trim();
    if trimmed.len() < 10 {
        return None;
    }
    NaiveDate::parse_from_str(&trimmed[..10], "%Y-%m-%d").ok()
}

pub fn date_key(date: NaiveDate) -> String {
    date.format("%Y-%m-%d").to_string()
}

pub fn monday_of(date: NaiveDate) -> NaiveDate {
    date - Duration::days(date.weekday().num_days_from_monday() as i64)
}

/// Day index used by the timetable: Monday = 1 .. Sunday = 7.
pub fn day_index(date: NaiveDate) -> u8 {
    date.weekday().num_days_from_monday() as u8 + 1
}

/// Default first teaching week:
/// - August..December: the week containing September 1 of this year
/// - January: the week containing September 1 of last year (still the autumn term)
/// - February..July: the first Monday on/after March 1 of this year
pub fn default_term_start(today: NaiveDate) -> NaiveDate {
    let year = today.year();
    match today.month() {
        8..=12 => {
            let sep1 = NaiveDate::from_ymd_opt(year, 9, 1).unwrap_or(today);
            monday_of(sep1)
        }
        1 => {
            let sep1 = NaiveDate::from_ymd_opt(year - 1, 9, 1).unwrap_or(today);
            monday_of(sep1)
        }
        _ => {
            let mar1 = NaiveDate::from_ymd_opt(year, 3, 1).unwrap_or(today);
            let shift = (8 - day_index(mar1)) % 7;
            mar1 + Duration::days(shift as i64)
        }
    }
}

/// Teaching week for a date. Dates before the term start are clamped to week 1.
pub fn week_of(date: NaiveDate, term_start: NaiveDate) -> u32 {
    let start = monday_of(term_start);
    let days = (date - start).num_days();
    if days < 0 {
        1
    } else {
        (days / 7) as u32 + 1
    }
}

pub fn week_dates(monday: NaiveDate) -> Vec<String> {
    (0..7)
        .map(|offset| date_key(monday + Duration::days(offset)))
        .collect()
}

pub fn week_label(monday: NaiveDate) -> String {
    let end = monday + Duration::days(6);
    format!(
        "{}月{}日 – {}月{}日",
        monday.month(),
        monday.day(),
        end.month(),
        end.day()
    )
}

pub fn default_term_start_str(today_iso: &str) -> String {
    match parse_date(today_iso) {
        Some(date) => date_key(default_term_start(date)),
        None => date_key(default_term_start(
            NaiveDate::from_ymd_opt(2026, 12, 20).unwrap(),
        )),
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn computes_monday_and_day_index() {
        let sunday = NaiveDate::from_ymd_opt(2026, 12, 20).unwrap();
        assert_eq!(date_key(monday_of(sunday)), "2026-12-14");
        assert_eq!(day_index(sunday), 7);
        assert_eq!(day_index(NaiveDate::from_ymd_opt(2026, 12, 14).unwrap()), 1);
    }

    #[test]
    fn default_start_follows_semester_rule() {
        let dec = NaiveDate::from_ymd_opt(2026, 12, 20).unwrap();
        assert_eq!(date_key(default_term_start(dec)), "2026-08-31");
        let apr = NaiveDate::from_ymd_opt(2026, 4, 10).unwrap();
        // 2026-03-01 is a Sunday, so the first Monday is 2026-03-02.
        assert_eq!(date_key(default_term_start(apr)), "2026-03-02");
        let jan = NaiveDate::from_ymd_opt(2027, 1, 8).unwrap();
        assert_eq!(date_key(default_term_start(jan)), "2026-08-31");
    }

    #[test]
    fn week_number_clamps_and_counts() {
        let start = NaiveDate::from_ymd_opt(2026, 8, 31).unwrap();
        assert_eq!(
            week_of(NaiveDate::from_ymd_opt(2026, 8, 20).unwrap(), start),
            1
        );
        assert_eq!(week_of(start, start), 1);
        assert_eq!(
            week_of(NaiveDate::from_ymd_opt(2026, 9, 7).unwrap(), start),
            2
        );
        assert_eq!(
            week_of(NaiveDate::from_ymd_opt(2026, 12, 20).unwrap(), start),
            16
        );
    }
}
