// the name tests are taken under, remembered in this browser (the app has no accounts)
const KEY = 'learnview.user';
export const DEFAULT_USER = 'Anonymous User';

export function getUserName() {
    return localStorage.getItem(KEY) || DEFAULT_USER;
}

export function setUserName(name) {
    const clean = (name || '').trim();
    if (clean)
        localStorage.setItem(KEY, clean);
    return clean || DEFAULT_USER;
}
