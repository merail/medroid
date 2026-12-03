package merail.tools.network.impl.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import merail.tools.network.api.INetworkDiagnostics
import merail.tools.network.impl.repository.NetworkDiagnostics
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkModule {

    @Binds
    @Singleton
    fun bindNetworkDiagnostics(impl: NetworkDiagnostics): INetworkDiagnostics
}
