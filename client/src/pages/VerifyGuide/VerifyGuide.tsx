import React, { useState } from 'react';
import { 
  VerificationService, 
  CreateVerificationDTO, 
  TripDirection 
} from '../../services/verification.service';
import './VerifyGuide.css';

interface StatusState {
  loading: boolean;
  error: string | null;
  success: boolean;
}

export default function VerifyGuide() {
  const [formData, setFormData] = useState<{
    experience: string;
    clubCertificates: string;
    mainDirection: TripDirection;
    skills: string;
  }>({
    experience: '',
    clubCertificates: '',
    mainDirection: 'MOUNTAIN',
    skills: ''
  });

  const [status, setStatus] = useState<StatusState>({ 
    loading: false, 
    error: null, 
    success: false 
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setStatus({ loading: true, error: null, success: false });

    try {
      const payload: CreateVerificationDTO = {
        experience: formData.experience,
        clubCertificates: formData.clubCertificates,
        mainDirection: formData.mainDirection,
        skills: formData.skills
          .split(',')
          .map(s => s.trim())
          .filter(s => s !== '')
      };

      await VerificationService.submitRequest(payload);
      
      setStatus({ loading: false, error: null, success: true });
      setFormData({ 
        experience: '', 
        clubCertificates: '', 
        mainDirection: 'MOUNTAIN', 
        skills: '' 
      });
    } catch (err: unknown) {
      const errorMessage = err instanceof Error ? err.message : 'Произошла неизвестная ошибка';
      setStatus({ loading: false, error: errorMessage, success: false });
    }
  };

  return (
    <div className="verify-page">
      <div className="verify-card">
        <h2 className="register-title">Верификация гида</h2>
        <p style={{ textAlign: 'center', color: '#666', marginBottom: '1.5rem' }}>
          Заполните данные, чтобы получить доступ к созданию туров
        </p>

        <form onSubmit={handleSubmit} className="register-form">
          <div className="form-group">
            <label>Ваш опыт</label>
            <textarea
              required
              className="reject-textarea"
              placeholder="Расскажите о ваших походах и стаже..."
              value={formData.experience}
              onChange={(e) => setFormData({...formData, experience: e.target.value})}
              style={{ height: '120px' }}
            />
          </div>

          <div className="form-group">
            <label>Сертификаты и клубы</label>
            <input
              type="text"
              placeholder="Названия организаций или номера документов"
              value={formData.clubCertificates}
              onChange={(e) => setFormData({...formData, clubCertificates: e.target.value})}
            />
          </div>

          <div className="form-group">
            <label>Основное направление</label>
            <select 
              className="role-button active"
              style={{ width: '100%', padding: '0.9rem', appearance: 'none' }}
              value={formData.mainDirection}
              onChange={(e) => setFormData({...formData, mainDirection: e.target.value as TripDirection})}
            >
              <option value="MOUNTAIN">Горный (MOUNTAIN)</option>
              <option value="WATER">Водный (WATER)</option>
              <option value="HIKING">Пеший (HIKING)</option>
            </select>
          </div>

          <div className="form-group">
            <label>Навыки (через запятую)</label>
            <input
              type="text"
              placeholder="Ориентирование, медицина, скалолазание"
              value={formData.skills}
              onChange={(e) => setFormData({...formData, skills: e.target.value})}
            />
          </div>

          <button 
            type="submit" 
            className="register-btn" 
            disabled={status.loading}
            style={{ marginTop: '1rem' }}
          >
            {status.loading ? 'Отправка...' : 'Отправить на проверку'}
          </button>

          {status.success && (
            <div className="status-approved" style={{ marginTop: '1rem', textAlign: 'center' }}>
              Заявка успешно отправлена на рассмотрение!
            </div>
          )}
          
          {status.error && (
            <div className="status-rejected" style={{ marginTop: '1rem', textAlign: 'center' }}>
              {status.error}
            </div>
          )}
        </form>
      </div>
    </div>
  );
}