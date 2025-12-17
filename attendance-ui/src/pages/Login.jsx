// src/pages/Login.jsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LogIn, Shield, School, AlertCircle } from 'lucide-react';

const Login = () => {
  const navigate = useNavigate();
  const { login } = useAuth();
  
  const [formData, setFormData] = useState({
    username: '',
    password: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const quickAccounts = [
    { username: 'admin', role: 'Super Admin', icon: Shield, color: '#6366f1' },
    { username: 'navals_admin', role: 'Navals Admin', icon: School, color: '#10b981' },
    { username: 'springfield_admin', role: 'SpringField Admin', icon: School, color: '#f59e0b' },
  ];

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const result = await login(formData.username, formData.password);

    if (result.success) {
      navigate('/');
    } else {
      setError(result.message);
    }

    setLoading(false);
  };

  const handleQuickLogin = (username) => {
    setFormData({ ...formData, username, password: 'admin123' });
  };

  const styles = {
    container: {
      minHeight: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
      padding: '2rem',
      fontFamily: 'Poppins, sans-serif',
    },
    card: {
      background: 'white',
      borderRadius: '1.5rem',
      boxShadow: '0 20px 60px rgba(0, 0, 0, 0.3)',
      width: '100%',
      maxWidth: '450px',
      overflow: 'hidden',
      animation: 'fadeIn 0.5s ease',
    },
    header: {
      background: 'linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)',
      padding: '2.5rem 2rem',
      textAlign: 'center',
      color: 'white',
    },
    logo: {
      width: '60px',
      height: '60px',
      background: 'rgba(255, 255, 255, 0.2)',
      borderRadius: '50%',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      margin: '0 auto 1rem',
      backdropFilter: 'blur(10px)',
    },
    title: {
      fontSize: '1.75rem',
      fontWeight: '700',
      margin: '0 0 0.5rem 0',
    },
    subtitle: {
      fontSize: '0.875rem',
      opacity: 0.9,
      margin: 0,
    },
    body: {
      padding: '2rem',
    },
    form: {
      marginBottom: '1.5rem',
    },
    formGroup: {
      marginBottom: '1.5rem',
    },
    label: {
      display: 'block',
      marginBottom: '0.5rem',
      fontSize: '0.875rem',
      fontWeight: '600',
      color: '#374151',
    },
    input: {
      width: '100%',
      padding: '0.875rem 1rem',
      border: '2px solid #e5e7eb',
      borderRadius: '0.75rem',
      fontSize: '0.875rem',
      fontFamily: 'Poppins, sans-serif',
      transition: 'all 0.2s',
    },
    button: {
      width: '100%',
      padding: '0.875rem',
      background: 'linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)',
      color: 'white',
      border: 'none',
      borderRadius: '0.75rem',
      fontSize: '0.875rem',
      fontWeight: '600',
      fontFamily: 'Poppins, sans-serif',
      cursor: 'pointer',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      gap: '0.5rem',
      transition: 'all 0.2s',
    },
    divider: {
      display: 'flex',
      alignItems: 'center',
      margin: '1.5rem 0',
      color: '#9ca3af',
      fontSize: '0.875rem',
    },
    dividerLine: {
      flex: 1,
      height: '1px',
      background: '#e5e7eb',
    },
    dividerText: {
      padding: '0 1rem',
    },
    quickAccounts: {
      display: 'grid',
      gap: '0.75rem',
    },
    quickButton: {
      padding: '1rem',
      border: '2px solid #e5e7eb',
      borderRadius: '0.75rem',
      background: 'white',
      cursor: 'pointer',
      transition: 'all 0.2s',
      display: 'flex',
      alignItems: 'center',
      gap: '0.75rem',
    },
    quickIcon: {
      width: '40px',
      height: '40px',
      borderRadius: '0.5rem',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      color: 'white',
    },
    quickText: {
      flex: 1,
      textAlign: 'left',
    },
    quickUsername: {
      fontSize: '0.875rem',
      fontWeight: '600',
      color: '#1f2937',
      marginBottom: '0.125rem',
    },
    quickRole: {
      fontSize: '0.75rem',
      color: '#6b7280',
    },
    error: {
      background: '#fee2e2',
      border: '1px solid #fca5a5',
      borderRadius: '0.75rem',
      padding: '1rem',
      marginBottom: '1rem',
      display: 'flex',
      alignItems: 'center',
      gap: '0.75rem',
      color: '#991b1b',
      fontSize: '0.875rem',
    },
    footer: {
      background: '#f9fafb',
      padding: '1.5rem 2rem',
      textAlign: 'center',
      fontSize: '0.75rem',
      color: '#6b7280',
    },
  };

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <div style={styles.header}>
          <div style={styles.logo}>
            <Shield size={32} />
          </div>
          <h1 style={styles.title}>RFID Attendance System</h1>
          <p style={styles.subtitle}>Sign in to continue</p>
        </div>

        <div style={styles.body}>
          {error && (
            <div style={styles.error}>
              <AlertCircle size={20} />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} style={styles.form}>
            <div style={styles.formGroup}>
              <label style={styles.label}>Username</label>
              <input
                type="text"
                value={formData.username}
                onChange={(e) => setFormData({ ...formData, username: e.target.value })}
                style={styles.input}
                placeholder="Enter username"
                required
                onFocus={(e) => e.target.style.borderColor = '#6366f1'}
                onBlur={(e) => e.target.style.borderColor = '#e5e7eb'}
              />
            </div>

            <div style={styles.formGroup}>
              <label style={styles.label}>Password</label>
              <input
                type="password"
                value={formData.password}
                onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                style={styles.input}
                placeholder="Enter password"
                required
                onFocus={(e) => e.target.style.borderColor = '#6366f1'}
                onBlur={(e) => e.target.style.borderColor = '#e5e7eb'}
              />
            </div>

            <button
              type="submit"
              disabled={loading}
              style={{
                ...styles.button,
                opacity: loading ? 0.7 : 1,
                cursor: loading ? 'not-allowed' : 'pointer',
              }}
              onMouseOver={(e) => !loading && (e.target.style.transform = 'translateY(-2px)')}
              onMouseOut={(e) => (e.target.style.transform = 'translateY(0)')}
            >
              <LogIn size={18} />
              {loading ? 'Signing in...' : 'Sign In'}
            </button>
          </form>

          <div style={styles.divider}>
            <div style={styles.dividerLine}></div>
            <span style={styles.dividerText}>Or use quick login</span>
            <div style={styles.dividerLine}></div>
          </div>

          <div style={styles.quickAccounts}>
            {quickAccounts.map((account) => {
              const Icon = account.icon;
              return (
                <button
                  key={account.username}
                  onClick={() => handleQuickLogin(account.username)}
                  style={styles.quickButton}
                  onMouseOver={(e) => {
                    e.currentTarget.style.borderColor = account.color;
                    e.currentTarget.style.transform = 'translateY(-2px)';
                    e.currentTarget.style.boxShadow = '0 4px 12px rgba(0, 0, 0, 0.1)';
                  }}
                  onMouseOut={(e) => {
                    e.currentTarget.style.borderColor = '#e5e7eb';
                    e.currentTarget.style.transform = 'translateY(0)';
                    e.currentTarget.style.boxShadow = 'none';
                  }}
                >
                  <div style={{ ...styles.quickIcon, background: account.color }}>
                    <Icon size={20} />
                  </div>
                  <div style={styles.quickText}>
                    <div style={styles.quickUsername}>{account.username}</div>
                    <div style={styles.quickRole}>{account.role}</div>
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        <div style={styles.footer}>
          Default password for all accounts: <strong>admin123</strong>
        </div>
      </div>
    </div>
  );
};

export default Login;