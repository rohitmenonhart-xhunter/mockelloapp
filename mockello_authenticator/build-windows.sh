#!/bin/bash

# Mockello Authenticator - Windows Installer Build Script
# This script builds the Windows installer for the Mockello Authenticator app

echo "🚀 Building Mockello Authenticator Windows Installer..."
echo "=================================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Check if Rust is installed
if ! command -v rustc &> /dev/null; then
    echo -e "${RED}❌ Rust is not installed. Please install Rust first:${NC}"
    echo "curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh"
    exit 1
fi

# Check if Node.js is installed
if ! command -v node &> /dev/null; then
    echo -e "${RED}❌ Node.js is not installed. Please install Node.js first.${NC}"
    exit 1
fi

echo -e "${BLUE}📋 Environment Check:${NC}"
echo "Node.js version: $(node --version)"
echo "npm version: $(npm --version)"
echo "Rust version: $(rustc --version)"
echo ""

# Install dependencies
echo -e "${YELLOW}📦 Installing dependencies...${NC}"
npm install
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Failed to install npm dependencies${NC}"
    exit 1
fi

# Build frontend
echo -e "${YELLOW}🔨 Building frontend...${NC}"
npm run build
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Failed to build frontend${NC}"
    exit 1
fi

# Add Windows target for cross-compilation (if not already added)
echo -e "${YELLOW}🎯 Adding Windows target...${NC}"
rustup target add x86_64-pc-windows-msvc 2>/dev/null || true

# Build Tauri app
echo -e "${YELLOW}⚡ Building Tauri application...${NC}"
npm run tauri build
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Failed to build Tauri application${NC}"
    exit 1
fi

# Check if installers were created
DIST_DIR="src-tauri/target/release/bundle"
MSI_FILE=""
NSIS_FILE=""

if [ -d "$DIST_DIR/msi" ]; then
    MSI_FILE=$(find "$DIST_DIR/msi" -name "*.msi" | head -1)
fi

if [ -d "$DIST_DIR/nsis" ]; then
    NSIS_FILE=$(find "$DIST_DIR/nsis" -name "*.exe" | head -1)
fi

echo ""
echo -e "${GREEN}✅ Build completed successfully!${NC}"
echo "=================================================="

if [ -n "$MSI_FILE" ]; then
    echo -e "${GREEN}🎉 MSI Installer created:${NC}"
    echo "   📁 $(basename "$MSI_FILE")"
    echo "   📂 $MSI_FILE"
    echo ""
fi

if [ -n "$NSIS_FILE" ]; then
    echo -e "${GREEN}🎉 NSIS Installer created:${NC}"
    echo "   📁 $(basename "$NSIS_FILE")"
    echo "   📂 $NSIS_FILE"
    echo ""
fi

echo -e "${BLUE}📋 Installer Details:${NC}"
echo "   App Name: Mockello Authenticator"
echo "   Version: 1.0.0"
echo "   Publisher: Mockello"
echo "   Target: Windows x64"
echo ""

if [ -n "$MSI_FILE" ] || [ -n "$NSIS_FILE" ]; then
    echo -e "${GREEN}🚀 Ready for distribution!${NC}"
    echo "   The installer(s) can be distributed to Windows users."
    echo "   Users can double-click to install the Mockello Authenticator."
else
    echo -e "${YELLOW}⚠️  No installers found in expected locations.${NC}"
    echo "   Check the build output above for any errors."
fi

echo "=================================================="
echo -e "${BLUE}🏢 Built by Mockello - AI + Full-Stack Development${NC}"
