package com.vidalwannabe.cicada

import com.vidalwannabe.cicada.logic.utils.LrcUtils
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcUtilsTest {

    @Test
    fun emptyInEmptyOut() {
        assertTrue(LrcUtils.parseLrcString("", false).isEmpty())
    }

}