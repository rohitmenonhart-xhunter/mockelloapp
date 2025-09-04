# 🪟 Windows Build Guide - Mockello Authenticator

<div align="center">
  <h2>🔨 Building Windows Installer on Different Platforms</h2>
  <p><strong>Complete guide for creating Windows installers from macOS, Linux, and Windows</strong></p>
  
  ![Cross Platform](https://img.shields.io/badge/Cross_Platform-macOS%20%7C%20Linux%20%7C%20Windows-blue?style=for-the-badge)
  ![Tauri](https://img.shields.io/badge/Tauri-2.0-blue?style=for-the-badge&logo=tauri)
</div>

---

## 🎯 **Current Status**

✅ **macOS Build**: Successfully builds Tauri binary  
❌ **Windows Installer**: Requires Windows environment for MSI/NSIS creation  
⚠️ **Cross-compilation**: Limited support for Windows installers from macOS/Linux  

---

## 🛠️ **Build Options**

### **Option 1: Build on Windows (Recommended)**

**Requirements:**
```bash
# Windows 10/11 with development tools
✅ Node.js 18+
✅ npm 9+
✅ Rust 1.89+
✅ Microsoft Visual Studio Build Tools
✅ Windows SDK
```

**Build Steps:**
```bash
# Clone the repository
git clone <repository-url>
cd mockello_authenticator

# Install dependencies
npm install

# Build the application
npm run build:installer

# Output: Windows installers in src-tauri/target/release/bundle/
# - MSI: Mockello Authenticator_1.0.0_x64_en-US.msi
# - NSIS: Mockello Authenticator_1.0.0_x64-setup.exe
```

### **Option 2: GitHub Actions (CI/CD)**

Create `.github/workflows/build-windows.yml`:

```yaml
name: Build Windows Installer

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build-windows:
    runs-on: windows-latest
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Setup Node.js
      uses: actions/setup-node@v4
      with:
        node-version: '18'
        
    - name: Setup Rust
      uses: dtolnay/rust-toolchain@stable
      
    - name: Install dependencies
      run: npm install
      
    - name: Build application
      run: npm run build:installer
      
    - name: Upload installers
      uses: actions/upload-artifact@v4
      with:
        name: windows-installers
        path: |
          src-tauri/target/release/bundle/msi/*.msi
          src-tauri/target/release/bundle/nsis/*.exe
```

### **Option 3: Docker with Wine (Advanced)**

**⚠️ Experimental - Not recommended for production**

```dockerfile
FROM ubuntu:22.04

# Install Wine and dependencies
RUN apt-get update && apt-get install -y \
    wine64 \
    wget \
    curl \
    build-essential

# Install Node.js
RUN curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
RUN apt-get install -y nodejs

# Install Rust
RUN curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh -s -- -y
ENV PATH="/root/.cargo/bin:${PATH}"

# Add Windows target
RUN rustup target add x86_64-pc-windows-msvc

# Copy and build application
COPY . /app
WORKDIR /app
RUN npm install
RUN npm run build
# Note: Windows installer creation may not work reliably in Wine
```

### **Option 4: Virtual Machine**

**Setup Windows VM:**
```bash
# 1. Download Windows 10/11 ISO
# 2. Create VM with VirtualBox/VMware/Parallels
# 3. Install Windows with development tools
# 4. Clone repository and build normally
```

---

## 🔧 **Windows Environment Setup**

### **Install Development Tools**

**1. Visual Studio Build Tools:**
```bash
# Download and install Visual Studio Installer
# Select "C++ build tools" workload
# Include: MSVC compiler, Windows SDK, CMake tools
```

**2. Rust Installation:**
```bash
# Download and run rustup-init.exe
# Select default installation
# Verify: rustc --version
```

**3. Node.js Setup:**
```bash
# Download Node.js LTS from nodejs.org
# Install with npm included
# Verify: node --version && npm --version
```

### **Build Environment Verification**

```bash
# Check all required tools
node --version          # Should be 18+
npm --version           # Should be 9+
rustc --version         # Should be 1.89+
cargo --version         # Should be 1.89+

# Check Windows-specific tools
where cl                # MSVC compiler
where link              # MSVC linker
```

---

## 📦 **Installer Configuration**

### **MSI Installer Settings**

```json
"wix": {
  "language": ["en-US"],
  "skipWebviewInstall": false,
  "enableElevatedUpdateTask": false,
  "bannerPath": "assets/banner.bmp",
  "dialogImagePath": "assets/dialog.bmp"
}
```

**Features:**
- ✅ Windows Installer compatibility
- ✅ Group Policy deployment
- ✅ Silent installation support
- ✅ Automatic uninstaller registration
- ✅ Enterprise-friendly

### **NSIS Installer Settings**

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

**Features:**
- ✅ Custom branding and UI
- ✅ Smaller installer size
- ✅ Portable installation options
- ✅ User-friendly interface
- ✅ Advanced scripting capabilities

---

## 🚀 **Build Output**

### **Expected Files**

After successful build on Windows:

```
src-tauri/target/release/bundle/
├── msi/
│   ├── Mockello Authenticator_1.0.0_x64_en-US.msi     # MSI Installer (~20MB)
│   └── Mockello Authenticator.wxs                      # WiX source file
└── nsis/
    ├── Mockello Authenticator_1.0.0_x64-setup.exe     # NSIS Installer (~18MB)
    └── installer.nsi                                   # NSIS script file
```

### **File Details**

**MSI Installer:**
- **Size**: ~20MB
- **Target**: Windows 10/11 x64
- **Features**: Silent install, Group Policy, Enterprise deployment
- **Installation**: `msiexec /i "installer.msi" /quiet`

**NSIS Installer:**
- **Size**: ~18MB  
- **Target**: Windows 10/11 x64
- **Features**: Custom UI, portable options, user-friendly
- **Installation**: Double-click to run setup wizard

---

## 🔒 **Code Signing (Production)**

### **Certificate Requirements**

**For Production Distribution:**
```bash
# Obtain code signing certificate from:
# - DigiCert, Sectigo, GlobalSign (recommended)
# - Self-signed certificates (development only)

# Certificate types:
# - Standard Code Signing: Basic trust
# - EV Code Signing: Extended validation, highest trust
```

### **Signing Process**

**Using SignTool (Windows):**
```bash
# Sign MSI installer
signtool sign /f certificate.pfx /p password /t http://timestamp.digicert.com installer.msi

# Sign NSIS installer  
signtool sign /f certificate.pfx /p password /t http://timestamp.digicert.com setup.exe

# Verify signatures
signtool verify /pa installer.msi
signtool verify /pa setup.exe
```

**Automated Signing in Build:**
```json
"windows": {
  "certificateThumbprint": "YOUR_CERT_THUMBPRINT",
  "digestAlgorithm": "sha256", 
  "timestampUrl": "http://timestamp.digicert.com"
}
```

---

## 🐛 **Troubleshooting**

### **Common Issues**

**Build Fails on Windows:**
```bash
# Issue: MSVC not found
# Solution: Install Visual Studio Build Tools

# Issue: Windows SDK missing
# Solution: Install Windows 10/11 SDK

# Issue: Rust target missing
# Solution: rustup target add x86_64-pc-windows-msvc
```

**Installer Creation Fails:**
```bash
# Issue: WiX toolset not found
# Solution: Tauri includes WiX, ensure proper installation

# Issue: NSIS not available
# Solution: Tauri bundles NSIS, check configuration

# Issue: Icon files missing
# Solution: Ensure icon files exist in src-tauri/icons/
```

**Runtime Issues:**
```bash
# Issue: SmartScreen warning
# Solution: Code sign the installer

# Issue: Antivirus false positive
# Solution: Submit to antivirus vendors, use code signing

# Issue: Installation fails
# Solution: Run as administrator, check Windows version
```

### **Debug Build**

```bash
# Build in debug mode for troubleshooting
npm run tauri build -- --debug

# Enable verbose logging
$env:RUST_LOG="tauri=debug"
npm run tauri build

# Check build logs
Get-Content src-tauri/target/release/build/*/out/build.log
```

---

## 📊 **Performance Metrics**

### **Build Times (Windows)**

```
Frontend Build:     ~45 seconds
Rust Compilation:   ~3-7 minutes
MSI Creation:       ~45 seconds
NSIS Creation:      ~30 seconds
Total Build Time:   ~5-9 minutes
```

### **System Requirements**

**Build Machine:**
```
OS:                 Windows 10/11
RAM:                8GB minimum, 16GB recommended
Disk Space:         5GB free space
CPU:                Multi-core recommended for faster builds
```

**Target Systems:**
```
OS:                 Windows 10 (1903+) or Windows 11
RAM:                4GB minimum
Disk Space:         100MB for installation
Architecture:       x64 (64-bit)
```

---

## 🎯 **Deployment Strategy**

### **Distribution Channels**

**Direct Download:**
- Host installers on company website
- Provide both MSI and NSIS options
- Include checksums for verification

**Microsoft Store:**
- Package as MSIX for Store submission
- Automatic updates and trusted installation
- Wider user reach and discoverability

**Enterprise Deployment:**
- Use MSI for Group Policy deployment
- SCCM/Intune distribution
- Silent installation with parameters

### **Update Mechanism**

**Built-in Updater:**
```rust
// Add to Cargo.toml
tauri-plugin-updater = "2"

// Configure auto-updates
"updater": {
  "active": true,
  "endpoints": ["https://releases.mockello.com/{{target}}/{{current_version}}"],
  "dialog": true,
  "pubkey": "YOUR_PUBLIC_KEY"
}
```

---

## ✅ **Pre-Release Checklist**

### **Before Building**

- [ ] Update version numbers in all files
- [ ] Test application functionality thoroughly
- [ ] Verify icon files are present and correct
- [ ] Review installer configuration
- [ ] Prepare code signing certificate

### **Build Process**

- [ ] Clean previous builds
- [ ] Build on clean Windows environment
- [ ] Verify both MSI and NSIS installers created
- [ ] Test installers on clean Windows VM
- [ ] Sign installers with code signing certificate

### **Post-Build Testing**

- [ ] Install and uninstall testing
- [ ] Application functionality verification
- [ ] Windows Defender/SmartScreen testing
- [ ] Antivirus scanning and submission
- [ ] User acceptance testing

---

## 🎉 **Success Metrics**

### **Build Success Indicators**

✅ **Frontend builds** without errors or warnings  
✅ **Rust compilation** completes successfully  
✅ **Both MSI and NSIS** installers are created  
✅ **File sizes** are within expected ranges  
✅ **Installers work** on clean Windows systems  

### **Quality Assurance**

✅ **Installation** completes without errors  
✅ **Application launches** and functions correctly  
✅ **Uninstallation** removes all files cleanly  
✅ **No antivirus** false positives  
✅ **SmartScreen warnings** minimized with signing  

---

<div align="center">
  <h2>🎯 Ready for Windows Distribution!</h2>
  <p><strong>Professional Windows installers for enterprise and consumer use</strong></p>
  
  <br/>
  
  **🏢 Built by Mockello - AI + Full-Stack Development**
</div>
