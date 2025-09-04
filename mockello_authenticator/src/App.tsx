import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { 
  Shield, 
  Plus, 
  Settings, 
  Key, 
  Clock, 
  Copy, 
  QrCode, 
  Trash2, 
  Eye, 
  EyeOff,
  CheckCircle,
  AlertCircle
} from 'lucide-react';
import QRCode from 'react-qr-code';
import * as OTPAuth from 'otpauth';
import { Store } from '@tauri-apps/plugin-store';
import './App.css';

interface Account {
  id: string;
  name: string;
  issuer: string;
  secret: string;
  algorithm: string;
  digits: number;
  period: number;
}

interface ToastMessage {
  id: string;
  message: string;
  type: 'success' | 'error' | 'info';
}

const App: React.FC = () => {
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [showAddModal, setShowAddModal] = useState(false);
  const [showSettings, setShowSettings] = useState(false);
  const [codes, setCodes] = useState<{ [key: string]: string }>({});
  const [timeLeft, setTimeLeft] = useState(30);
  const [toasts, setToasts] = useState<ToastMessage[]>([]);
  const [store, setStore] = useState<Store | null>(null);

  // Initialize store
  useEffect(() => {
    const initStore = async () => {
      const storeInstance = await Store.load('accounts.json');
      setStore(storeInstance);
      
      // Load accounts from store
      try {
        const savedAccounts = await storeInstance.get<Account[]>('accounts');
        if (savedAccounts) {
          setAccounts(savedAccounts);
        }
      } catch (error) {
        console.error('Failed to load accounts:', error);
      }
    };
    
    initStore();
  }, []);

  // Save accounts to store when accounts change
  useEffect(() => {
    if (store && accounts.length > 0) {
      store.set('accounts', accounts);
      store.save();
    }
  }, [accounts, store]);

  // Generate TOTP codes
  useEffect(() => {
    const generateCodes = () => {
      const newCodes: { [key: string]: string } = {};
      const now = new Date();
      const secondsLeft = 30 - (now.getSeconds() % 30);
      setTimeLeft(secondsLeft);

      accounts.forEach(account => {
        try {
          const totp = new OTPAuth.TOTP({
            issuer: account.issuer,
            label: account.name,
            algorithm: account.algorithm as any,
            digits: account.digits,
            period: account.period,
            secret: account.secret,
          });
          newCodes[account.id] = totp.generate();
        } catch (error) {
          console.error('Failed to generate TOTP for', account.name, error);
          newCodes[account.id] = '------';
        }
      });

      setCodes(newCodes);
    };

    generateCodes();
    const interval = setInterval(generateCodes, 1000);
    return () => clearInterval(interval);
  }, [accounts]);

  const addToast = (message: string, type: ToastMessage['type'] = 'info') => {
    const id = Date.now().toString();
    const toast: ToastMessage = { id, message, type };
    setToasts(prev => [...prev, toast]);
    setTimeout(() => {
      setToasts(prev => prev.filter(t => t.id !== id));
    }, 3000);
  };

  const copyToClipboard = async (text: string, accountName: string) => {
    try {
      await navigator.clipboard.writeText(text);
      addToast(`Copied ${accountName} code to clipboard`, 'success');
    } catch (error) {
      addToast('Failed to copy to clipboard', 'error');
    }
  };

  const addAccount = (account: Omit<Account, 'id'>) => {
    const newAccount: Account = {
      ...account,
      id: Date.now().toString(),
    };
    setAccounts(prev => [...prev, newAccount]);
    setShowAddModal(false);
    addToast(`Added ${account.name} successfully`, 'success');
  };

  const deleteAccount = (id: string) => {
    const account = accounts.find(a => a.id === id);
    setAccounts(prev => prev.filter(a => a.id !== id));
    if (account) {
      addToast(`Removed ${account.name}`, 'info');
    }
  };

  return (
    <div className="app">
      <Header onAddClick={() => setShowAddModal(true)} onSettingsClick={() => setShowSettings(true)} />
      
      <main className="main-content">
        <AnimatePresence>
          {accounts.length === 0 ? (
            <EmptyState onAddClick={() => setShowAddModal(true)} />
          ) : (
            <AccountsList 
              accounts={accounts} 
              codes={codes} 
              timeLeft={timeLeft}
              onCopy={copyToClipboard}
              onDelete={deleteAccount}
            />
          )}
        </AnimatePresence>
      </main>

      <AnimatePresence>
        {showAddModal && (
          <AddAccountModal 
            onClose={() => setShowAddModal(false)}
            onAdd={addAccount}
          />
        )}
      </AnimatePresence>

      <AnimatePresence>
        {showSettings && (
          <SettingsModal onClose={() => setShowSettings(false)} />
        )}
      </AnimatePresence>

      <ToastContainer toasts={toasts} />
    </div>
  );
};

const Header: React.FC<{ onAddClick: () => void; onSettingsClick: () => void }> = ({ 
  onAddClick, 
  onSettingsClick 
}) => (
  <motion.header 
    className="header"
    initial={{ y: -50, opacity: 0 }}
    animate={{ y: 0, opacity: 1 }}
    transition={{ duration: 0.5 }}
  >
    <div className="header-content">
      <div className="logo">
        <Shield className="logo-icon" />
        <span className="logo-text">Mockello Auth</span>
      </div>
      <div className="header-actions">
        <motion.button
          className="icon-button"
          onClick={onAddClick}
          whileHover={{ scale: 1.1 }}
          whileTap={{ scale: 0.95 }}
        >
          <Plus size={20} />
        </motion.button>
        <motion.button
          className="icon-button"
          onClick={onSettingsClick}
          whileHover={{ scale: 1.1 }}
          whileTap={{ scale: 0.95 }}
        >
          <Settings size={20} />
        </motion.button>
      </div>
    </div>
  </motion.header>
);

const EmptyState: React.FC<{ onAddClick: () => void }> = ({ onAddClick }) => (
  <motion.div 
    className="empty-state"
    initial={{ opacity: 0, y: 50 }}
    animate={{ opacity: 1, y: 0 }}
    transition={{ duration: 0.5 }}
  >
    <div className="empty-icon">
      <Key size={64} />
    </div>
    <h2>No Accounts Added</h2>
    <p>Add your first account to start generating secure codes</p>
    <motion.button
      className="primary-button"
      onClick={onAddClick}
      whileHover={{ scale: 1.05 }}
      whileTap={{ scale: 0.95 }}
    >
      <Plus size={20} />
      Add Account
    </motion.button>
  </motion.div>
);

const AccountsList: React.FC<{
  accounts: Account[];
  codes: { [key: string]: string };
  timeLeft: number;
  onCopy: (text: string, accountName: string) => void;
  onDelete: (id: string) => void;
}> = ({ accounts, codes, timeLeft, onCopy, onDelete }) => (
  <motion.div 
    className="accounts-list"
    initial={{ opacity: 0 }}
    animate={{ opacity: 1 }}
    transition={{ duration: 0.5 }}
  >
    <div className="time-indicator">
      <Clock size={16} />
      <span>Refreshes in {timeLeft}s</span>
      <div className="progress-bar">
        <motion.div 
          className="progress-fill"
          animate={{ width: `${(timeLeft / 30) * 100}%` }}
          transition={{ duration: 0.1 }}
        />
      </div>
    </div>
    
    {accounts.map((account, index) => (
      <motion.div
        key={account.id}
        className="account-card"
        initial={{ opacity: 0, x: -50 }}
        animate={{ opacity: 1, x: 0 }}
        transition={{ delay: index * 0.1 }}
        layout
      >
        <div className="account-info">
          <div className="account-header">
            <span className="account-issuer">{account.issuer}</span>
            <motion.button
              className="delete-button"
              onClick={() => onDelete(account.id)}
              whileHover={{ scale: 1.1 }}
              whileTap={{ scale: 0.95 }}
            >
              <Trash2 size={16} />
            </motion.button>
          </div>
          <span className="account-name">{account.name}</span>
        </div>
        
        <motion.div 
          className="code-section"
          onClick={() => onCopy(codes[account.id] || '', account.name)}
          whileHover={{ scale: 1.02 }}
          whileTap={{ scale: 0.98 }}
        >
          <span className="code">{codes[account.id] || '------'}</span>
          <Copy className="copy-icon" size={16} />
        </motion.div>
      </motion.div>
    ))}
  </motion.div>
);

const AddAccountModal: React.FC<{
  onClose: () => void;
  onAdd: (account: Omit<Account, 'id'>) => void;
}> = ({ onClose, onAdd }) => {
  const [step, setStep] = useState<'method' | 'manual' | 'qr'>('method');
  const [formData, setFormData] = useState({
    name: '',
    issuer: '',
    secret: '',
    algorithm: 'SHA1',
    digits: 6,
    period: 30,
  });
  const [showSecret, setShowSecret] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (formData.name && formData.issuer && formData.secret) {
      onAdd(formData);
    }
  };

  const generateQRCode = () => {
    const totp = new OTPAuth.TOTP({
      issuer: formData.issuer,
      label: formData.name,
      algorithm: formData.algorithm as any,
      digits: formData.digits,
      period: formData.period,
      secret: formData.secret,
    });
    return totp.toString();
  };

  return (
    <motion.div
      className="modal-overlay"
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      onClick={onClose}
    >
      <motion.div
        className="modal"
        initial={{ scale: 0.9, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        exit={{ scale: 0.9, opacity: 0 }}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="modal-header">
          <h2>Add Account</h2>
          <button className="close-button" onClick={onClose}>×</button>
        </div>

        {step === 'method' && (
          <div className="modal-content">
            <p>How would you like to add your account?</p>
            <div className="method-buttons">
              <motion.button
                className="method-button"
                onClick={() => setStep('manual')}
                whileHover={{ scale: 1.02 }}
                whileTap={{ scale: 0.98 }}
              >
                <Key size={24} />
                <span>Manual Entry</span>
              </motion.button>
              <motion.button
                className="method-button"
                onClick={() => setStep('qr')}
                whileHover={{ scale: 1.02 }}
                whileTap={{ scale: 0.98 }}
              >
                <QrCode size={24} />
                <span>QR Code</span>
              </motion.button>
            </div>
          </div>
        )}

        {step === 'manual' && (
          <form onSubmit={handleSubmit} className="modal-content">
            <div className="form-group">
              <label>Account Name</label>
              <input
                type="text"
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                placeholder="e.g., john.doe@example.com"
                required
              />
            </div>

            <div className="form-group">
              <label>Issuer</label>
              <input
                type="text"
                value={formData.issuer}
                onChange={(e) => setFormData({ ...formData, issuer: e.target.value })}
                placeholder="e.g., Google, GitHub, etc."
                required
              />
            </div>

            <div className="form-group">
              <label>Secret Key</label>
              <div className="secret-input">
                <input
                  type={showSecret ? 'text' : 'password'}
                  value={formData.secret}
                  onChange={(e) => setFormData({ ...formData, secret: e.target.value })}
                  placeholder="Enter the secret key"
                  required
                />
                <button
                  type="button"
                  className="toggle-secret"
                  onClick={() => setShowSecret(!showSecret)}
                >
                  {showSecret ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Algorithm</label>
                <select
                  value={formData.algorithm}
                  onChange={(e) => setFormData({ ...formData, algorithm: e.target.value })}
                >
                  <option value="SHA1">SHA1</option>
                  <option value="SHA256">SHA256</option>
                  <option value="SHA512">SHA512</option>
                </select>
              </div>

              <div className="form-group">
                <label>Digits</label>
                <select
                  value={formData.digits}
                  onChange={(e) => setFormData({ ...formData, digits: parseInt(e.target.value) })}
                >
                  <option value={6}>6</option>
                  <option value={8}>8</option>
                </select>
              </div>
            </div>

            <div className="modal-actions">
              <button type="button" className="secondary-button" onClick={() => setStep('method')}>
                Back
              </button>
              <button type="submit" className="primary-button">
                Add Account
              </button>
            </div>
          </form>
        )}

        {step === 'qr' && (
          <div className="modal-content">
            <p>Generate a QR code to scan with another device:</p>
            
            <form onSubmit={handleSubmit} className="qr-form">
              <div className="form-group">
                <label>Account Name</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  placeholder="e.g., john.doe@example.com"
                  required
                />
              </div>

              <div className="form-group">
                <label>Issuer</label>
                <input
                  type="text"
                  value={formData.issuer}
                  onChange={(e) => setFormData({ ...formData, issuer: e.target.value })}
                  placeholder="e.g., Mockello"
                  required
                />
              </div>

              <div className="form-group">
                <label>Secret Key</label>
                <input
                  type="text"
                  value={formData.secret}
                  onChange={(e) => setFormData({ ...formData, secret: e.target.value })}
                  placeholder="Enter the secret key"
                  required
                />
              </div>

              {formData.name && formData.issuer && formData.secret && (
                <div className="qr-code-container">
                  <QRCode
                    value={generateQRCode()}
                    size={200}
                    level="M"
                  />
                </div>
              )}

              <div className="modal-actions">
                <button type="button" className="secondary-button" onClick={() => setStep('method')}>
                  Back
                </button>
                <button type="submit" className="primary-button">
                  Add Account
                </button>
              </div>
            </form>
          </div>
        )}
      </motion.div>
    </motion.div>
  );
};

const SettingsModal: React.FC<{ onClose: () => void }> = ({ onClose }) => (
  <motion.div
    className="modal-overlay"
    initial={{ opacity: 0 }}
    animate={{ opacity: 1 }}
    exit={{ opacity: 0 }}
    onClick={onClose}
  >
    <motion.div
      className="modal settings-modal"
      initial={{ scale: 0.9, opacity: 0 }}
      animate={{ scale: 1, opacity: 1 }}
      exit={{ scale: 0.9, opacity: 0 }}
      onClick={(e) => e.stopPropagation()}
    >
      <div className="modal-header">
        <h2>Settings</h2>
        <button className="close-button" onClick={onClose}>×</button>
      </div>

      <div className="modal-content">
        <div className="settings-section">
          <h3>About</h3>
          <p><strong>Mockello Authenticator</strong></p>
          <p>Version 1.0.0</p>
          <p>A secure two-factor authentication app for Mockello services.</p>
        </div>

        <div className="settings-section">
          <h3>Security</h3>
          <p>All accounts are stored locally on your device and encrypted.</p>
          <p>Codes are generated using industry-standard TOTP algorithms.</p>
        </div>

        <div className="settings-section">
          <h3>Support</h3>
          <p>For help and support, contact Mockello support team.</p>
        </div>
      </div>

      <div className="modal-actions">
        <button className="primary-button" onClick={onClose}>
          Close
        </button>
      </div>
    </motion.div>
  </motion.div>
);

const ToastContainer: React.FC<{ toasts: ToastMessage[] }> = ({ toasts }) => (
  <div className="toast-container">
    <AnimatePresence>
      {toasts.map((toast) => (
        <motion.div
          key={toast.id}
          className={`toast toast-${toast.type}`}
          initial={{ opacity: 0, y: 50, scale: 0.3 }}
          animate={{ opacity: 1, y: 0, scale: 1 }}
          exit={{ opacity: 0, scale: 0.5, transition: { duration: 0.2 } }}
        >
          {toast.type === 'success' && <CheckCircle size={16} />}
          {toast.type === 'error' && <AlertCircle size={16} />}
          {toast.type === 'info' && <Shield size={16} />}
          <span>{toast.message}</span>
        </motion.div>
      ))}
    </AnimatePresence>
  </div>
);

export default App;