use regex::Regex;
use serde_json::{json, Map, Value};
use std::collections::HashMap;

fn fields_to_json(fields: Vec<(String, String)>) -> Value {
    let mut map = Map::new();
    for (k, v) in fields {
        map.insert(k, Value::String(v));
    }
    Value::Object(map)
}

fn html_unescape(input: &str) -> String {
    input
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&#x27;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&nbsp;", " ")
}

fn parse_attrs(fragment: &str) -> HashMap<String, String> {
    let re = Regex::new(
        r#"(?is)([a-zA-Z_:][-a-zA-Z0-9_:.]*)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'=<>`]+))"#,
    )
    .unwrap();
    let mut map = HashMap::new();
    for caps in re.captures_iter(fragment) {
        let key = caps[1].to_ascii_lowercase();
        let value = caps
            .get(2)
            .or_else(|| caps.get(3))
            .or_else(|| caps.get(4))
            .map(|m| html_unescape(m.as_str()).trim().to_string())
            .unwrap_or_default();
        map.insert(key, value);
    }
    map
}

/// CAS login pages hide `execution`, `lt`, `dllt`, `rmShown` and friends in inputs.
/// Returns the first form that contains an execution field, or the first form otherwise.
fn extract_form(html: &str) -> Option<(String, Vec<(String, String)>)> {
    let form_re = Regex::new(r#"(?is)<form\b([^>]*)>(.*?)</form>"#).unwrap();
    let input_re = Regex::new(r#"(?is)<input\b([^>]*)>"#).unwrap();
    let mut fallback: Option<(String, Vec<(String, String)>)> = None;

    for caps in form_re.captures_iter(html) {
        let form_attrs = parse_attrs(&caps[1]);
        let action = form_attrs.get("action").cloned().unwrap_or_default();
        let body = &caps[2];
        let mut fields: Vec<(String, String)> = Vec::new();
        let mut has_execution = false;
        for input in input_re.captures_iter(body) {
            let attrs = parse_attrs(&input[1]);
            let Some(name) = attrs.get("name").filter(|n| !n.is_empty()).cloned() else {
                continue;
            };
            let kind = attrs
                .get("type")
                .map(|t| t.to_ascii_lowercase())
                .unwrap_or_else(|| "text".to_string());
            if matches!(kind.as_str(), "submit" | "button" | "reset" | "image") {
                continue;
            }
            if name.eq_ignore_ascii_case("execution") {
                has_execution = true;
            }
            fields.push((name, attrs.get("value").cloned().unwrap_or_default()));
        }
        if has_execution {
            return Some((action, fields));
        }
        if fallback.is_none() {
            fallback = Some((action, fields));
        }
    }
    fallback
}

fn captcha_visible(html: &str) -> bool {
    let div_re =
        Regex::new(r#"(?is)<div\b([^>]*\bid\s*=\s*["'](?:cpatchaDiv|hidenCaptchaDiv)["'][^>]*)>"#)
            .unwrap();
    let mut saw_captcha_div = false;
    for caps in div_re.captures_iter(html) {
        saw_captcha_div = true;
        let compact: String = caps[1]
            .chars()
            .filter(|c| !c.is_whitespace())
            .collect::<String>()
            .to_ascii_lowercase();
        if !compact.contains("display:none") {
            return true;
        }
    }
    if saw_captcha_div {
        return false;
    }
    // Some CAS variants show a captcha input directly when required.
    let input_re =
        Regex::new(r#"(?is)<input\b[^>]*name\s*=\s*["'](?:captcha|captchaResponse)["'][^>]*>"#)
            .unwrap();
    for m in input_re.find_iter(html) {
        let tag = m.as_str().to_ascii_lowercase();
        if !tag.contains("type=\"hidden\"") && !tag.contains("type='hidden'") {
            return true;
        }
    }
    false
}

/// Inspect the login form HTML returned by the school's CAS server.
pub fn parse_cas_form(html: &str) -> String {
    let Some((action, fields)) = extract_form(html) else {
        return json!({
            "ok": false,
            "action": "",
            "fields": {},
            "hasExecution": false,
            "hasCaptcha": false,
            "message": "统一身份认证页面里没有找到登录表单"
        })
        .to_string();
    };
    let has_execution = fields
        .iter()
        .any(|(name, _)| name.eq_ignore_ascii_case("execution"));
    let field_values = fields_to_json(fields);
    if !has_execution {
        return json!({
            "ok": false,
            "action": html_unescape(&action),
            "fields": field_values,
            "hasExecution": false,
            "hasCaptcha": captcha_visible(html),
            "message": "统一身份认证页面没有返回 execution 字段，页面结构可能已更新"
        })
        .to_string();
    }
    json!({
        "ok": true,
        "action": html_unescape(&action),
        "fields": field_values,
        "hasExecution": true,
        "hasCaptcha": captcha_visible(html),
        "message": ""
    })
    .to_string()
}

/// Classify the response after submitting the CAS form.
pub fn classify_login_response(html: &str, final_url: &str) -> String {
    let lower_html = html.to_lowercase();
    let lower_url = final_url.to_lowercase();

    let invalid_markers = [
        "用户名或密码有误",
        "用户名或密码错误",
        "账号或密码",
        "密码错误",
        "您提供的用户名或者密码有误",
        "passworderror",
        "autherror",
        "invalid credentials",
    ];
    if invalid_markers
        .iter()
        .any(|marker| html.contains(marker) || lower_html.contains(&marker.to_lowercase()))
    {
        return json!({
            "status": "invalid",
            "message": "学号或密码不正确，请核对后重试"
        })
        .to_string();
    }

    if captcha_visible(html) || html.contains("请输入验证码") || lower_html.contains("captchaerror")
    {
        return json!({
            "status": "captcha",
            "message": "教务本次要求验证码，请稍后再试"
        })
        .to_string();
    }

    let reached_jwc = lower_url.contains("zfjw.lzzy.net")
        && !lower_url.contains("authserver")
        && !lower_url.contains("/authserver/login");
    let looks_like_login_form = lower_html.contains("name=\"execution\"")
        || lower_html.contains("name='execution'")
        || lower_html.contains("name=\"password\"")
        || lower_html.contains("name='password'");
    if reached_jwc && !looks_like_login_form {
        return json!({
            "status": "success",
            "message": "登录成功"
        })
        .to_string();
    }
    if lower_html.contains("index_initmenu") || lower_html.contains("xskbcx") {
        return json!({
            "status": "success",
            "message": "登录成功"
        })
        .to_string();
    }

    json!({
        "status": "failed",
        "message": "登录没有完成，请检查校园网连接后重试"
    })
    .to_string()
}

#[cfg(test)]
mod tests {
    use super::*;

    const LOGIN_HTML: &str = r#"
        <html><body>
        <div id="cpatchaDiv" style="display: none;"><input name="captcha" /></div>
        <form id="pwdFromId" action="/authserver/login?service=http%3A%2F%2Fzfjw.lzzy.net%2Fsso%2Fjziotlogin" method="post">
            <input type="hidden" name="lt" value="LT-123&amp;abc" />
            <input type="hidden" name="execution" value="e1s1" />
            <input type="hidden" name="dllt" value="userNamePasswordLogin" />
            <input type="hidden" name="rmShown" value="1" />
            <input type="text" name="username" value="" />
            <input type="password" name="password" value="" />
            <input type="submit" name="_eventId" value="登录" />
        </form>
        </body></html>
    "#;

    #[test]
    fn extracts_cas_form_and_hidden_fields() {
        let raw = parse_cas_form(LOGIN_HTML);
        let v: Value = serde_json::from_str(&raw).unwrap();
        assert_eq!(v["ok"], true);
        assert_eq!(v["hasExecution"], true);
        assert_eq!(v["hasCaptcha"], false);
        assert_eq!(v["fields"]["execution"], "e1s1");
        assert_eq!(v["fields"]["lt"], "LT-123&abc");
        assert_eq!(
            v["action"],
            "/authserver/login?service=http%3A%2F%2Fzfjw.lzzy.net%2Fsso%2Fjziotlogin"
        );
    }

    #[test]
    fn detects_visible_captcha() {
        let html = LOGIN_HTML.replace("display: none;", "");
        let v: Value = serde_json::from_str(&parse_cas_form(&html)).unwrap();
        assert_eq!(v["hasCaptcha"], true);
    }

    #[test]
    fn classifies_login_responses() {
        let bad = classify_login_response(
            "用户名或密码有误，请重新输入",
            "http://authserver.lzzy.net/authserver/login",
        );
        let v: Value = serde_json::from_str(&bad).unwrap();
        assert_eq!(v["status"], "invalid");

        let ok = classify_login_response(
            "<html><title>教务系统</title></html>",
            "http://zfjw.lzzy.net/xtgl/index_initMenu.html",
        );
        let v: Value = serde_json::from_str(&ok).unwrap();
        assert_eq!(v["status"], "success");

        let still_login =
            classify_login_response(LOGIN_HTML, "http://authserver.lzzy.net/authserver/login");
        let v: Value = serde_json::from_str(&still_login).unwrap();
        assert_eq!(v["status"], "failed");
    }
}
