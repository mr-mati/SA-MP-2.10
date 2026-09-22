package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.annotation.Keep

@Keep
class PlayerScoreItem(
    @JvmField val id: Int,
    @JvmField val name: String,
    @JvmField val score: Int,
    @JvmField val ping: Int,
    @JvmField val isLocalPlayer: Boolean
)

