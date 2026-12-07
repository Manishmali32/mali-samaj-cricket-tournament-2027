import { useEffect, useState } from 'react';
import { PublicApi } from '../api/client.js';
import { DEFAULT_SETTINGS } from '../config/site.js';

let cache = null;

/** Tournament date, location, rules and open/closed flag. Falls back to defaults if the server is down. */
export function useSettings() {
  const [settings, setSettings] = useState(cache || DEFAULT_SETTINGS);
  const [loaded, setLoaded] = useState(!!cache);
  const [offline, setOffline] = useState(false);

  useEffect(() => {
    let cancelled = false;
    PublicApi.settings()
      .then((s) => {
        cache = s;
        if (!cancelled) {
          setSettings(s);
          setOffline(false);
        }
      })
      .catch(() => !cancelled && setOffline(true))
      .finally(() => !cancelled && setLoaded(true));
    return () => {
      cancelled = true;
    };
  }, []);

  return { settings, loaded, offline };
}

export function clearSettingsCache() {
  cache = null;
}
