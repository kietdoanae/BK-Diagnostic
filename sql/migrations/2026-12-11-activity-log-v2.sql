-- ════════════════════════════════════════════════════════════════════════════
--  BK Diagnostic — Activity Log v2 (2026-12-11)
--  ADDITIVE ONLY: thêm cột / index / hàm / trigger / cron. Không xoá, không sửa
--  dữ liệu cũ. Các RPC cũ (get_activity_logs, get_log_stats, log_activity) giữ
--  nguyên chữ ký & hành vi; viewer mới dùng các RPC *_v2.
--  Bản sao định nghĩa cũ: _backup/2026-12-11_truoc-ActivityLog/sql/
--  Idempotent: chạy lại nhiều lần không lỗi.
-- ════════════════════════════════════════════════════════════════════════════

-- ── 1. Cột mới ──────────────────────────────────────────────────────────────
ALTER TABLE public.activity_logs
    ADD COLUMN IF NOT EXISTS category        TEXT,
    ADD COLUMN IF NOT EXISTS level           TEXT NOT NULL DEFAULT 'INFO',
    ADD COLUMN IF NOT EXISTS app_session_id  TEXT,
    ADD COLUMN IF NOT EXISTS device          JSONB,
    ADD COLUMN IF NOT EXISTS screen          TEXT,
    ADD COLUMN IF NOT EXISTS client_ts       TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS error           TEXT;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint
                   WHERE conname = 'activity_logs_level_check'
                     AND conrelid = 'public.activity_logs'::regclass) THEN
        ALTER TABLE public.activity_logs
            ADD CONSTRAINT activity_logs_level_check
            CHECK (level IN ('DEBUG', 'INFO', 'WARN', 'ERROR'));
    END IF;
END $$;

COMMENT ON COLUMN public.activity_logs.category       IS 'auth|nav|diagnostic|active_test|raw_monitor|obd|lab|settings|usb|system|admin|other';
COMMENT ON COLUMN public.activity_logs.level          IS 'DEBUG|INFO|WARN|ERROR';
COMMENT ON COLUMN public.activity_logs.app_session_id IS 'Một id cho mỗi lần mở app (process) / mỗi tab web — dùng để replay phiên';
COMMENT ON COLUMN public.activity_logs.device         IS 'model, os, app_version, build, screen size, user agent…';
COMMENT ON COLUMN public.activity_logs.screen         IS 'Màn hình / route hiện tại khi sự kiện xảy ra';
COMMENT ON COLUMN public.activity_logs.client_ts      IS 'Thời điểm trên thiết bị (app có hàng đợi offline nên khác created_at)';
COMMENT ON COLUMN public.activity_logs.error          IS 'Stack trace / thông báo lỗi (level ERROR)';

-- ── 2. Index ────────────────────────────────────────────────────────────────
CREATE EXTENSION IF NOT EXISTS pg_trgm WITH SCHEMA extensions;

CREATE INDEX IF NOT EXISTS idx_activity_logs_category_created ON public.activity_logs (category, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_activity_logs_level_created    ON public.activity_logs (level, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_activity_logs_session_created  ON public.activity_logs (app_session_id, created_at)
    WHERE app_session_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_activity_logs_user_created     ON public.activity_logs (user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_activity_logs_username_trgm    ON public.activity_logs
    USING gin (username extensions.gin_trgm_ops);

-- ── 3. Helpers ──────────────────────────────────────────────────────────────
-- Category mặc định cho action cũ (dòng trước v2 có category NULL → suy ra khi đọc)
CREATE OR REPLACE FUNCTION public.activity_log_default_category(p_action TEXT)
RETURNS TEXT
LANGUAGE sql IMMUTABLE
AS $$
    SELECT CASE
        WHEN p_action IN ('LOGIN','LOGIN_FAILED','LOGOUT','REGISTER','PASSWORD_RESET') THEN 'auth'
        WHEN p_action IN ('FEATURE_OPEN','BRAND_SELECTED','BRAND_COMING_SOON','MODEL_SELECTED','SCREEN_VIEW') THEN 'nav'
        WHEN p_action IN ('ACTIVE_TEST_RUN') THEN 'active_test'
        WHEN p_action IN ('DIAGNOSTIC_START','DIAGNOSTIC_STOP','LIVE_DATA_START','LIVE_DATA_STOP','DTC_READ','DTC_CLEAR') THEN 'diagnostic'
        WHEN p_action IN ('RAW_EXPORT') THEN 'raw_monitor'
        WHEN p_action LIKE 'VIEW_%_TAB' OR p_action LIKE 'USER_%' THEN 'admin'
        WHEN p_action LIKE 'LAB_%'  THEN 'lab'
        WHEN p_action LIKE 'OBD_%'  THEN 'obd'
        WHEN p_action LIKE 'USB_%'  THEN 'usb'
        ELSE 'other'
    END
$$;

-- Escape ký tự đặc biệt của LIKE
CREATE OR REPLACE FUNCTION public.activity_log_like(p TEXT)
RETURNS TEXT
LANGUAGE sql IMMUTABLE
AS $$
    SELECT '%' || replace(replace(replace(p, '\', '\\'), '%', '\%'), '_', '\_') || '%'
$$;

-- Ai được đọc log: admin / moderator (giống policy admins_read_all_logs)
CREATE OR REPLACE FUNCTION public.is_log_admin()
RETURNS BOOLEAN
LANGUAGE sql STABLE SECURITY DEFINER
SET search_path = public
AS $$
    SELECT EXISTS (
        SELECT 1 FROM public.profiles
        WHERE id = auth.uid() AND role IN ('admin', 'moderator')
    )
$$;
REVOKE ALL ON FUNCTION public.is_log_admin() FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.is_log_admin() TO authenticated;

-- ── 4. Trigger chuẩn hoá khi insert ─────────────────────────────────────────
--  - created_at luôn là giờ server (client không giả mạo được)
--  - category / level chuẩn hoá, username lấy từ profiles nếu thiếu
--  - giới hạn kích thước details / device / error
CREATE OR REPLACE FUNCTION public.activity_logs_before_insert()
RETURNS TRIGGER
LANGUAGE plpgsql SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_size INT;
    v_name TEXT;
BEGIN
    NEW.created_at := NOW();
    NEW.details    := COALESCE(NEW.details, '{}'::jsonb);
    NEW.level      := UPPER(COALESCE(NULLIF(NEW.level, ''), 'INFO'));
    IF NEW.level NOT IN ('DEBUG', 'INFO', 'WARN', 'ERROR') THEN
        NEW.level := 'INFO';
    END IF;
    NEW.category   := LOWER(COALESCE(NULLIF(NEW.category, ''),
                                     public.activity_log_default_category(NEW.action)));
    NEW.action     := LEFT(NEW.action, 120);
    NEW.screen     := LEFT(NEW.screen, 200);
    NEW.app_session_id := LEFT(NEW.app_session_id, 64);
    NEW.error      := LEFT(NEW.error, 20000);

    v_size := octet_length(NEW.details::text);
    IF v_size > 32768 THEN
        NEW.details := jsonb_build_object(
            '_truncated', true, '_size', v_size,
            '_keys', (SELECT jsonb_agg(k) FROM jsonb_object_keys(
                         CASE WHEN jsonb_typeof(NEW.details) = 'object' THEN NEW.details ELSE '{}'::jsonb END) k));
    END IF;
    IF NEW.device IS NOT NULL AND octet_length(NEW.device::text) > 4096 THEN
        NEW.device := jsonb_build_object('_truncated', true);
    END IF;

    IF NEW.user_id IS NOT NULL AND (NEW.username IS NULL OR NEW.username IN ('', 'unknown')) THEN
        SELECT username INTO v_name FROM public.profiles WHERE id = NEW.user_id;
        NEW.username := COALESCE(v_name, 'unknown');
    END IF;
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_activity_logs_before_insert ON public.activity_logs;
CREATE TRIGGER trg_activity_logs_before_insert
    BEFORE INSERT ON public.activity_logs
    FOR EACH ROW EXECUTE FUNCTION public.activity_logs_before_insert();

-- ── 5. RPC: danh sách có lọc + phân trang ──────────────────────────────────
CREATE OR REPLACE FUNCTION public.get_activity_logs_v2(
    p_from      TIMESTAMPTZ DEFAULT NULL,
    p_to        TIMESTAMPTZ DEFAULT NULL,
    p_user      TEXT        DEFAULT NULL,
    p_category  TEXT        DEFAULT NULL,
    p_levels    TEXT[]      DEFAULT NULL,
    p_action    TEXT        DEFAULT NULL,
    p_platform  TEXT        DEFAULT NULL,
    p_session   TEXT        DEFAULT NULL,
    p_search    TEXT        DEFAULT NULL,
    p_limit     INT         DEFAULT 50,
    p_offset    INT         DEFAULT 0
)
RETURNS TABLE (
    id BIGINT, user_id UUID, username TEXT, action TEXT, category TEXT, level TEXT,
    platform TEXT, details JSONB, device JSONB, screen TEXT, app_session_id TEXT,
    client_ts TIMESTAMPTZ, error TEXT, created_at TIMESTAMPTZ, total_count BIGINT
)
LANGUAGE sql STABLE SECURITY DEFINER
SET search_path = public
AS $$
    SELECT l.id, l.user_id, l.username, l.action,
           COALESCE(l.category, public.activity_log_default_category(l.action)),
           l.level, l.platform, l.details, l.device, l.screen, l.app_session_id,
           l.client_ts, l.error, l.created_at,
           COUNT(*) OVER ()
    FROM public.activity_logs l
    WHERE public.is_log_admin()
      AND (p_from     IS NULL OR l.created_at >= p_from)
      AND (p_to       IS NULL OR l.created_at <  p_to)
      AND (NULLIF(p_user, '') IS NULL
           OR l.username ILIKE public.activity_log_like(p_user)
           OR l.user_id::text = p_user)
      AND (NULLIF(p_category, '') IS NULL
           OR COALESCE(l.category, public.activity_log_default_category(l.action)) = p_category)
      AND (p_levels   IS NULL OR cardinality(p_levels) = 0 OR l.level = ANY (p_levels))
      AND (NULLIF(p_action, '') IS NULL OR l.action ILIKE public.activity_log_like(p_action))
      AND (NULLIF(p_platform, '') IS NULL OR l.platform = p_platform)
      AND (NULLIF(p_session, '') IS NULL OR l.app_session_id = p_session)
      AND (NULLIF(p_search, '') IS NULL
           OR l.details::text ILIKE public.activity_log_like(p_search)
           OR l.error        ILIKE public.activity_log_like(p_search)
           OR l.screen       ILIKE public.activity_log_like(p_search)
           OR l.action       ILIKE public.activity_log_like(p_search)
           OR l.device::text ILIKE public.activity_log_like(p_search))
    ORDER BY l.created_at DESC, l.id DESC
    LIMIT  LEAST(GREATEST(COALESCE(p_limit, 50), 1), 1000)
    OFFSET GREATEST(COALESCE(p_offset, 0), 0);
$$;
REVOKE ALL ON FUNCTION public.get_activity_logs_v2(TIMESTAMPTZ,TIMESTAMPTZ,TEXT,TEXT,TEXT[],TEXT,TEXT,TEXT,TEXT,INT,INT) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.get_activity_logs_v2(TIMESTAMPTZ,TIMESTAMPTZ,TEXT,TEXT,TEXT[],TEXT,TEXT,TEXT,TEXT,INT,INT) TO authenticated;

-- ── 6. RPC: timeline của 1 phiên (app_session_id) ──────────────────────────
CREATE OR REPLACE FUNCTION public.get_session_timeline(p_session TEXT)
RETURNS TABLE (
    id BIGINT, user_id UUID, username TEXT, action TEXT, category TEXT, level TEXT,
    platform TEXT, details JSONB, device JSONB, screen TEXT, app_session_id TEXT,
    client_ts TIMESTAMPTZ, error TEXT, created_at TIMESTAMPTZ
)
LANGUAGE sql STABLE SECURITY DEFINER
SET search_path = public
AS $$
    SELECT l.id, l.user_id, l.username, l.action,
           COALESCE(l.category, public.activity_log_default_category(l.action)),
           l.level, l.platform, l.details, l.device, l.screen, l.app_session_id,
           l.client_ts, l.error, l.created_at
    FROM public.activity_logs l
    WHERE public.is_log_admin()
      AND l.app_session_id = p_session
    ORDER BY COALESCE(l.client_ts, l.created_at), l.id
    LIMIT 5000;
$$;
REVOKE ALL ON FUNCTION public.get_session_timeline(TEXT) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.get_session_timeline(TEXT) TO authenticated;

-- ── 7. RPC: thống kê ────────────────────────────────────────────────────────
--  Khoảng [p_from, p_to) cho các phân bố; các KPI cố định (hôm nay, 24h, 7 ngày).
CREATE OR REPLACE FUNCTION public.get_log_stats_v2(
    p_from TIMESTAMPTZ DEFAULT NULL,
    p_to   TIMESTAMPTZ DEFAULT NULL
)
RETURNS JSON
LANGUAGE plpgsql STABLE SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_from  TIMESTAMPTZ := COALESCE(p_from, NOW() - INTERVAL '7 days');
    v_to    TIMESTAMPTZ := COALESCE(p_to, NOW() + INTERVAL '1 minute');
    v_today TIMESTAMPTZ := date_trunc('day', NOW() AT TIME ZONE 'Asia/Ho_Chi_Minh') AT TIME ZONE 'Asia/Ho_Chi_Minh';
    v_res   JSON;
BEGIN
    IF NOT public.is_log_admin() THEN
        RAISE EXCEPTION 'Access denied';
    END IF;

    WITH r AS (
        SELECT l.action, l.level, l.platform, l.user_id, l.created_at,
               COALESCE(l.category, public.activity_log_default_category(l.action)) AS cat
        FROM public.activity_logs l
        WHERE l.created_at >= v_from AND l.created_at < v_to
    )
    SELECT json_build_object(
        'events_today',        (SELECT COUNT(*) FROM public.activity_logs WHERE created_at >= v_today),
        'logins_today',        (SELECT COUNT(*) FROM public.activity_logs WHERE created_at >= v_today AND action = 'LOGIN'),
        'failed_logins_today', (SELECT COUNT(*) FROM public.activity_logs WHERE created_at >= v_today AND action = 'LOGIN_FAILED'),
        'errors_24h',          (SELECT COUNT(*) FROM public.activity_logs WHERE created_at >= NOW() - INTERVAL '24 hours' AND level = 'ERROR'),
        'warnings_24h',        (SELECT COUNT(*) FROM public.activity_logs WHERE created_at >= NOW() - INTERVAL '24 hours' AND level = 'WARN'),
        'crashes_7d',          (SELECT COUNT(*) FROM public.activity_logs WHERE created_at >= NOW() - INTERVAL '7 days' AND action = 'APP_CRASH'),
        'active_users_today',  (SELECT COUNT(DISTINCT user_id) FROM public.activity_logs WHERE created_at >= v_today),
        'active_users_7d',     (SELECT COUNT(DISTINCT user_id) FROM public.activity_logs WHERE created_at >= NOW() - INTERVAL '7 days'),
        'sessions_7d',         (SELECT COUNT(DISTINCT app_session_id) FROM public.activity_logs WHERE created_at >= NOW() - INTERVAL '7 days'),
        'range_from',          v_from,
        'range_to',            v_to,
        'range_total',         (SELECT COUNT(*) FROM r),
        'range_users',         (SELECT COUNT(DISTINCT user_id) FROM r),
        'by_category', COALESCE((SELECT json_agg(x ORDER BY x.count DESC) FROM
                          (SELECT cat AS category, COUNT(*) AS count FROM r GROUP BY cat) x), '[]'::json),
        'by_level',    COALESCE((SELECT json_agg(x ORDER BY x.count DESC) FROM
                          (SELECT level, COUNT(*) AS count FROM r GROUP BY level) x), '[]'::json),
        'by_platform', COALESCE((SELECT json_agg(x ORDER BY x.count DESC) FROM
                          (SELECT platform, COUNT(*) AS count FROM r GROUP BY platform) x), '[]'::json),
        'by_day',      COALESCE((SELECT json_agg(x ORDER BY x.day) FROM
                          (SELECT (created_at AT TIME ZONE 'Asia/Ho_Chi_Minh')::date AS day,
                                  COUNT(*) AS count,
                                  COUNT(*) FILTER (WHERE level = 'ERROR') AS errors,
                                  COUNT(DISTINCT user_id) AS users
                           FROM r GROUP BY 1) x), '[]'::json),
        'top_actions', COALESCE((SELECT json_agg(x) FROM
                          (SELECT action, cat AS category, COUNT(*) AS count FROM r
                           GROUP BY action, cat ORDER BY COUNT(*) DESC LIMIT 10) x), '[]'::json),
        'top_errors',  COALESCE((SELECT json_agg(x) FROM
                          (SELECT action, cat AS category, COUNT(*) AS count FROM r WHERE level = 'ERROR'
                           GROUP BY action, cat ORDER BY COUNT(*) DESC LIMIT 10) x), '[]'::json)
    ) INTO v_res;
    RETURN v_res;
END;
$$;
REVOKE ALL ON FUNCTION public.get_log_stats_v2(TIMESTAMPTZ, TIMESTAMPTZ) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.get_log_stats_v2(TIMESTAMPTZ, TIMESTAMPTZ) TO authenticated;

-- ── 8. RPC: giá trị cho dropdown lọc ────────────────────────────────────────
CREATE OR REPLACE FUNCTION public.get_log_facets()
RETURNS JSON
LANGUAGE sql STABLE SECURITY DEFINER
SET search_path = public
AS $$
    SELECT CASE WHEN NOT public.is_log_admin() THEN NULL ELSE json_build_object(
        'categories', COALESCE((SELECT json_agg(c ORDER BY c) FROM (
            SELECT DISTINCT COALESCE(category, public.activity_log_default_category(action)) c
            FROM public.activity_logs WHERE created_at >= NOW() - INTERVAL '90 days') a), '[]'::json),
        'actions', COALESCE((SELECT json_agg(a ORDER BY a) FROM (
            SELECT DISTINCT action a
            FROM public.activity_logs WHERE created_at >= NOW() - INTERVAL '90 days') b), '[]'::json)
    ) END
$$;
REVOKE ALL ON FUNCTION public.get_log_facets() FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.get_log_facets() TO authenticated;

-- ── 9. Retention: DEBUG > 30 ngày, mọi thứ > 365 ngày ──────────────────────
CREATE OR REPLACE FUNCTION public.purge_activity_logs()
RETURNS JSON
LANGUAGE plpgsql SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_debug INT;
    v_old   INT;
BEGIN
    DELETE FROM public.activity_logs
    WHERE level = 'DEBUG' AND created_at < NOW() - INTERVAL '30 days';
    GET DIAGNOSTICS v_debug = ROW_COUNT;

    DELETE FROM public.activity_logs
    WHERE created_at < NOW() - INTERVAL '365 days';
    GET DIAGNOSTICS v_old = ROW_COUNT;

    RETURN json_build_object('debug_deleted', v_debug, 'old_deleted', v_old, 'at', NOW());
END;
$$;
-- Chỉ postgres / cron chạy được
REVOKE ALL ON FUNCTION public.purge_activity_logs() FROM PUBLIC, anon, authenticated;

-- Lịch pg_cron: 02:30 giờ VN (19:30 UTC) hằng ngày
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM cron.job WHERE jobname = 'activity-logs-retention') THEN
        PERFORM cron.unschedule('activity-logs-retention');
    END IF;
    PERFORM cron.schedule('activity-logs-retention', '30 19 * * *',
                          'SELECT public.purge_activity_logs()');
END $$;

-- ── 10. Realtime: activity_logs đã nằm trong supabase_realtime (06-activity-logs.sql)
--  RLS insert giữ nguyên: authenticated chỉ ghi dòng của chính mình (user_id = auth.uid()).
--  Sự kiện trước đăng nhập được client giữ lại và gửi kèm lần flush sau khi đăng nhập
--  (details.pre_login = true) — không mở policy insert cho anon.
