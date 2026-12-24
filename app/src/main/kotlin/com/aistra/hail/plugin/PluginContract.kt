package com.aistra.hail.plugin

import com.aistra.hail.R

object PluginContract {
    const val EDIT_SETTING =
        "com.twofortyfouram.locale.intent.action.EDIT_SETTING"

    const val FIRE_SETTING =
        "com.twofortyfouram.locale.intent.action.FIRE_SETTING"

    const val EXTRA_BUNDLE =
        "com.twofortyfouram.locale.intent.extra.BUNDLE"

    const val EXTRA_BLURB =
        "com.twofortyfouram.locale.intent.extra.BLURB"

    const val KEY_TOKEN = "authorization_token"
    const val KEY_ACTION = "action"
    const val KEY_PACKAGES = "packages"

    const val FREEZE = "freeze"
    const val UNFREEZE = "unfreeze"
    const val TOGGLE = "toggle"



    val actions = listOf(
        FREEZE,
        UNFREEZE,
        TOGGLE
    )

    fun actionLabel(action: String): Int = when (action) {
        FREEZE -> R.string.action_freeze
        UNFREEZE -> R.string.action_unfreeze
        TOGGLE -> R.string.automation_toggle


        else -> R.string.automation_unknown
    }
}
