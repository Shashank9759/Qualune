package io.qualune.abr

import io.qualune.manifest.model.Representation

internal object AbrTestFixtures {

    val representations = listOf(
        rep("400k", 400_000, 640, 360),
        rep("800k", 800_000, 854, 480),
        rep("1.5M", 1_500_000, 1280, 720),
        rep("2.5M", 2_500_000, 1280, 720),
        rep("4M", 4_000_000, 1920, 1080),
    )

    fun rep(id: String, bitrateBps: Long, width: Int, height: Int): Representation =
        Representation(
            id = id,
            bitrateBps = bitrateBps,
            width = width,
            height = height,
            codecs = "avc1.test",
            frameRate = 30f,
            segmentTemplate = null,
            initializationUrl = null,
            mediaPlaylistUrl = null,
        )
}
