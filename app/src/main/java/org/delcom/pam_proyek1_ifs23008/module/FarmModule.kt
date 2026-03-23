package org.delcom.pam_proyek1_ifs23008.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_proyek1_ifs23008.network.farm.service.FarmAppContainer
import org.delcom.pam_proyek1_ifs23008.network.farm.service.IFarmAppContainer
import org.delcom.pam_proyek1_ifs23008.network.farm.service.IFarmRepository

@Module
@InstallIn(SingletonComponent::class)
object FarmModule {

    @Provides
    fun provideFarmContainer(): IFarmAppContainer = FarmAppContainer()

    @Provides
    fun provideFarmRepository(container: IFarmAppContainer): IFarmRepository = container.repository
}
