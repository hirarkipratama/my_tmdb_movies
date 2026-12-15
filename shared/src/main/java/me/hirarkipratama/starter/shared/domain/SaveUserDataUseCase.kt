package me.hirarkipratama.starter.shared.domain

import me.hirarkipratama.starter.core.base.BaseUseCase
import me.hirarkipratama.starter.core.wrapper.ViewResource
import me.hirarkipratama.starter.shared.data.model.response.UserResponse
import me.hirarkipratama.starter.shared.repository.UserPreferenceRepository
import me.hirarkipratama.starter.shared.utils.ext.suspendSubscribe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
Example Dummy
 **/
class SaveUserDataUseCase(
    private val repository: UserPreferenceRepository,
    dispatcher: CoroutineDispatcher
) : BaseUseCase<SaveUserDataUseCase.Param, Boolean>(dispatcher) {

    override suspend fun execute(param: Param?): Flow<ViewResource<Boolean>> {
        return flow {
            param?.let {
                repository.setCurrentUser(param.user).collect {
                    it.suspendSubscribe(
                        doOnSuccess = {
                            emit(ViewResource.Success(true))

                        }, doOnError = {
                            emit(ViewResource.Error(IllegalStateException("Failed when save local data")))
                        })
                }
            }
        }
    }

    data class Param(val user: UserResponse)
}