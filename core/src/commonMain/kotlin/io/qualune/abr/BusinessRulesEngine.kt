package io.qualune.abr

import io.qualune.abr.model.SubscriptionTier
import io.qualune.abr.model.UserPolicy
import io.qualune.manifest.model.Representation

class BusinessRulesEngine {

    fun apply(userPolicy: UserPolicy, representations: List<Representation>): List<Representation> {
        if (representations.isEmpty()) return emptyList()

        var filtered = representations.toList()

        val tierCapBps = when (userPolicy.subscriptionTier) {
            SubscriptionTier.FREE -> 1_500_000L
            SubscriptionTier.BASIC -> 3_000_000L
            SubscriptionTier.PREMIUM -> null
        }
        val effectiveMaxBitrate = listOfNotNull(userPolicy.maxBitrateBps, tierCapBps).minOrNull()
        if (effectiveMaxBitrate != null) {
            filtered = filtered.filter { it.bitrateBps <= effectiveMaxBitrate }
        }

        userPolicy.minBitrateBps?.let { minBitrate ->
            filtered = filtered.filter { it.bitrateBps >= minBitrate }
        }

        val maxHeight = when {
            userPolicy.dataSaverMode -> userPolicy.maxResolution ?: 480
            else -> userPolicy.maxResolution
        }
        if (maxHeight != null) {
            val withinResolution = filtered.filter { it.height == 0 || it.height <= maxHeight }
            filtered = if (withinResolution.isNotEmpty()) withinResolution else listOf(filtered.minBy { it.bitrateBps })
        }

        return filtered.sortedBy { it.bitrateBps }.ifEmpty {
            listOf(representations.minBy { it.bitrateBps })
        }
    }
}
