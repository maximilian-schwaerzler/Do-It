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

package at.co.schwaerzler.maximilian.doit

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.components.TitleBar
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import at.co.schwaerzler.maximilian.doit.data.db.entity.TodoState
import at.co.schwaerzler.maximilian.doit.data.db.entity.TodoSummary
import at.co.schwaerzler.maximilian.doit.util.WidgetTextColor
import kotlin.time.Clock

class OverviewWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                val context = LocalContext.current
                val app = context.applicationContext as DoItApplication
                val repo = remember { app.repository }
                val todos by repo.getOpenSummaries().collectAsState(emptyList())
                val transparency by app.appPreferences.widgetTransparency.collectAsState()
                val textColor by app.appPreferences.widgetTextColor.collectAsState()
                OverviewWidgetContent(todos, transparency, textColor)
            }
        }
    }

    @Composable
    fun OverviewWidgetContent(
        todos: List<TodoSummary>,
        transparencyPercent: Int = 0,
        textColor: WidgetTextColor = WidgetTextColor.AUTOMATIC
    ) {
        val context = LocalContext.current
        val contentColor = textColor.color?.let { ColorProvider(it) }
            ?: GlanceTheme.colors.onSurface
        Scaffold(
            titleBar = {
                TitleBar(
                    title = context.getString(R.string.app_name),
                    startIcon = ImageProvider(R.drawable.check_24px),
                    iconColor = contentColor,
                    textColor = contentColor,
                )
            },
            backgroundColor = GlanceTheme.colors.widgetBackground
                .withTransparency(context, transparencyPercent),
            modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>())
        ) {
            if (todos.isEmpty()) {
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        ImageProvider(R.drawable.check_circle_24px),
                        modifier = GlanceModifier.size(35.dp).padding(bottom = 8.dp),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(contentColor)
                    )
                    Text(
                        text = context.getString(R.string.nothing_to_do_empty_text),
                        style = TextStyle(color = contentColor)
                    )
                }
            } else {
                LazyColumn(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    items(todos) { todo ->
                        Text(
                            text = "- ${todo.title}",
                            maxLines = 1,
                            style = TextStyle(
                                color = contentColor,
                                fontSize = 14.sp,
                            ),
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                // List rows don't pass taps on to the clickable scaffold.
                                .clickable(actionStartActivity<MainActivity>())
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Returns this color with [percent] transparency applied. The light and dark variants are resolved
 * separately, so the widget still follows the system's dark mode.
 */
internal fun ColorProvider.withTransparency(context: Context, percent: Int): ColorProvider {
    if (percent <= 0) return this

    fun resolve(nightMode: Int) = getColor(
        context.createConfigurationContext(Configuration(context.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or nightMode
        })
    ).let { it.copy(alpha = it.alpha * (1f - percent.coerceAtMost(100) / 100f)) }

    return ColorProvider(
        day = resolve(Configuration.UI_MODE_NIGHT_NO),
        night = resolve(Configuration.UI_MODE_NIGHT_YES)
    )
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 250, heightDp = 250)
@Composable
fun OverviewWidgetPreview() {
    GlanceTheme {
        OverviewWidget().OverviewWidgetContent(
            todos = listOf(
                TodoSummary(1, "Buy milk", null, TodoState.OPEN, Clock.System.now()),
                TodoSummary(2, "Write code", null, TodoState.OPEN, Clock.System.now())
            )
        )
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 250, heightDp = 250)
@Composable
fun OverviewWidgetEmptyPreview() {
    GlanceTheme {
        OverviewWidget().OverviewWidgetContent(todos = emptyList())
    }
}
