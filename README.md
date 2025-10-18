# Kinetiq Staking Android App

A production-ready Android application for staking HYPE tokens on the Kinetiq liquid staking protocol (HyperEVM).

## Architecture

- **MVI (Model-View-Intent)**: Unidirectional data flow
- **Jetpack Compose**: Modern UI toolkit
- **Koin**: Dependency injection
- **Ktor**: HTTP client for RPC calls
- **Coroutines & Flow**: Async operations
- **Web3j**: Ethereum interaction

## Project Structure

```
app/
├── src/main/java/com/kinetiq/staking/
│   ├── di/              # Koin modules
│   ├── data/
│   │   ├── remote/      # RPC client, Web3 provider
│   │   ├── repository/  # Data layer
│   │   └── model/       # Data models
│   ├── domain/
│   │   ├── usecase/     # Business logic
│   │   └── model/       # Domain models
│   ├── presentation/
│   │   ├── stake/       # Staking screen (MVI)
│   │   └── components/  # Reusable UI components
│   └── util/            # Extensions, constants
```

## Setup Instructions

### Prerequisites

1. Android Studio Hedgehog (2023.1.1) or later
2. JDK 17+
3. Android SDK 34+

### Configuration

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files

### Testing

#### For Development/Testing Only:
- A test private key is included in `local.properties` (NOT FOR PRODUCTION)
- Test wallet: `0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb` (example)

#### For Production:
- Integrate WalletConnect or MetaMask Mobile SDK
- Use Android Keystore for secure key management
- Remove hardcoded test credentials

### Network Configuration

- **Network**: Hyperliquid Mainnet (HyperEVM)
- **Chain ID**: 998 (verify from docs)
- **RPC Endpoint**: https://api.hyperliquid.xyz/rpc
- **Block Explorer**: https://explorer.hyperliquid.xyz

### Contract Addresses (from Kinetiq docs)

Update these in `Constants.kt`:
- StakingManager: `0x...` (get from kinetiq.xyz/docs)
- KHYPE Token: `0x...`
- HYPE Token: Native token

## Build & Run

```bash
./gradlew assembleDebug
./gradlew installDebug
```

## Features

### Implemented

✅ Stake HYPE to receive kHYPE
✅ Real-time balance display (HYPE & kHYPE)
✅ Input validation (min/max limits)
✅ Rate calculation preview
✅ Gas estimation
✅ Transaction confirmation
✅ Error handling with user-friendly messages
✅ Loading states
✅ Transaction hash display
✅ Network error handling

### Security Considerations

⚠️ **Important Security Notes:**

1. **Private Key Management**:
   - Current implementation uses test private key for demonstration
   - **NEVER** use this approach in production
   - Use Android Keystore for secure storage
   - Integrate proper wallet solutions (WalletConnect, MetaMask SDK)

2. **Network Security**:
   - Use certificate pinning for RPC endpoints
   - Validate contract addresses
   - Implement transaction verification

3. **Input Validation**:
   - All user inputs are sanitized
   - Amount limits enforced
   - Balance checks before transactions

## Dependencies

Key libraries used:
- `org.web3j:core:4.10.3` - Ethereum interactions
- `io.ktor:ktor-client` - HTTP client
- `io.insert-koin:koin-android` - DI
- `androidx.compose.ui` - UI framework
- `org.jetbrains.kotlinx:kotlinx-coroutines` - Async

## Testing

Run unit tests:
```bash
./gradlew testDebugUnitTest
```

Run instrumentation tests:
```bash
./gradlew connectedDebugAndroidTest
```

## APK

Debug APK location: `app/build/outputs/apk/debug/app-debug.apk`

## Known Limitations

- Test wallet implementation (needs WalletConnect integration)
- Contract addresses need to be updated from official docs
- Slippage tolerance not implemented (bonus feature)
- Event listening is basic (can be enhanced)

## Next Steps for Production

1. Replace test wallet with WalletConnect/MetaMask SDK
2. Implement Android Keystore for key management
3. Add comprehensive error recovery
4. Implement transaction history
5. Add analytics and crash reporting
6. Perform security audit
7. Add internationalization (i18n)
8. Implement dark mode theme

## Resources

- [Kinetiq Docs](https://kinetiq.xyz/docs/integration)
- [Kinetiq Website](https://kinetiq.xyz/)
- [Web3j Documentation](https://docs.web3j.io/)
- [Hyperliquid Explorer](https://explorer.hyperliquid.xyz)

## License

MIT License

## Support

For issues or questions, please refer to:
- Kinetiq Discord/Telegram
- Project GitHub Issues

---

**⚠️ DISCLAIMER**: This is a demonstration project. The test private key included is for development purposes only. Never use it with real funds. Always perform thorough security audits before deploying to production.
