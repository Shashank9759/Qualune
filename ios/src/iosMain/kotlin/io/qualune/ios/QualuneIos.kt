package io.qualune.ios

import io.qualune.api.QualuneConfig

object QualuneIos {
    fun create(): QualuneIosPlayer = create(QualuneConfig())

    fun create(config: QualuneConfig): QualuneIosPlayer =
        QualuneIosPlayer.create(config)
}
