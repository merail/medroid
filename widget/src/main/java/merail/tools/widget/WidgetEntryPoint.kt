package merail.tools.widget

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import merail.tools.core.ILogger
import merail.tools.devtoolbox.api.IGeneratorTool
import merail.tools.info.api.IDeviceDataInformer
import merail.tools.info.api.IOsDataInformer
import merail.tools.network.api.INetworkDiagnostics

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface WidgetEntryPoint {
    val networkDiagnostics: INetworkDiagnostics
    val osDataInformer: IOsDataInformer
    val deviceDataInformer: IDeviceDataInformer
    val generatorTool: IGeneratorTool
    val logger: ILogger
}
