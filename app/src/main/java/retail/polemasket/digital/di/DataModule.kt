package retail.polemasket.digital.di

import retail.polemasket.digital.data.repository.BookingRepository
import retail.polemasket.digital.data.repository.OnboardingRepository
import retail.polemasket.digital.data.repository.ServiceRepository
import retail.polemasket.digital.data.repository.POLEMInstallRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    includes(databaseModule, dataStoreModule)

    single {
        OnboardingRepository(
            onboardingDataStoreManager = get(),
            coroutineDispatcher = get(DispatchersQualifiers.IO)
        )
    }

    single { ServiceRepository() }

    single {
        POLEMInstallRepository(
            context = androidContext(),
            coroutineDispatcher = get(DispatchersQualifiers.IO)
        )
    }

    single {
        BookingRepository(
            bookingDao = get(),
            coroutineDispatcher = get(DispatchersQualifiers.IO)
        )
    }
}