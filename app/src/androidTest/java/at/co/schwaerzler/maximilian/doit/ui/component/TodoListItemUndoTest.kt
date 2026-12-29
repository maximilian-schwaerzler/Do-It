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

package at.co.schwaerzler.maximilian.doit.ui.component

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import at.co.schwaerzler.maximilian.doit.data.db.entity.TodoState
import at.co.schwaerzler.maximilian.doit.data.db.entity.TodoSummary
import at.co.schwaerzler.maximilian.doit.ui.theme.DoItTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Instant

/** Regression tests for swipe-to-delete followed by undo (GitHub issue 41). */
@RunWith(AndroidJUnit4::class)
class TodoListItemUndoTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val createdAt = Instant.parse("2026-05-01T08:00:00Z")
    private val swiped = TodoSummary(1, "Swiped", null, TodoState.OPEN, createdAt)
    private val other = TodoSummary(2, "Other", null, TodoState.OPEN, createdAt)
    private val todos = mutableStateListOf(swiped, other)
    private var deleteCount = 0

    @Before
    fun setContent() {
        composeRule.setContent {
            DoItTheme {
                LazyColumn {
                    items(todos, key = { it.id }) { todo ->
                        TodoListItem(
                            todo = todo,
                            onStateToggle = {},
                            onClick = {},
                            onLongClick = {},
                            onDelete = {
                                deleteCount++
                                todos.remove(todo)
                            },
                            selected = false,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    @Test
    fun undoAfterExitAnimation_restoresTodo() {
        composeRule.onNodeWithText("Swiped").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        assertEquals(1, deleteCount)

        composeRule.runOnIdle { todos.add(0, swiped) }

        assertRestored()
    }

    @Test
    fun undoDuringExitAnimation_restoresTodo() {
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText("Swiped").performTouchInput { swipeLeft() }
        composeRule.mainClock.advanceTimeUntil { deleteCount == 1 }
        // Let the removal be laid out so that the exit animation is running.
        repeat(3) { composeRule.mainClock.advanceTimeByFrame() }

        composeRule.runOnUiThread { todos.add(0, swiped) }
        composeRule.mainClock.autoAdvance = true

        assertRestored()
    }

    @Test
    fun restoredTodo_canBeDeletedAgain() {
        repeat(2) { round ->
            composeRule.onNodeWithText("Swiped").performTouchInput { swipeLeft() }
            composeRule.waitForIdle()
            assertEquals(round + 1, deleteCount)
            composeRule.runOnIdle { todos.add(0, swiped) }
            composeRule.waitForIdle()
        }
    }

    private fun assertRestored() {
        composeRule.waitForIdle()
        assertEquals("Restored todo must not be deleted again", 1, deleteCount)
        composeRule.onNodeWithText("Swiped")
            .assertIsDisplayed()
            // The node is the whole row; in the dismissed state it would be off-screen to the left.
            .assertLeftPositionInRootIsEqualTo(0.dp)
    }
}
