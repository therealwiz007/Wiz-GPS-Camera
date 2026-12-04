package com.wizlabs.gpscamera.engine

import org.junit.Assert.*
import org.junit.Test

class IrisBrainTest {
    private fun r(e: IrisEvent) = IrisBrain.react(e)

    @Test fun waitingAndDenied() {
        assertEquals(IrisLine.NEED_LOCATION, r(IrisEvent.WaitingPermission).line)
        assertEquals(Expression.WORRIED, r(IrisEvent.PermissionDenied).expression)
    }
    @Test fun searchingIsThinkingUntilClose() {
        assertEquals(Expression.THINKING, r(IrisEvent.SearchingGps(null)).expression)
        assertEquals(Expression.THINKING, r(IrisEvent.SearchingGps(80)).expression)
        assertEquals(Expression.SEARCHING, r(IrisEvent.SearchingGps(20)).expression)
        assertEquals(IrisLine.SEARCHING_ACC, r(IrisEvent.SearchingGps(20)).line)
    }
    @Test fun searchAnimationStops() {
        assertEquals(Action.SCAN, r(IrisEvent.SearchingGps(null, 5)).action)
        assertEquals(Action.STILL, r(IrisEvent.SearchingGps(null, 25)).action)
    }
    @Test fun lockedIsHappyBounce() {
        val s = r(IrisEvent.FixLocked(8))
        assertEquals(Expression.HAPPY, s.expression); assertEquals(Action.BOUNCE, s.action); assertEquals(8, s.arg)
    }
    @Test fun mockIsSurprisedWobble() {
        val s = r(IrisEvent.MockLocation)
        assertEquals(Expression.SURPRISED, s.expression); assertEquals(Action.WOBBLE, s.action)
    }
    @Test fun idleGetsCuriousThenSleepy() {
        assertEquals(Expression.NEUTRAL, r(IrisEvent.GalleryEmpty(5)).expression)
        assertEquals(Expression.CURIOUS, r(IrisEvent.GalleryEmpty(20)).expression)
        assertEquals(Expression.SLEEPY, r(IrisEvent.GalleryEmpty(40)).expression)
        assertEquals(Expression.SLEEPY, r(IrisEvent.Onboarding(1, 60)).expression)
    }
    @Test fun milestonesEveryTen() {
        assertEquals(Expression.EXCITED, r(IrisEvent.PhotoMilestone(10)).expression)
        assertNull(r(IrisEvent.PhotoMilestone(7)).line)
        assertFalse(IrisBrain.isMilestone(0))
    }
    @Test fun doneEventsAreProud() {
        listOf(IrisEvent.ExportDone, IrisEvent.ZipDone, IrisEvent.FirstPhoto).forEach { assertEquals(Expression.PROUD, r(it).expression) }
    }
    @Test fun onboardingPagesHaveOwnLines() {
        assertEquals(setOf(IrisLine.ONBOARD_1, IrisLine.ONBOARD_2, IrisLine.ONBOARD_3), (0..2).map { r(IrisEvent.Onboarding(it)).line }.toSet())
    }
    @Test fun tapsCycleAndGoDizzy() {
        assertEquals(4, IrisBrain.tapPool.size)
        assertEquals(IrisBrain.tapPool[1], IrisBrain.tapReaction(5, 1))
        assertEquals(IrisBrain.dizzy, IrisBrain.tapReaction(0, 5))
        assertEquals(Action.DIZZY, IrisBrain.dizzy.action)
    }
    @Test fun tenEmotions() { assertEquals(10, Expression.values().size) }
}
