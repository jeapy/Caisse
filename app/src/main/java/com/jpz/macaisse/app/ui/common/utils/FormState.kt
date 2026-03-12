package com.jpz.macaisse.app.ui.common.utils

sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    object Ready : FormState()
    object Saving : FormState()
    data class Saved(val message: String) : FormState()
    data class Error(val message: String) : FormState()
}
