package me.hirarkipratama.starter.core.base

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleObserver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.hirarkipratama.starter.core.wrapper.ViewResource

abstract class BaseViewModel(application: Application) : AndroidViewModel(application),
    LifecycleObserver {

    private val _apiResponse = MutableStateFlow<ViewResource<BaseResponse>>(ViewResource.Empty())
    val apiResponse: StateFlow<ViewResource<BaseResponse>> = _apiResponse.asStateFlow()

    private val _forceLogout = MutableStateFlow(false)
    val forceLogout: StateFlow<Boolean> = _forceLogout.asStateFlow()

    protected fun emitApiResponse(response: ViewResource<BaseResponse>) {
        _apiResponse.value = response
    }

    fun clearAllSession() {
        _forceLogout.value = true
    }

}