package com.kinetiq.staking.di

import com.kinetiq.staking.data.remote.ContractInteractor
import com.kinetiq.staking.data.remote.Web3Provider
import com.kinetiq.staking.data.repository.StakingRepository
import com.kinetiq.staking.domain.usecase.*
import com.kinetiq.staking.presentation.stake.StakingViewModel
import com.kinetiq.staking.util.Constants
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Network module - Web3 and blockchain related dependencies
 */
val networkModule = module {
    single {
        Web3Provider(
            rpcUrl = Constants.HYPERLIQUID_RPC_URL
        ).apply {
            initialize(Constants.TEST_PRIVATE_KEY)
        }
    }
    
    single {
        ContractInteractor(
            web3Provider = get()
        )
    }
}

/**
 * Repository module - Data layer dependencies
 */
val repositoryModule = module {
    single {
        StakingRepository(
            web3Provider = get(),
            contractInteractor = get()
        )
    }
}

/**
 * Use case module - Business logic dependencies
 */
val useCaseModule = module {
    factory {
        GetWalletBalanceUseCase(
            repository = get()
        )
    }
    
    factory {
        GetStakingInfoUseCase(
            repository = get()
        )
    }
    
    factory {
        ValidateStakeAmountUseCase(
            repository = get()
        )
    }
    
    factory {
        PreviewStakeUseCase(
            repository = get()
        )
    }
    
    factory {
        ExecuteStakeUseCase(
            repository = get()
        )
    }
    
    factory {
        CheckNetworkConnectionUseCase(
            repository = get()
        )
    }
}

/**
 * ViewModel module - Presentation layer dependencies
 */
val viewModelModule = module {
    viewModel {
        StakingViewModel(
            getWalletBalance = get(),
            getStakingInfo = get(),
            validateStakeAmount = get(),
            previewStake = get(),
            executeStake = get(),
            checkNetworkConnection = get()
        )
    }
}

/**
 * All modules combined
 */
val appModules = listOf(
    networkModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)
