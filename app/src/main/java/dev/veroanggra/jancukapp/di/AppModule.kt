package dev.veroanggra.jancukapp.di

import androidx.room.Room
import dev.veroanggra.jancukapp.data.local.JancukDatabase
import dev.veroanggra.jancukapp.data.network.DynamicFormRemoteDataSource
import dev.veroanggra.jancukapp.data.network.GeminiRemoteDataSource
import dev.veroanggra.jancukapp.data.network.GoogleFormRemoteDataSource
import dev.veroanggra.jancukapp.data.ondevice.JancukOnDeviceTools
import dev.veroanggra.jancukapp.data.ondevice.OnDeviceAgentDataSource
import dev.veroanggra.jancukapp.data.repository.AgentRepositoryImpl
import dev.veroanggra.jancukapp.data.repository.DynamicFormRepositoryImpl
import dev.veroanggra.jancukapp.data.repository.FeedbackRepositoryImpl
import dev.veroanggra.jancukapp.data.repository.HybridAgentRepositoryImpl
import dev.veroanggra.jancukapp.data.repository.NoteRepositoryImpl
import dev.veroanggra.jancukapp.data.repository.RideRepositoryImpl
import dev.veroanggra.jancukapp.demo.DemoScript
import dev.veroanggra.jancukapp.domain.repository.AgentRepository
import dev.veroanggra.jancukapp.domain.repository.DynamicFormRepository
import dev.veroanggra.jancukapp.domain.repository.FeedbackRepository
import dev.veroanggra.jancukapp.domain.repository.NoteRepository
import dev.veroanggra.jancukapp.domain.repository.RideRepository
import dev.veroanggra.jancukapp.domain.usecase.GetRideEstimateUseCase
import dev.veroanggra.jancukapp.domain.usecase.GetSessionNotesUseCase
import dev.veroanggra.jancukapp.domain.usecase.LoadFeedbackFormUseCase
import dev.veroanggra.jancukapp.domain.usecase.SaveSessionNoteUseCase
import dev.veroanggra.jancukapp.domain.usecase.SendAgentMessageUseCase
import dev.veroanggra.jancukapp.domain.usecase.SubmitDynamicFeedbackUseCase
import dev.veroanggra.jancukapp.domain.usecase.SubmitEventFeedbackUseCase
import dev.veroanggra.jancukapp.ui.workspace.ChatViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Local persistence (session notes survive restarts/process death).
    single { Room.databaseBuilder(get(), JancukDatabase::class.java, "jancuk.db").build() }
    single { get<JancukDatabase>().noteDao() }

    // Network / data sources.
    // GeminiRemoteDataSource and OnDeviceAgentDataSource are `factory`, not
    // `single`: each owns one chat session (cloud or on-device), and each
    // "New Chat" needs its own history.
    factory { GeminiRemoteDataSource() }
    single { GoogleFormRemoteDataSource() }
    single { DynamicFormRemoteDataSource() }
    factory { JancukOnDeviceTools(get(), get(), get(), get(), get(), get()) }
    factory { OnDeviceAgentDataSource(get()) }

    // Repositories.
    single<RideRepository> { RideRepositoryImpl() }
    single<NoteRepository> { NoteRepositoryImpl(get()) }
    single<FeedbackRepository> { FeedbackRepositoryImpl(get()) }
    single<DynamicFormRepository> { DynamicFormRepositoryImpl(get()) }
    // AgentRepositoryImpl (cloud) is the fallback HybridAgentRepositoryImpl
    // reaches for when on-device Gemini Nano can't serve a request — see
    // its kdoc. The AgentRepository binding is the hybrid router, not the
    // cloud implementation directly.
    factory { AgentRepositoryImpl(get(), get(), get(), get(), get(), get(), get()) }
    factory { DemoScript(get(), get()) }
    factory<AgentRepository> { HybridAgentRepositoryImpl(get(), get(), get()) }

    // Use cases.
    factory { GetRideEstimateUseCase(get()) }
    factory { SaveSessionNoteUseCase(get()) }
    factory { GetSessionNotesUseCase(get()) }
    factory { SubmitEventFeedbackUseCase(get()) }
    factory { LoadFeedbackFormUseCase(get()) }
    factory { SubmitDynamicFeedbackUseCase(get()) }
    factory { SendAgentMessageUseCase(get()) }

    // View models. initialInputText is a runtime nav param, passed via parametersOf.
    viewModel { (initialInputText: String) -> ChatViewModel(get(), initialInputText) }
}
