package io.qualune.benchmark

import io.qualune.abr.simulation.SimulationConfig

/**
 * JVM entry point used by Gradle `:benchmark:run`.
 */
object AbrSimulationRunner {

    @JvmStatic
    fun main(args: Array<String>) {
        val runs = args.firstOrNull()?.toIntOrNull() ?: 10
        val report = BenchmarkRunner.run(
            runsPerProfile = runs,
            simulationConfig = SimulationConfig(durationSec = 60.0, initialBufferSec = 15.0),
        )
        println(report.formatMarkdown())
    }
}
