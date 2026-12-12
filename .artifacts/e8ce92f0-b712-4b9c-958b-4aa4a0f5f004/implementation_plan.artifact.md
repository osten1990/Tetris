# План адаптации под горизонтальный режим (Landscape)

Мы добавим поддержку альбомной ориентации для всех экранов приложения, создав альтернативные макеты, которые удобно распределяют элементы управления и игровой экран по ширине дисплея.

## Proposed Changes

### [Layouts - Landscape Mode]

#### [NEW] [activity_main.xml (layout-land)](file:///C:/Users/osten/AndroidStudioProjects/Game/app/src/main/res/layout-land/activity_main.xml)
- Разместим игровой экран (LCD) по центру.
- Кнопки управления (D-pad) расположим слева.
- Кнопку **ROTATE** и функциональные кнопки (START, SOUND, RESET) расположим справа.
- Это создаст классический вид портативной консоли типа GameBoy Advance или современного смартфона в игровом режиме.

#### [NEW] [activity_menu.xml (layout-land)](file:///C:/Users/osten/AndroidStudioProjects/Game/app/src/main/res/layout-land/activity_menu.xml)
- Используем горизонтальное распределение: логотип слева, кнопки меню справа (или в виде сетки).

#### [NEW] [activity_game_selection.xml (layout-land)](file:///C:/Users/osten/AndroidStudioProjects/Game/app/src/main/res/layout-land/activity_game_selection.xml)
- Перейдем от вертикального списка к сетке (Grid) из двух или трех колонок для выбора игр.

#### [NEW] [activity_settings.xml (layout-land)](file:///C:/Users/osten/AndroidStudioProjects/Game/app/src/main/res/layout-land/activity_settings.xml)
- Оптимизируем настройки, возможно, разбив их на две колонки или центрировав по горизонтали.

### [Logic & Optimization]

#### [MODIFY] [MainActivity.kt](file:///C:/Users/osten/AndroidStudioProjects/Game/app/src/main/java/com/example/game/MainActivity.kt)
- Убедимся, что при повороте экрана состояние игры (текущий кадр, счет) не сбрасывается.
- Настроим `configChanges` в манифесте или корректную обработку жизненного цикла.

## Verification Plan

### Manual Verification
- Переключить эмулятор или устройство в альбомный режим (Landscape).
- Убедиться, что на игровом экране кнопки D-pad и Rotate находятся под большими пальцами рук.
- Проверить, что игровой экран (LCD) сохраняет пропорции 10x20 и не растягивается непропорционально.
- Убедиться, что навигация между экранами работает корректно в обоих режимах.
