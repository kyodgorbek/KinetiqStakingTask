# Quick Start Guide

## Setup in 5 Minutes

### 1. Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34

### 2. Open Project

```bash
cd KinetiqStaking
# Open in Android Studio or run:
./gradlew build
```

### 3. Update Contract Addresses

**CRITICAL**: Before running, update contract addresses in:

`app/src/main/java/com/kinetiq/staking/util/Constants.kt`

```kotlin
// Get these from https://kinetiq.xyz/docs/integration
const val STAKING_MANAGER_ADDRESS = "0x..."  // ← UPDATE THIS
const val KHYPE_TOKEN_ADDRESS = "0x..."      // ← UPDATE THIS
```

### 4. Run the App

```bash
./gradlew installDebug
# Or press Run in Android Studio
```

## First Time Usage

### Test Wallet Setup

The app comes with a test private key configured:

```kotlin
const val TEST_PRIVATE_KEY = "0x0000..."
```

⚠️ **WARNING**: This is for testing ONLY. Never use with real funds.

### Getting Test HYPE

1. If on testnet, use a faucet (if available)
2. If on mainnet, use a small amount for testing

### Making Your First Stake

1. Open the app
2. Check your HYPE balance is loaded
3. Enter an amount to stake (must be ≥ minimum)
4. Click "Preview" to see expected kHYPE
5. Click "Stake" to execute
6. Wait for confirmation (usually 2-10 seconds)
7. Check your new kHYPE balance

## Common Commands

### Build APK

```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Run Tests

```bash
# Unit tests
./gradlew testDebugUnitTest

# All tests
./gradlew test
```

### Clean Build

```bash
./gradlew clean build
```

### Check for Lint Issues

```bash
./gradlew lint
```

## Troubleshooting

### Gradle Sync Fails

```bash
# Clear cache
./gradlew clean
# In Android Studio: File > Invalidate Caches > Invalidate and Restart
```

### Build Errors

1. Check JDK version: `java -version` (should be 17)
2. Check Android SDK is installed
3. Sync project with Gradle files
4. Update Gradle wrapper: `./gradlew wrapper --gradle-version 8.2`

### App Crashes on Launch

1. Check Logcat in Android Studio
2. Verify contract addresses are set
3. Ensure internet permission is granted
4. Check network connectivity

### "Not connected" Error

1. Verify RPC URL is accessible
2. Check device internet connection
3. Try on a different network
4. Check if Hyperliquid RPC is operational

## Next Steps

1. **Read the full README.md** for detailed information
2. **Check IMPLEMENTATION_NOTES.md** for architecture details
3. **Update Constants.kt** with production values
4. **Integrate real wallet** (WalletConnect/MetaMask)
5. **Test thoroughly** before production use

## Quick Reference

### Key Files

- `MainActivity.kt` - App entry point
- `StakingScreen.kt` - Main UI
- `StakingViewModel.kt` - Business logic
- `Constants.kt` - Configuration
- `AppModule.kt` - Dependency injection

### Important Directories

- `app/src/main/java/` - Source code
- `app/src/main/res/` - Resources
- `app/build/outputs/apk/` - Built APKs

### Default Values

- Min Stake: 1 HYPE
- Max Stake: 1,000,000 HYPE
- Gas Limit: 300,000
- Chain ID: 998

## Getting Help

- Check the README.md
- Review IMPLEMENTATION_NOTES.md
- Check Kinetiq documentation
- Open a GitHub issue (if applicable)

---

Ready to stake! 🚀
