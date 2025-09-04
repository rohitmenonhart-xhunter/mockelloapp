# Mockello Authenticator

<div align="center">
  <img src="src-tauri/icons/icon.png" alt="Mockello Authenticator" width="128" height="128"/>
  
  <h3>🔐 Beautiful & Secure Desktop Authenticator</h3>
  
  <p>A modern, secure two-factor authentication app built with Tauri, React, and TypeScript</p>
  
  ![Tauri](https://img.shields.io/badge/Tauri-2.0-blue?style=for-the-badge&logo=tauri&logoColor=white)
  ![React](https://img.shields.io/badge/React-19.1-61DAFB?style=for-the-badge&logo=react&logoColor=white)
  ![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
  ![Framer Motion](https://img.shields.io/badge/Framer_Motion-12.0-0055FF?style=for-the-badge&logo=framer&logoColor=white)
</div>

---

## ✨ Features

### 🎨 **Beautiful Modern UI**
- **Dark Theme** - Sleek, professional dark interface
- **Smooth Animations** - Powered by Framer Motion
- **Responsive Design** - Optimized for desktop use
- **Mockello Branding** - Consistent with company identity

### 🔒 **Enterprise Security**
- **TOTP Support** - Industry-standard Time-based OTP
- **Multiple Algorithms** - SHA1, SHA256, SHA512
- **Local Storage** - All data stored securely on device
- **No Cloud Sync** - Complete privacy and control

### 📱 **User Experience**
- **QR Code Generation** - Create codes for other devices
- **One-Click Copy** - Quick clipboard integration
- **Real-time Updates** - Live countdown and code refresh
- **Toast Notifications** - Elegant user feedback

### ⚡ **Performance**
- **Native Performance** - Built with Rust + Tauri
- **Small Footprint** - Minimal resource usage
- **Cross-Platform** - Windows, macOS, Linux support
- **Offline First** - Works without internet connection

---

## 🚀 Quick Start

### Prerequisites

- **Node.js** 18+ and npm
- **Rust** 1.70+ (for building)
- **Tauri CLI** installed globally

### Installation

```bash
# Clone the repository
git clone https://github.com/mockello/authenticator.git
cd mockello_authenticator

# Install dependencies
npm install

# Start development server
npm run tauri dev

# Build for production
npm run tauri build
```

### First Run

1. **Launch the app** - The authenticator will open in a compact window
2. **Add your first account** - Click the "+" button
3. **Choose method**:
   - **Manual Entry** - Enter secret key manually
   - **QR Code** - Generate QR code for scanning
4. **Start authenticating** - Copy codes with one click

---

## 📖 User Guide

### Adding Accounts

#### Method 1: Manual Entry
1. Click the **"+"** button in the header
2. Select **"Manual Entry"**
3. Fill in the form:
   - **Account Name**: Your email or username
   - **Issuer**: Service name (e.g., "Google", "GitHub")
   - **Secret Key**: The secret provided by the service
   - **Algorithm**: Usually SHA1 (default)
   - **Digits**: Usually 6 (default)
4. Click **"Add Account"**

#### Method 2: QR Code Generation
1. Click the **"+"** button in the header
2. Select **"QR Code"**
3. Enter account details
4. A QR code will be generated for scanning with mobile apps
5. Click **"Add Account"** to save locally

### Using Codes

- **View Codes**: All active codes are displayed on the main screen
- **Copy Code**: Click any code to copy to clipboard
- **Countdown**: Watch the progress bar to see when codes refresh
- **Auto-Refresh**: Codes automatically update every 30 seconds

### Managing Accounts

- **Delete Account**: Click the trash icon on any account card
- **View Settings**: Click the gear icon for app information

---

## 🏗️ Architecture

### Frontend Stack
```
React 19.1          → Modern UI framework
TypeScript 5.8      → Type-safe development  
Framer Motion 12    → Smooth animations
Lucide React        → Beautiful icons
OTPAuth             → TOTP generation
```

### Backend Stack
```
Tauri 2.0           → Rust-powered desktop app
tauri-plugin-store  → Secure local storage
Rust                → High-performance backend
```

### Project Structure
```
mockello_authenticator/
├── src/                    # React frontend
│   ├── App.tsx            # Main application component
│   ├── App.css            # Styling and themes
│   └── main.tsx           # React entry point
├── src-tauri/             # Tauri backend
│   ├── src/
│   │   └── main.rs        # Rust application entry
│   ├── icons/             # App icons
│   ├── Cargo.toml         # Rust dependencies
│   └── tauri.conf.json    # Tauri configuration
├── package.json           # Node.js dependencies
└── README.md              # This file
```

---

## 🎨 Design System

### Colors
```css
--mockello-orange: #FF5722      /* Primary brand color */
--mockello-orange-light: #FF8A65 /* Light variant */
--mockello-dark: #1A1A1A        /* Dark text */
--bg-primary: #0F0F0F           /* Main background */
--bg-secondary: #1A1A1A         /* Card backgrounds */
```

### Typography
- **System Fonts**: -apple-system, BlinkMacSystemFont, 'Segoe UI'
- **Monospace**: 'SF Mono', 'Monaco', 'Consolas' (for codes)
- **Weights**: 400 (regular), 500 (medium), 600 (semibold), 700 (bold)

### Components
- **Cards**: Glassmorphism with subtle borders
- **Buttons**: Gradient backgrounds with hover effects  
- **Modals**: Backdrop blur with smooth animations
- **Toasts**: Floating notifications with icons

---

## 🔒 Security Features

### Local Storage
- **Encrypted Storage**: All account data encrypted at rest
- **No Network Calls**: Everything stored and processed locally
- **Secure Secrets**: Secret keys never leave your device

### TOTP Implementation
- **Standard Compliant**: RFC 6238 TOTP implementation
- **Multiple Algorithms**: SHA1, SHA256, SHA512 support
- **Configurable**: Custom digits (6/8) and periods (30s default)

### Privacy
- **No Telemetry**: No data collection or tracking
- **No Cloud Sync**: Complete offline operation
- **Local Only**: All data remains on your device

---

## 🚀 Building & Distribution

### Development
```bash
npm run tauri dev          # Start development server
```

### Production Build
```bash
npm run tauri build        # Build for current platform
```

### Distribution
The build process creates:
- **Windows**: `.msi` installer and `.exe` portable
- **macOS**: `.dmg` disk image and `.app` bundle  
- **Linux**: `.deb`, `.rpm`, and `.AppImage` packages

---

## 🤝 Contributing

We welcome contributions! Please see our contributing guidelines:

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/amazing-feature`)
3. **Commit** your changes (`git commit -m 'Add amazing feature'`)
4. **Push** to the branch (`git push origin feature/amazing-feature`)
5. **Open** a Pull Request

### Development Setup

```bash
# Install Rust
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh

# Install Tauri CLI
cargo install tauri-cli

# Clone and setup
git clone https://github.com/mockello/authenticator.git
cd mockello_authenticator
npm install
npm run tauri dev
```

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 🙏 Acknowledgments

- **Tauri Team** - For the amazing desktop app framework
- **React Team** - For the powerful UI library
- **Framer** - For beautiful animation capabilities
- **OTPAuth** - For secure TOTP implementation

---

## 📞 Support

For support and questions:

- **Issues**: [GitHub Issues](https://github.com/mockello/authenticator/issues)
- **Email**: support@mockello.com
- **Website**: [mockello.com](https://mockello.com)

---

<div align="center">
  <p><strong>Built with ❤️ by the Mockello Team</strong></p>
  <p><em>Secure. Beautiful. Fast.</em></p>
</div>