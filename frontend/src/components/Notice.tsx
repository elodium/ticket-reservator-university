interface NoticeProps {
  error?: string;
  success?: string;
}

export function Notice({ error, success }: NoticeProps) {
  if (error) {
    return <p className="notice notice-error" role="alert">{error}</p>;
  }
  if (success) {
    return <p className="notice notice-success" role="status">{success}</p>;
  }
  return null;
}
