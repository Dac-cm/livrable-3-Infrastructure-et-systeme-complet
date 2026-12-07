package ca.uottawa.car_hms.contracts.steps

import io.cucumber.java.Before

class Hooks {
    @Before
    fun reset() {
        TestWorld.reset()
    }
}
