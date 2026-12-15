// ════════════════════════════════════════════════════════════════════════════
//  i18n setup — react-i18next với 2 ngôn ngữ vi (mặc định) + en
//
//  Sử dụng:
//    import { useTranslation } from 'react-i18next'
//    const { t, i18n } = useTranslation()
//    <Text>{t('common.save')}</Text>
//    i18n.changeLanguage('en')
//
//  Hoặc gọi trực tiếp ngoài React:
//    import i18n from '../i18n'
//    i18n.t('common.save')
// ════════════════════════════════════════════════════════════════════════════

import i18n from 'i18next'
import { initReactI18next } from 'react-i18next'
import LanguageDetector from 'i18next-browser-languagedetector'

import vi from './locales/vi.json'
import en from './locales/en.json'

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources: {
      vi: { translation: vi },
      en: { translation: en },
    },
    fallbackLng: 'en',          // English is the default (user can switch to Vietnamese)
    supportedLngs: ['vi', 'en'],
    interpolation: { escapeValue: false }, // React đã tự escape XSS
    detection: {
      order: ['localStorage'],    // no browser sniffing: first visit = English
      caches: ['localStorage'],
      lookupLocalStorage: 'bk_lang',
    },
  })

// <html lang> drives the font: Figtree for English, Be Vietnam Pro for Vietnamese (design-tokens.css)
const setHtmlLang = (lng) => { if (typeof document !== 'undefined') document.documentElement.lang = (lng || 'en').slice(0, 2) }
setHtmlLang(i18n.resolvedLanguage || i18n.language)
i18n.on('languageChanged', setHtmlLang)

export default i18n
