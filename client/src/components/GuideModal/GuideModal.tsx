import React, { useState } from 'react';
import { VerificationRequest, VerificationService } from '../../services/verification.service';
import "./GuideModal.css";

interface Props {
  guide: VerificationRequest;
  onClose: () => void;
  onRefresh: () => void;
}

const GuideModal: React.FC<Props> = ({ guide, onClose, onRefresh }) => {
  const [isRejecting, setIsRejecting] = useState(false);
  const [comment, setComment] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleApprove = async () => {
    setIsSubmitting(true);
    try {
      await VerificationService.approveGuide(guide.guideId);
      onRefresh();
      onClose();
    } catch (e) {
      alert("Ошибка при одобрении");
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleRejectSubmit = async () => {
    if (!comment.trim()) return;
    setIsSubmitting(true);
    try {
      await VerificationService.rejectGuide(guide.guideId, comment);
      onRefresh();
      onClose();
    } catch (e) {
      alert("Ошибка при отклонении");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2 className="modal-title">Детали верификации</h2>
          <button className="close-button" onClick={onClose}>×</button>
        </div>

        <div className="modal-body">
          <div className="info-group">
            <span className="info-label">ФИО гида:</span>
            <span className="info-value">{guide.guideName}</span>
          </div>
          
          <div className="info-group">
            <span className="info-label">Статус:</span>
            <span className={`status-badge status-${guide.status.toLowerCase()}`}>{guide.status}</span>
          </div>

          <div className="info-group">
            <span className="info-label">Контактные данные:</span>
            <p className="info-text"><strong>Email:</strong> {guide.email || 'Не указан'}</p>
            <p className="info-text"><strong>Телефон:</strong> {guide.phoneNumber || 'Не указан'}</p>
          </div>

          {guide.status === 'REJECTED' && guide.adminComment && (
            <div className="info-group" style={{ backgroundColor: '#fff5f5', padding: '15px', borderRadius: '8px', borderLeft: '4px solid #dc3545' }}>
              <span className="info-label" style={{ color: '#dc3545', fontWeight: 'bold' }}>Причина отклонения:</span>
              <p className="info-text" style={{ marginTop: '5px' }}>{guide.adminComment}</p>
            </div>
          )}

          <div className="info-group">
            <span className="info-label">Направление:</span>
            <span className="info-value">{guide.mainDirection}</span>
          </div>

          <div className="skills-section">
            <span className="info-label">Навыки:</span>
            <div className="skills-list">
              {guide.skills.map((s, i) => (
                <span key={i} className="skill-tag">{s}</span>
              ))}
            </div>
          </div>

          <div className="info-group">
            <span className="info-label">Сертификаты:</span>
            <p className="info-text">{guide.clubCertificates || 'Не предоставлено'}</p>
          </div>
        </div>

        <hr className="modal-divider" />

        {guide.status === 'PENDING' && (
          <div className="modal-actions-wrapper">
            {!isRejecting ? (
              <div className="action-buttons">
                <button disabled={isSubmitting} onClick={handleApprove} className="approve-btn">
                  {isSubmitting ? 'Загрузка...' : 'Одобрить'}
                </button>
                <button onClick={() => setIsRejecting(true)} className="reject-init-btn">
                  Отклонить
                </button>
              </div>
            ) : (
              <div className="reject-form">
                <textarea 
                  placeholder="Укажите причину отказа..."
                  value={comment}
                  onChange={(e) => setComment(e.target.value)}
                  className="reject-textarea"
                />
                <div className="form-submit-row">
                  <button onClick={handleRejectSubmit} disabled={isSubmitting || !comment.trim()} className="reject-submit-btn">
                    Подтвердить
                  </button>
                  <button onClick={() => {setIsRejecting(false); setComment('')}} className="cancel-btn">
                    Отмена
                  </button>
                </div>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default GuideModal;