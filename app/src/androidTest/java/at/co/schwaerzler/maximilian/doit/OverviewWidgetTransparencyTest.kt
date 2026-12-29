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
import androidx.compose.ui.graphics.Color
import androidx.glance.color.ColorProvider
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class OverviewWidgetTransparencyTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val color = ColorProvider(day = Color.White, night = Color.Black)

    private fun contextFor(nightMode: Int) = context.createConfigurationContext(
        Configuration(context.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or nightMode
        }
    )

    @Test
    fun zeroPercent_keepsOriginalColor() {
        assertSame(color, color.withTransparency(context, 0))
    }

    @Test
    fun transparency_isAppliedToLightAndDarkColor() {
        val result = color.withTransparency(context, 40)

        val day = result.getColor(contextFor(Configuration.UI_MODE_NIGHT_NO))
        val night = result.getColor(contextFor(Configuration.UI_MODE_NIGHT_YES))
        assertEquals(0.6f, day.alpha, 0.01f)
        assertEquals(1f, day.red, 0.01f)
        assertEquals(0.6f, night.alpha, 0.01f)
        assertEquals(0f, night.red, 0.01f)
    }

    @Test
    fun hundredPercent_isFullyTransparent() {
        assertEquals(0f, color.withTransparency(context, 100).getColor(context).alpha, 0.01f)
    }
}
