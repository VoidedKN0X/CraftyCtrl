package com.vknxworks.craftyctrl.monitor

import com.vknxworks.craftyctrl.monitor.StopRule.Event
import org.junit.Assert.assertEquals
import org.junit.Test

class StopRuleTest {
    /** Runs a series of checks ("down" or not) from a running server and returns the event of each. */
    private fun run(vararg down: Boolean, startRunning: Boolean = true): List<Event> {
        var running = startRunning; var polls = 0; var was = false
        return down.map { d ->
            val c = StopRule.next(running, polls, was, d)
            polls = c.stoppedPolls; was = c.wasRunningBeforeStop; running = !d
            StopRule.event(crashedNow = false, crashedBefore = false, stoppedPolls = polls, wasRunningBeforeStop = was)
        }
    }

    @Test fun `a stop is told at the second check in a row and only once`() {
        assertEquals(listOf(Event.CHECK_AGAIN_SOON, Event.STOPPED, Event.NONE, Event.NONE), run(true, true, true, true))
    }

    @Test fun `a restart that passes through stopped for one check tells nothing`() {
        assertEquals(listOf(Event.CHECK_AGAIN_SOON, Event.NONE, Event.NONE), run(true, false, false))
    }

    @Test fun `a server that was already stopped never alerts`() {
        assertEquals(listOf(Event.NONE, Event.NONE, Event.NONE), run(true, true, true, startRunning = false))
    }

    @Test fun `stopping again after running again counts afresh`() {
        assertEquals(listOf(Event.CHECK_AGAIN_SOON, Event.STOPPED, Event.NONE, Event.CHECK_AGAIN_SOON, Event.STOPPED), run(true, true, false, true, true))
    }

    @Test fun `a crash is told straight away and not again while it stays crashed`() {
        assertEquals(Event.CRASHED, StopRule.event(crashedNow = true, crashedBefore = false, stoppedPolls = 1, wasRunningBeforeStop = true))
        assertEquals(Event.NONE, StopRule.event(crashedNow = true, crashedBefore = true, stoppedPolls = 2, wasRunningBeforeStop = true))
    }
}
