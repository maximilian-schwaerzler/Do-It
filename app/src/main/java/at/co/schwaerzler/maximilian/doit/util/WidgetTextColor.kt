/*
 * Copyright 2026 Maximilian Schwärzler
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package at.co.schwaerzler.maximilian.doit.util

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import at.co.schwaerzler.maximilian.doit.R

/**
 * Text and icon color of the home-screen widget. A fixed color keeps a transparent widget readable
 * when the wallpaper doesn't match the system's light or dark mode.
 *
 * @property labelRes Localized label used in the settings.
 * @property color The fixed color, or `null` to follow the widget theme.
 */
enum class WidgetTextColor(@param:StringRes val labelRes: Int, val color: Color?) {
    AUTOMATIC(R.string.widget_text_color_automatic, null),
    LIGHT(R.string.widget_text_color_light, Color.White),
    DARK(R.string.widget_text_color_dark, Color.Black),
}
