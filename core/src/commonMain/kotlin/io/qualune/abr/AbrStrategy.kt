package io.qualune.abr

import io.qualune.abr.model.AbrDecision
import io.qualune.abr.model.AbrInput

interface AbrStrategy {
    fun decide(input: AbrInput, lastSwitchTimeMs: Long): AbrDecision
}
