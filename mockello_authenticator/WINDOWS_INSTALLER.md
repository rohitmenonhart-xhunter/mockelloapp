# 🪟 Windows Installer Guide - Mockello Authenticator

<div align="center">
  <h2>🔐 Building Windows Installer for Mockello Authenticator</h2>
  <p><strong>Complete guide to create MSI and NSIS installers for Windows distribution</strong></p>
  
  ![Windows](https://img.shields.io/badge/Windows-MSI%20%7C%20NSIS-blue?style=for-the-badge&logo=windows)
  ![Tauri](https://img.shields.io/badge/Tauri-2.0-blue?style=for-the-badge&logo=tauri)
  ![Rust](https://img.shields.io/badge/Rust-1.89-orange?style=for-the-badge&logo=rust)
</div>

---

## 🎯 **Installer Types**

The Mockello Authenticator supports **two Windows installer formats**:

### **📦 MSI Installer**
- **Windows Installer** format (`.msi`)
- **Enterprise-friendly** with Group Policy support
- **Silent installation** capabilities
- **Automatic updates** through Windows Update
- **Recommended for corporate environments**

### **🚀 NSIS Installer**
- **Nullsoft Scriptable Install System** (`.exe`)
- **Smaller file size** and faster installation
- **Custom branding** and installation experience
- **Portable installation** options
- **Recommended for individual users**

---

## 🛠️ **Prerequisites**

### **Development Environment**
```bash
# Required tools
✅ Node.js 18+         # JavaScript runtime
✅ npm 9+              # Package manager
✅ Rust 1.89+          # Systems programming language
✅ Tauri CLI 2.0+      # Desktop app framework
```

### **Windows-Specific Requirements**
```bash
# For cross-compilation from macOS/Linux
✅ Windows target      # rustup target add x86_64-pc-windows-msvc
✅ MSVC toolchain      # Microsoft Visual C++ tools
✅ Windows SDK         # Windows development kit
```

### **Optional Tools**
```bash
# For code signing (production)
🔐 Code signing cert  # Authenticode certificate
🔐 SignTool.exe       # Microsoft signing utility
🔐 Windows SDK        # For signtool and other utilities
```

---

## 🚀 **Quick Build**

### **Option 1: Automated Script**
```bash
# Run the automated build script
./build-windows.sh

# This will:
# 1. Check environment
# 2. Install dependencies  
# 3. Build frontend
# 4. Build Tauri app
# 5. Create installers
```

### **Option 2: Manual Build**
```bash
# Install dependencies
npm install

# Build frontend
npm run build

# Build Tauri app with installers
npm run tauri:build

# Or build specifically for Windows
npm run tauri:build:windows
```

### **Option 3: Step-by-Step**
```bash
# 1. Ensure Rust environment
source "$HOME/.cargo/env"

# 2. Add Windows target (if cross-compiling)
rustup target add x86_64-pc-windows-msvc

# 3. Install Node dependencies
npm install

# 4. Build React frontend
npm run build

# 5. Build Tauri application
npm run tauri build
```

---

## 📁 **Build Output**

After successful build, installers will be located in:

```
src-tauri/target/release/bundle/
├── msi/
│   └── Mockello Authenticator_1.0.0_x64_en-US.msi    # MSI Installer
└── nsis/
    └── Mockello Authenticator_1.0.0_x64-setup.exe    # NSIS Installer
```

### **File Details**
```
📦 MSI Installer:
   Name: Mockello Authenticator_1.0.0_x64_en-US.msi
   Size: ~15-20 MB
   Type: Windows Installer Package
   Target: Windows 10/11 x64

🚀 NSIS Installer:
   Name: Mockello Authenticator_1.0.0_x64-setup.exe
   Size: ~12-18 MB  
   Type: Executable Installer
   Target: Windows 10/11 x64
```

---

## ⚙️ **Configuration Details**

### **App Configuration**
```json
{
  "productName": "Mockello Authenticator",
  "version": "1.0.0",
  "identifier": "com.mockello.authenticator",
  "publisher": "Mockello",
  "category": "Utility"
}
```

### **Window Settings**
```json
{
  "title": "Mockello Authenticator",
  "width": 400,
  "height": 600,
  "minWidth": 350,
  "minHeight": 500,
  "resizable": true,
  "maximizable": false
}
```

### **Bundle Configuration**
```json
{
  "targets": ["msi", "nsis"],
  "identifier": "com.mockello.authenticator",
  "publisher": "Mockello",
  "copyright": "© 2024 Mockello. All rights reserved.",
  "shortDescription": "Secure 2FA authenticator for Mockello services"
}
```

---

## 🔧 **Advanced Configuration**

### **MSI Customization**
```json
"wix": {
  "language": ["en-US"],
  "skipWebviewInstall": false,
  "enableElevatedUpdateTask": false,
  "bannerPath": "assets/banner.bmp",
  "dialogImagePath": "assets/dialog.bmp"
}
```

### **NSIS Customization**
```json
"nsis": {
  "license": "LICENSE.txt",
  "headerImage": "assets/header.bmp",
  "sidebarImage": "assets/sidebar.bmp",
  "installerIcon": "assets/installer.ico",
  "installMode": "perMachine",
  "languages": ["English"]
}
```

### **Code Signing (Production)**
```json
"windows": {
  "certificateThumbprint": "YOUR_CERT_THUMBPRINT",
  "digestAlgorithm": "sha256",
  "timestampUrl": "http://timestamp.digicert.com"
}
```

---

## 📋 **Installation Process**

### **MSI Installation**
```
1. User downloads: Mockello Authenticator_1.0.0_x64_en-US.msi
2. Double-click to run installer
3. Windows Installer launches
4. User accepts license agreement
5. Choose installation directory
6. Install application files
7. Create Start Menu shortcuts
8. Register uninstaller
9. Installation complete
```

### **NSIS Installation**
```
1. User downloads: Mockello Authenticator_1.0.0_x64-setup.exe
2. Double-click to run installer
3. Custom installer interface
4. Welcome screen with branding
5. License agreement
6. Installation directory selection
7. Installing files with progress
8. Create desktop/Start Menu shortcuts
9. Installation complete
```

---

## 🎯 **Distribution Options**

### **Direct Distribution**
- **Upload to website** for direct download
- **Email distribution** to specific users
- **USB/removable media** for offline installation
- **Network share** for corporate deployment

### **Microsoft Store**
- **MSIX packaging** for Store submission
- **Automatic updates** through Store
- **Trusted installation** source
- **Wider user reach**

### **Enterprise Deployment**
- **Group Policy** deployment (MSI)
- **System Center** distribution
- **Silent installation** with parameters
- **Centralized management**

---

## 🔒 **Security Considerations**

### **Code Signing**
```bash
# Sign the installer (requires certificate)
signtool sign /f certificate.pfx /p password /t http://timestamp.digicert.com installer.msi

# Verify signature
signtool verify /pa installer.msi
```

### **SmartScreen**
- **Microsoft Defender SmartScreen** may warn about unsigned apps
- **Code signing certificate** eliminates warnings
- **Extended Validation (EV)** certificates provide highest trust
- **Reputation building** over time reduces warnings

### **Antivirus**
- **False positives** possible with new executables
- **VirusTotal scanning** before distribution
- **Whitelist submissions** to major antivirus vendors
- **Digital signatures** reduce false positives

---

## 🚀 **Deployment Checklist**

### **Pre-Build**
- [ ] Verify all dependencies installed
- [ ] Update version numbers
- [ ] Test application functionality
- [ ] Review configuration settings
- [ ] Prepare assets (icons, images)

### **Build Process**
- [ ] Clean previous builds
- [ ] Build frontend successfully
- [ ] Build Tauri app without errors
- [ ] Verify installer creation
- [ ] Test installer functionality

### **Post-Build**
- [ ] Test installation on clean Windows VM
- [ ] Verify application launches correctly
- [ ] Test uninstallation process
- [ ] Check file associations
- [ ] Validate shortcuts creation

### **Distribution**
- [ ] Sign installers (production)
- [ ] Upload to distribution channels
- [ ] Update download links
- [ ] Notify users of new version
- [ ] Monitor installation success rates

---

## 🐛 **Troubleshooting**

### **Common Build Issues**

**Rust Not Found**
```bash
# Install Rust
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh
source "$HOME/.cargo/env"
```

**Windows Target Missing**
```bash
# Add Windows target
rustup target add x86_64-pc-windows-msvc
```

**Frontend Build Fails**
```bash
# Clear cache and rebuild
rm -rf node_modules dist
npm install
npm run build
```

**Tauri Build Errors**
```bash
# Update Tauri CLI
cargo install tauri-cli --locked
npm install @tauri-apps/cli@latest
```

### **Installation Issues**

**SmartScreen Warning**
- Expected for unsigned applications
- Users can click "More info" → "Run anyway"
- Code signing eliminates this warning

**Antivirus False Positive**
- Submit to antivirus vendor for analysis
- Add digital signature to reduce false positives
- Use established publisher identity

**Installation Fails**
- Check Windows version compatibility
- Verify user has administrator rights
- Try running installer as administrator

---

## 📊 **Build Statistics**

### **Typical Build Times**
```
Frontend Build:     ~30 seconds
Rust Compilation:   ~2-5 minutes
Installer Creation: ~30 seconds
Total Build Time:   ~3-6 minutes
```

### **File Sizes**
```
React Bundle:       ~1.5 MB (compressed)
Rust Binary:       ~8-12 MB
Total App Size:     ~15-20 MB
Installer Size:     ~15-25 MB
```

### **System Requirements**
```
Minimum:            Windows 10 x64
Recommended:        Windows 11 x64
RAM:                4 GB minimum, 8 GB recommended
Disk Space:         50 MB for installation
.NET Framework:     Not required (self-contained)
```

---

## 🎬 **Demo Installation**

### **Test Environment Setup**
```bash
# Create Windows VM for testing
1. Download Windows 10/11 ISO
2. Create VM with VirtualBox/VMware
3. Install Windows with default settings
4. Transfer installer to VM
5. Test installation process
```

### **Installation Demo Script**
```
1. Show installer file in Downloads
2. Double-click to launch installer
3. Walk through installation wizard
4. Show app launching from Start Menu
5. Demonstrate core functionality
6. Show uninstallation process
```

---

## 🏆 **Production Checklist**

### **Before Release**
- [ ] **Code signing certificate** acquired and configured
- [ ] **Version numbers** updated across all files
- [ ] **Testing completed** on multiple Windows versions
- [ ] **Documentation updated** with installation instructions
- [ ] **Support channels** prepared for user questions

### **Release Process**
- [ ] **Build signed installers** with production certificate
- [ ] **Upload to distribution** channels (website, store)
- [ ] **Update download links** and documentation
- [ ] **Announce release** through appropriate channels
- [ ] **Monitor installation** success and user feedback

---

## 📞 **Support**

### **Build Issues**
- **GitHub Issues**: Report build problems
- **Documentation**: Check Tauri documentation
- **Community**: Tauri Discord/Reddit communities

### **Distribution Issues**
- **Microsoft Support**: For Store-related issues
- **Code Signing**: Certificate authority support
- **Enterprise**: IT department consultation

---

<div align="center">
  <h2>🎉 Ready for Windows Distribution!</h2>
  <p><strong>Professional Windows installers for Mockello Authenticator</strong></p>
  <p><em>Enterprise-ready • User-friendly • Secure</em></p>
  
  <br/>
  
  **🏢 Built by Mockello - AI + Full-Stack Development**
</div>
