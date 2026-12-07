package com.example.liftquest.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

//==========================================
// XP engine tests
//==========================================
class XpEngineTest {

    @Test
    fun setXp_isCappedAtThirty() {
        assertEquals(30, XpEngine.setXp(50, 60.0, null))
    }

    @Test
    fun setXp_addsOnePerRep() {
        assertEquals(18, XpEngine.setXp(8, 60.0, null))
    }

    @Test
    fun noBaseline_meansNoModifier() {
        assertEquals(1.0, XpEngine.weightMultiplier(100.0, null), 0.0001)
    }

    @Test
    fun baseline_needsEnoughSets() {
        assertNull(XpEngine.baselineWeight(listOf(50.0, 50.0, 50.0, 50.0, 50.0)))
        assertEquals(50.0, XpEngine.baselineWeight(List(6) { 50.0 })!!, 0.0001)
    }

    @Test
    fun weightWithinBand_isNeutral() {
        assertEquals(1.0, XpEngine.weightMultiplier(105.0, 100.0), 0.0001)
    }

    @Test
    fun heavierWeight_isRewarded() {
        assertEquals(1.2, XpEngine.weightMultiplier(130.0, 100.0), 0.0001)
    }

    @Test
    fun reward_isCapped() {
        assertEquals(1.5, XpEngine.weightMultiplier(200.0, 100.0), 0.0001)
    }

    @Test
    fun lighterWeight_isPenalised() {
        assertEquals(0.8, XpEngine.weightMultiplier(70.0, 100.0), 0.0001)
    }

    @Test
    fun penalty_hasAFloor() {
        assertEquals(0.7, XpEngine.weightMultiplier(20.0, 100.0), 0.0001)
    }

    @Test
    fun streakBonus_isCapped() {
        assertEquals(10, XpEngine.streakBonus(1))
        assertEquals(30, XpEngine.streakBonus(3))
        assertEquals(50, XpEngine.streakBonus(9))
    }

    @Test
    fun levelInfo_atZeroXp() {
        val info = XpEngine.levelInfo(0)
        assertEquals(1, info.level)
        assertEquals(0, info.xpIntoLevel)
        assertEquals(100, info.xpForNextLevel)
    }

    @Test
    fun levelInfo_acrossLevels() {
        val info = XpEngine.levelInfo(350)
        assertEquals(3, info.level)
        assertEquals(50, info.xpIntoLevel)
        assertEquals(300, info.xpForNextLevel)
    }

    @Test
    fun rank_fromLevel() {
        assertEquals(Rank.BRONZE, Rank.forLevel(9))
        assertEquals(Rank.SILVER, Rank.forLevel(10))
        assertEquals(Rank.DIAMOND, Rank.forLevel(55))
    }
}
