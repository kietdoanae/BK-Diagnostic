/**
 * antd theme for everything after the landing page (app shell + login/register pages).
 * Layout follows the EDU mockup (Be Vietnam Pro, white sidebar, flat panels) with the BK colours: blue #1565C0, light page,
 * flat white panels, 4px corners, grey table header, outlined dark default buttons.
 * Font comes from the CSS variable so the Vietnamese UI can switch to Be Vietnam Pro.
 */
export const BRAND = '#1565C0'
export const BRAND_DARK = '#0D47A1'

export const APP_THEME = {
  token: {
    colorPrimary: BRAND,
    colorInfo: BRAND,
    colorLink: BRAND,
    colorLinkHover: BRAND_DARK,
    colorSuccess: '#16A34A',
    colorError: '#DC2626',
    colorText: '#111827',
    colorTextSecondary: '#374151',
    colorTextTertiary: '#6B7280',
    // WCAG AA (axe 2026-12-15): antd's default placeholder / "No data" grey #bfbfbf is only 1.8:1 on white.
    colorTextPlaceholder: '#6B7280',
    colorTextQuaternary: '#6B7280',
    colorBorder: '#D1D5DB',
    colorBorderSecondary: '#E5E7EB',
    colorBgLayout: '#F3F6FB',
    colorFillAlter: '#F3F6FB',
    borderRadius: 4,
    borderRadiusLG: 6,
    borderRadiusSM: 3,
    controlHeight: 36,
    fontSize: 14,
    fontFamily: 'var(--font-sans)',
    fontFamilyCode: 'var(--font-mono)',
    boxShadowTertiary: 'none',
  },
  components: {
    Layout: { bodyBg: '#F3F6FB', headerBg: '#FFFFFF', siderBg: '#FFFFFF' },
    Card: { borderRadiusLG: 6, headerFontSize: 16, headerBg: 'transparent' },
    Table: {
      headerBg: '#F3F4F6',
      headerColor: '#111827',
      headerSplitColor: 'transparent',
      headerBorderRadius: 6,
      rowHoverBg: '#F7FAFE',
      borderColor: '#E5E7EB',
      cellPaddingBlock: 12,
      cellPaddingInline: 16,
    },
    Button: {
      fontWeight: 500,
      primaryShadow: 'none',
      defaultShadow: 'none',
      dangerShadow: 'none',
      defaultBorderColor: '#111827',
      defaultColor: '#111827',
      defaultHoverBorderColor: BRAND,
      defaultHoverColor: BRAND,
    },
    Tabs: {
      itemColor: '#111827',
      itemSelectedColor: '#111827',
      itemHoverColor: BRAND,
      inkBarColor: BRAND,
      titleFontSize: 15,
      horizontalItemPadding: '0 8px 12px',
      horizontalItemGutter: 24,
    },
    Tag: { borderRadiusSM: 3, defaultBg: '#F3F4F6' },
    Modal: { borderRadiusLG: 6, titleFontSize: 18 },
    Drawer: { colorBgElevated: '#FFFFFF' },
    Input: { activeShadow: '0 0 0 2px rgba(21,101,192,0.12)' },
    Select: { optionSelectedBg: '#E8F1FC' },
    Menu: { itemSelectedBg: '#E8F1FC', itemSelectedColor: BRAND },
  },
}
