package me.hirarkipratama.starter.shared.domain

import me.hirarkipratama.starter.core.base.BaseUseCase
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.core.wrapper.ViewResource
import me.hirarkipratama.starter.shared.data.model.mapper.UserMapper
import me.hirarkipratama.starter.shared.data.model.viewparam.UserViewParam
import me.hirarkipratama.starter.shared.repository.UserPreferenceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
Example Dummy
 **/
class GetCurrentUserUseCase(
    private val repository: UserPreferenceRepository,
    dispatcher: CoroutineDispatcher
) : BaseUseCase<Nothing, UserViewParam>(dispatcher) {

    override suspend fun execute(param: Nothing?): Flow<ViewResource<UserViewParam>> =
        repository.getCurrentUser().map {
            when (it) {
                is DataResource.Success -> {
                    ViewResource.Success(UserMapper.toViewParam(it.payload))
                }
                is DataResource.Error -> {
                    ViewResource.Error(it.exception)
                }
            }
        }
}