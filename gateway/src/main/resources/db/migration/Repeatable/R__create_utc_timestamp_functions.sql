-- Create function to update last_activity
CREATE OR REPLACE FUNCTION update_user_last_activity()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE users SET last_activity = (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') WHERE id = NEW.user_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create function to ensure UTC timestamps
CREATE OR REPLACE FUNCTION ensure_utc_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        NEW.created_at = (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');
        NEW.updated_at = (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');
    ELSIF TG_OP = 'UPDATE' THEN
        NEW.updated_at = (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create triggers for UTC timestamp enforcement
DROP TRIGGER IF EXISTS trigger_ensure_utc_users ON users;
CREATE TRIGGER trigger_ensure_utc_users
    BEFORE INSERT OR UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION ensure_utc_timestamp();

DROP TRIGGER IF EXISTS trigger_ensure_utc_security_policies ON security_policies;
CREATE TRIGGER trigger_ensure_utc_security_policies
    BEFORE INSERT OR UPDATE ON security_policies
    FOR EACH ROW
    EXECUTE FUNCTION ensure_utc_timestamp();

DROP TRIGGER IF EXISTS trigger_ensure_utc_user_sessions ON user_sessions;
CREATE TRIGGER trigger_ensure_utc_user_sessions
    BEFORE INSERT OR UPDATE ON user_sessions
    FOR EACH ROW
    EXECUTE FUNCTION ensure_utc_timestamp();

-- Conditionally create audit_logs trigger only if table exists
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_schema = 'public' AND table_name = 'audit_logs'
    ) THEN
        EXECUTE 'DROP TRIGGER IF EXISTS trigger_ensure_utc_audit_logs ON audit_logs';
        EXECUTE 'CREATE TRIGGER trigger_ensure_utc_audit_logs BEFORE INSERT OR UPDATE ON audit_logs FOR EACH ROW EXECUTE FUNCTION ensure_utc_timestamp()';
    END IF;
END$$;

-- Create trigger for user_sessions
DROP TRIGGER IF EXISTS trigger_update_user_last_activity ON user_sessions;
CREATE TRIGGER trigger_update_user_last_activity
    AFTER UPDATE ON user_sessions
    FOR EACH ROW
    EXECUTE FUNCTION update_user_last_activity(); 