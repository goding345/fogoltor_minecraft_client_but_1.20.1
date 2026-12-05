# fogoltor (Minecraft 1.20.1, Forge)

Візуальний клієнт: сучасне ClickGUI, HUD та косметичні модулі. Працює лише на вашому клієнті, на сервер ставити нічого не потрібно.
У ньому немає функцій, що дають нечесну перевагу (ESP, X-Ray, автоатаки тощо).

**Потрібно:** Minecraft 1.20.1 + Forge 47.x (рекомендовано 47.2.0 і новіше), Java 17.

## Збірка через GitHub Actions

1. Залийте вміст цієї папки в корінь нового репозиторію (build.gradle має бути в корені).
2. Папка `.github` часто не завантажується через браузер. Якщо її немає в репозиторії:
   **Add file → Create new file**, назва `.github/workflows/build.yml`, вставте вміст файлу `workflow-build.yml`.
3. Вкладка **Actions** → **Build fogoltor** → за кілька хвилин у **Artifacts** з'явиться `fogoltor` з jar.
4. Покладіть `fogoltor-1.0.0.jar` у `.minecraft/mods` і запускайте профіль Forge 1.20.1.

## Керування

| Дія | Як |
|---|---|
| Відкрити / закрити меню | **Right Shift** (змінюється: Client → Interface → Bind) |
| Вибрати модуль | клік по картці |
| Увімкнути / вимкнути | перемикач справа на картці |
| Прокрутка колонки | колесо миші |
| Клавіша модуля | у налаштуваннях модуля рядок **Bind** (Esc - скасувати, Del/Backspace - очистити) |
| Конфіги | вкладка **Configs**: введіть назву, Enter; Load / Save / Del |

Конфіги: `.minecraft/fogoltor/configs/*.json`. Конфіг `default` зберігається автоматично.

## Модулі

| Вкладка | Модулі |
|---|---|
| HUD | HUD (watermark, список модулів), FPS, Ping, Coordinates, Speed, Clock, CPS, Keystrokes, Armor HUD, Potion HUD, Item Counter |
| Visuals | Zoom, Crosshair, View Model, Block Outline, Vignette |
| World | Time Changer, Weather Changer, Fog Color (усе лише візуально на вашому клієнті) |
| Client | Interface (колір, заокруглення, прозорість, анімації), Chat Timestamps |

## Як додати модуль

1. Створіть клас, що успадковує `Module` (див. `modules/visuals/VignetteModule.java`).
2. Додайте рядок у `ModuleManager.registerDefaults()`.

Хуки: `onTick`, `onRenderHud`, `onOverlayPre`, `onChat`, `onComputeFov`, `onFogColor`, `onRenderHand`, `onBlockHighlight`, `getHudText`.
Типи налаштувань: `BooleanSetting`, `NumberSetting`, `ModeSetting`, `KeySetting`, `ColorSetting` - з'являються в меню та конфігах автоматично.
