package merail.tools.devtoolbox.impl.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import merail.tools.devtoolbox.api.IColorTool
import merail.tools.devtoolbox.api.IConverterTool
import merail.tools.devtoolbox.api.IEncodingTool
import merail.tools.devtoolbox.api.IGeneratorTool
import merail.tools.devtoolbox.api.IRegexTool
import merail.tools.devtoolbox.impl.repository.ColorTool
import merail.tools.devtoolbox.impl.repository.ConverterTool
import merail.tools.devtoolbox.impl.repository.EncodingTool
import merail.tools.devtoolbox.impl.repository.GeneratorTool
import merail.tools.devtoolbox.impl.repository.RegexTool
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DevToolboxModule {

    @Binds
    @Singleton
    fun bindEncodingTool(impl: EncodingTool): IEncodingTool

    @Binds
    @Singleton
    fun bindRegexTool(impl: RegexTool): IRegexTool

    @Binds
    @Singleton
    fun bindGeneratorTool(impl: GeneratorTool): IGeneratorTool

    @Binds
    @Singleton
    fun bindColorTool(impl: ColorTool): IColorTool

    @Binds
    @Singleton
    fun bindConverterTool(impl: ConverterTool): IConverterTool
}
