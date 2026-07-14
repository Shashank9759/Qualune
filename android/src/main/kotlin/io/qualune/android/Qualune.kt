package io.qualune.android

import android.content.Context
import io.qualune.api.QualuneConfig

object Qualune {
    fun create(
        context: Context,
        config: QualuneConfig = QualuneConfig(),
    ): QualunePlayer = QualunePlayer.create(context, config)
}
