#!/bin/bash

# Android Flow Lifecycle Demo Build Script

echo "Building Android Flow Lifecycle Demo..."

# Make gradlew executable
chmod +x gradlew

# Clean and build
./gradlew clean
./gradlew build

echo "Build completed!"
echo ""
echo "To run the app:"
echo "1. Connect an Android device or start an emulator"
echo "2. Run: ./gradlew installDebug"
echo "3. Or open the project in Android Studio"