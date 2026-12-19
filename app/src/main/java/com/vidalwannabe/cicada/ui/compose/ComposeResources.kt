package com.vidalwannabe.cicada.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.LiveData

@Composable
internal fun <T> LiveData<T>.observeValue(): T? = observeAsState().value
