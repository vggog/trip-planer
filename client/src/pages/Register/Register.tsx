import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthService, RegisterData } from '../../services/auth.service';
import './Register.css';

export default function Register() {
  const navigate = useNavigate();

  // Состояние формы (без dob)
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    phone: '',
    email: '',
    password: '',
    confirmPassword: '',
    role: 'ROLE_TRAVELER' as 'ROLE_TRAVELER' | 'ROLE_GUIDE'
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { id, value } = e.target;
    setFormData(prev => ({ ...prev, [id]: value }));
  };

  async function handleSubmit(e: React.SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    setError(null);

    if (formData.password !== formData.confirmPassword) {
      setError('Пароли не совпадают');
      return;
    }

    setLoading(true);

    try {
      // Формируем данные строго по схеме бэкенда
      const dataToSend: RegisterData = {
        email: formData.email,
        password: formData.password,
        firstName: formData.firstName,
        lastName: formData.lastName,
        phoneNumber: formData.phone,
        role: formData.role
      };
      
      await AuthService.register(dataToSend);
      
      navigate('/login');
    } catch (err: any) {
      setError(err.message || 'Произошла ошибка при регистрации');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="register-page">
      <Link to="/" className="brand-link">TrailPlanner</Link>
      
      <div className="register-card">
        <h2 className="register-title">Регистрация</h2>
        
        {error && (
          <div className="error-banner" style={{ color: 'red', textAlign: 'center', marginBottom: '1rem' }}>
            {error}
          </div>
        )}

        <form className="register-form" onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="firstName">Имя</label>
            <input id="firstName" value={formData.firstName} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label htmlFor="lastName">Фамилия</label>
            <input id="lastName" value={formData.lastName} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label htmlFor="phone">Телефон</label>
            <input id="phone" type="tel" value={formData.phone} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label htmlFor="email">Email</label>
            <input id="email" type="email" value={formData.email} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label htmlFor="password">Пароль</label>
            <input id="password" type="password" value={formData.password} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label htmlFor="confirmPassword">Повторите пароль</label>
            <input id="confirmPassword" type="password" value={formData.confirmPassword} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label>Выберите роль</label>
            <div className="role-buttons">
              <button
                type="button"
                className={`role-button ${formData.role === 'ROLE_TRAVELER' ? 'active' : ''}`}
                onClick={() => setFormData(p => ({...p, role: 'ROLE_TRAVELER'}))}
              >
                Я хочу путешествовать
              </button>
              <button
                type="button"
                className={`role-button ${formData.role === 'ROLE_GUIDE' ? 'active' : ''}`}
                onClick={() => setFormData(p => ({...p, role: 'ROLE_GUIDE'}))}
              >
                Я хочу стать гидом
              </button>
            </div>
          </div>

          <button 
            className="register-btn" 
            type="submit" 
            disabled={loading}
          >
            {loading ? 'Отправка данных...' : 'Зарегистрироваться'}
          </button>
        </form>

        <div style={{ textAlign: 'center', marginTop: 12 }}>
          <Link to="/login" className="register-link">Войти</Link>
        </div>
      </div>
    </div>
  );
}