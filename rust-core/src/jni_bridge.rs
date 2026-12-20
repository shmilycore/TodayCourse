use jni::objects::{JObject, JString};
use jni::sys::{jint, jstring};
use jni::JNIEnv;

fn read_string(env: &mut JNIEnv, value: &JString) -> Option<String> {
    env.get_string(value).ok().map(|s| s.into())
}

fn new_string(env: &mut JNIEnv, value: &str) -> jstring {
    env.new_string(value)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_parseTimetable<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    payload: JString<'local>,
) -> jstring {
    let Some(input) = read_string(&mut env, &payload) else {
        return new_string(&mut env, &crate::json_error("无法读取课表响应"));
    };
    let out = crate::jwc::parse_timetable(&input);
    new_string(&mut env, &out)
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_parseExams<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    payload: JString<'local>,
) -> jstring {
    let Some(input) = read_string(&mut env, &payload) else {
        return new_string(&mut env, &crate::json_error("无法读取考试响应"));
    };
    let out = crate::jwc::parse_exams(&input);
    new_string(&mut env, &out)
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_parseGrades<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    payload: JString<'local>,
) -> jstring {
    let Some(input) = read_string(&mut env, &payload) else {
        return new_string(&mut env, &crate::json_error("无法读取成绩响应"));
    };
    let out = crate::jwc::parse_grades(&input);
    new_string(&mut env, &out)
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_parseCasForm<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    html: JString<'local>,
) -> jstring {
    let Some(input) = read_string(&mut env, &html) else {
        return new_string(&mut env, &crate::json_error("无法读取登录页面"));
    };
    let out = crate::cas::parse_cas_form(&input);
    new_string(&mut env, &out)
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_classifyLoginResponse<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    html: JString<'local>,
    final_url: JString<'local>,
) -> jstring {
    let Some(html_text) = read_string(&mut env, &html) else {
        return new_string(&mut env, &crate::json_error("无法读取登录结果"));
    };
    let Some(url_text) = read_string(&mut env, &final_url) else {
        return new_string(&mut env, &crate::json_error("无法读取登录地址"));
    };
    let out = crate::cas::classify_login_response(&html_text, &url_text);
    new_string(&mut env, &out)
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_gradeInsights<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    grades_json: JString<'local>,
) -> jstring {
    let Some(input) = read_string(&mut env, &grades_json) else {
        return new_string(&mut env, &crate::json_error("无法读取成绩数据"));
    };
    let out = crate::jwc::grade_insights(&input);
    new_string(&mut env, &out)
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_scheduleSnapshot<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    courses_json: JString<'local>,
    term_start: JString<'local>,
    today_iso: JString<'local>,
    now_minutes: jint,
    viewed_monday: JString<'local>,
) -> jstring {
    let Some(courses) = read_string(&mut env, &courses_json) else {
        return new_string(&mut env, &crate::json_error("无法读取课表数据"));
    };
    let Some(term_start_text) = read_string(&mut env, &term_start) else {
        return new_string(&mut env, &crate::json_error("无法读取开学日期"));
    };
    let Some(today) = read_string(&mut env, &today_iso) else {
        return new_string(&mut env, &crate::json_error("无法读取当前时间"));
    };
    let Some(viewed) = read_string(&mut env, &viewed_monday) else {
        return new_string(&mut env, &crate::json_error("无法读取周次"));
    };
    let out = crate::schedule::schedule_snapshot(
        &courses,
        &term_start_text,
        &today,
        now_minutes,
        &viewed,
    );
    new_string(&mut env, &out)
}

#[no_mangle]
pub extern "system" fn Java_com_todaycourse_app_core_NativeCore_defaultTermStart<'local>(
    mut env: JNIEnv<'local>,
    _this: JObject<'local>,
    today_iso: JString<'local>,
) -> jstring {
    let Some(today) = read_string(&mut env, &today_iso) else {
        return new_string(&mut env, &crate::json_error("无法读取当前日期"));
    };
    let out = crate::weeks::default_term_start_str(&today);
    new_string(&mut env, &out)
}
