-- 2026-12-24  Vá quyền truy cập (rà soát trước buổi bảo vệ)
-- 1) Ba hàm quản trị: điều kiện "role NOT IN (...)" trả NULL khi chưa đăng nhập
--    (auth.uid() = NULL) nên không chặn được; đồng thời anon đang có quyền EXECUTE.
-- 2) get_export_records: không kiểm tra vai trò.
-- 3) Hai policy đọc exports tin vào user_metadata.role (người dùng tự sửa được).
-- Không đổi số bảng, số hàm, số policy.
BEGIN;

CREATE OR REPLACE FUNCTION public.admin_get_users()
 RETURNS TABLE(id uuid, username text, email text, role text, status text, created_at timestamp with time zone, last_sign_in_at timestamp with time zone)
 LANGUAGE plpgsql SECURITY DEFINER SET search_path TO 'public'
AS $function$
BEGIN
  IF NOT public.is_staff() THEN
    RAISE EXCEPTION 'Access denied: admin or moderator role required';
  END IF;
  RETURN QUERY
    SELECT p.id,
           COALESCE(p.username, split_part(u.email, '@', 1))::TEXT AS username,
           u.email::TEXT,
           COALESCE(p.role,   'user')::TEXT   AS role,
           COALESCE(p.status, 'active')::TEXT AS status,
           u.created_at, u.last_sign_in_at
    FROM public.profiles p
    JOIN auth.users u ON p.id = u.id
    ORDER BY u.created_at DESC;
END;
$function$;

CREATE OR REPLACE FUNCTION public.admin_update_user(target_id uuid, new_role text DEFAULT NULL::text, new_status text DEFAULT NULL::text)
 RETURNS void
 LANGUAGE plpgsql SECURITY DEFINER SET search_path TO 'public'
AS $function$
DECLARE
  caller_role TEXT;
BEGIN
  SELECT p.role INTO caller_role FROM public.profiles p WHERE p.id = auth.uid();
  IF caller_role IS NULL OR caller_role NOT IN ('admin', 'moderator') THEN
    RAISE EXCEPTION 'Access denied: admin or moderator role required';
  END IF;
  IF caller_role <> 'admin' AND new_role IS NOT NULL THEN
    RAISE EXCEPTION 'Access denied: moderators cannot change user roles';
  END IF;
  UPDATE public.profiles
  SET role = COALESCE(new_role, role), status = COALESCE(new_status, status)
  WHERE id = target_id;
END;
$function$;

CREATE OR REPLACE FUNCTION public.admin_delete_user(target_id uuid)
 RETURNS void
 LANGUAGE plpgsql SECURITY DEFINER SET search_path TO 'public'
AS $function$
BEGIN
  IF COALESCE((SELECT p.role FROM public.profiles p WHERE p.id = auth.uid()), '') <> 'admin' THEN
    RAISE EXCEPTION 'Access denied: only admins can delete users';
  END IF;
  DELETE FROM public.profiles WHERE id = target_id;
END;
$function$;

CREATE OR REPLACE FUNCTION public.get_export_records(p_limit integer DEFAULT 100, p_offset integer DEFAULT 0, p_brand text DEFAULT NULL::text, p_user text DEFAULT NULL::text)
 RETURNS TABLE(id uuid, user_id uuid, username text, filename text, brand_id text, model_id text, display_name text, frame_count integer, file_size_bytes bigint, storage_path text, created_at timestamp with time zone)
 LANGUAGE sql SECURITY DEFINER SET search_path TO 'public', 'pg_temp'
AS $function$
    SELECT er.id, er.user_id, er.username, er.filename,
           er.brand_id, er.model_id, er.display_name,
           er.frame_count, er.file_size_bytes, er.storage_path, er.created_at
    FROM public.export_records er
    WHERE (public.is_staff() OR er.user_id = auth.uid())
      AND (p_brand IS NULL OR er.brand_id = p_brand)
      AND (p_user  IS NULL OR er.username ILIKE '%' || p_user || '%')
    ORDER BY er.created_at DESC
    LIMIT p_limit OFFSET p_offset;
$function$;

REVOKE EXECUTE ON FUNCTION public.admin_get_users(),
                           public.admin_update_user(uuid, text, text),
                           public.admin_delete_user(uuid),
                           public.get_export_records(integer, integer, text, text)
  FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.admin_get_users(),
                          public.admin_update_user(uuid, text, text),
                          public.admin_delete_user(uuid),
                          public.get_export_records(integer, integer, text, text)
  TO authenticated;

ALTER POLICY "Admin can read all export records" ON public.export_records
  USING (public.is_staff());
ALTER POLICY "Admin can read all exports" ON storage.objects
  USING (bucket_id = 'exports' AND public.is_staff());

COMMIT;
