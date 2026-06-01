package nl.ktools.kdash

import kotlin.test.Test
import kotlin.test.assertNotNull

class KDashTest {
    @Test fun appHasAGreeting() {
        val classUnderTest = KDash()
        assertNotNull(classUnderTest.kubeConfigPath, "app should have a path")
    }
}
