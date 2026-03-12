package com.jpz.macaisse.app.ui.common.utils

sealed class NavigationEvent {
    object NavigateBack : NavigationEvent()
    data class NavigateToEdit(val id: Long) : NavigationEvent()
}