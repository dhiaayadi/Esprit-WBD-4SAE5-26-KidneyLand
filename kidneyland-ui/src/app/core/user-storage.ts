import { KIDNEYLAND_USER_STORAGE_KEY } from './constants';

export function readStoredUserId(): number | null {
  try {
    const raw = sessionStorage.getItem(KIDNEYLAND_USER_STORAGE_KEY);
    if (!raw) {
      return null;
    }
    const u = JSON.parse(raw) as { id?: number };
    return u?.id != null ? Number(u.id) : null;
  } catch {
    return null;
  }
}
