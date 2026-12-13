import {useState} from 'react'

const THEME_STORAGE_KEY = 'store-theme'

export function useStoreTheme() {
    const [darkMode, setDarkMode] = useState(
        () => window.localStorage.getItem(THEME_STORAGE_KEY) === 'dark',
    )

    function toggleDarkMode() {
        const next = !darkMode
        window.localStorage.setItem(THEME_STORAGE_KEY, next ? 'dark' : 'light')
        setDarkMode(next)
    }

    return {darkMode, toggleDarkMode}
}
