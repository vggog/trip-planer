import React, { useEffect, useState } from 'react';
import { VerificationService, VerificationRequest } from '../../services/verification.service';
import GuideModal from '../../components/GuideModal/GuideModal';
import "./Guides.css";

type TabType = 'pending' | 'approved' | 'rejected';

export default function Guides() {
  const [activeTab, setActiveTab] = useState<TabType>('pending');
  const [data, setData] = useState<VerificationRequest[]>([]);
  const [loading, setLoading] = useState(false);
  const [selectedGuide, setSelectedGuide] = useState<VerificationRequest | null>(null);

  useEffect(() => {
    loadData();
  }, [activeTab]);

  const loadData = async () => {
    setLoading(true);
    try {
      const result = await VerificationService.getRequests(activeTab);
      setData(result);
    } catch (error) {
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = async (guide: VerificationRequest) => {
    try {
      const details = await VerificationService.getGuideDetails(guide.guideId);
      
      setSelectedGuide({
        ...guide,
        email: details.email,
        phoneNumber: details.phoneNumber
      });
    } catch (error) {
      console.error("Ошибка при получении контактов гида:", error);
      setSelectedGuide(guide);
    }
  };

  return (
    <div className="admin-container">
      <h1 className="admin-title">Управление гидами</h1>

      <div className="tabs-navigation">
        {(['pending', 'approved', 'rejected'] as TabType[]).map((tab) => (
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`tab-btn ${activeTab === tab ? 'active' : ''}`}
          >
            {tab === 'pending' ? 'Ожидают' : tab === 'approved' ? 'Одобрены' : 'Отклонены'}
          </button>
        ))}
      </div>

      <div className="routes-grid">
        {loading ? (
          <p>Загрузка...</p>
        ) : (
          data.map((item) => (
            <div 
              key={item.id} 
              className="guide-card" 
              onClick={() => handleOpenModal(item)}
            >
              <div className="guide-name">{item.guideName}</div>
              <div className="route-dates">
                <span className="dates-icon">🏔️</span>
                <span className="dates-text">{item.mainDirection}</span>
              </div>
              <div className="stat-label">Опыт: {item.experience}</div>
            </div>
          ))
        )}
      </div>

      {selectedGuide && (
        <GuideModal 
          guide={selectedGuide} 
          onClose={() => setSelectedGuide(null)} 
          onRefresh={loadData} 
        />
      )}
    </div>
  );
}