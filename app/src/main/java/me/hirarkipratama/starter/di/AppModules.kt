package me.hirarkipratama.starter.di

import me.hirarkipratama.starter.core.base.BaseModules
import me.hirarkipratama.starter.router.ActivityRouterImpl
import me.hirarkipratama.starter.shared.router.ActivityRouter
import org.koin.core.module.Module
import org.koin.dsl.module

object AppModules : BaseModules {
    override fun getModules(): List<Module> = listOf(routers)

    val routers: Module = module {
        single<ActivityRouter> { ActivityRouterImpl() }
    }
}