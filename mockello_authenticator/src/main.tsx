import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';

// Hide loading screen when React app loads
const hideLoading = () => {
  const loading = document.querySelector('.loading');
  if (loading) {
    loading.remove();
  }
};

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);

// Hide loading screen after a short delay to ensure smooth transition
setTimeout(hideLoading, 500);