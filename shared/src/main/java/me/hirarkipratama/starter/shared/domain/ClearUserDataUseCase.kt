package me.hirarkipratama.starter.shared.domain

import me.hirarkipratama.starter.core.base.BaseUseCase
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.core.wrapper.ViewResource
import me.hirarkipratama.starter.shared.repository.UserPreferenceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
Example Dummy
 **/
class ClearUserDataUseCase(
    private val repository: UserPreferenceRepository,
    dispatcher: CoroutineDispatcher
) : BaseUseCase<Any, Boolean>(dispatcher) {
    override suspend fun execute(param: Any?): Flow<ViewResource<Boolean>> {
        return repository.clearData().map {
            when (it) {
                is DataResource.Success -> {
                    ViewResource.Success(true)
                }
                else -> {
                    ViewResource.Error(it.exception)
                }
            }
        }
    }
}