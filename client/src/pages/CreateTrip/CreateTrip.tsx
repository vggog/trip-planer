import React, { useState, ChangeEvent, FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { TripService } from '../../services/trip.service';
import './CreateTrip.css';

interface TripData {
  title: string;
  type: 'MOUNTAIN' | 'WATER' | 'HIKING';
  dateFrom: string;
  dateTo: string;
  addressFrom: string;
  addressTo: string;
  complexity: number;
  detail: string;
  maxParticipants: number;
  price: number;
  whatIncluded: string;
  cancellationTerms: string;
}

interface StatusState {
  loading: boolean;
  error: string | null;
  success: boolean;
}

export default function CreateTrip() {
  const navigate = useNavigate();
  
  const [tripData, setTripData] = useState<TripData>({
    title: '',
    type: 'MOUNTAIN',
    dateFrom: '',
    dateTo: '',
    addressFrom: '',
    addressTo: '',
    complexity: 1,
    detail: '',
    maxParticipants: 10,
    price: 0,
    whatIncluded: '',
    cancellationTerms: ''
  });

  const [photos, setPhotos] = useState<File[]>([]);
  const [status, setStatus] = useState<StatusState>({ 
    loading: false, 
    error: null, 
    success: false 
  });

  const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
    if (e.target.files) {
      const newFiles = Array.from(e.target.files);
      setPhotos(prev => [...prev, ...newFiles]);
    }
  };

  const removePhoto = (index: number) => {
    setPhotos(prev => prev.filter((_, i) => i !== index));
  };

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setStatus({ loading: true, error: null, success: false });

    try {
      await TripService.createTrip(tripData, photos);
      setStatus({ loading: false, error: null, success: true });
      
      setTimeout(() => {
        navigate('/'); 
      }, 2000);
      
    } catch (err: any) {
      setStatus({ 
        loading: false, 
        error: err.message || 'Произошла ошибка', 
        success: false 
      });
    }
  };

  const handleNumberChange = (field: keyof TripData, value: string, isFloat = false) => {
    setTripData(prev => ({
      ...prev,
      [field]: value === '' ? 0 : (isFloat ? parseFloat(value) : parseInt(value))
    }));
  };

  return (
    <div className="create-trip-page">
      <div className="trip-form-card">
        <h2>Создать новое путешествие</h2>
        <form onSubmit={handleSubmit} className="trip-grid-form">
          
          <div className="form-item full-width">
            <label>Название путешествия</label>
            <input 
              type="text" 
              required 
              value={tripData.title} 
              onChange={(e) => setTripData({...tripData, title: e.target.value})} 
            />
          </div>

          <div className="form-item">
            <label>Тип (TripType)</label>
            <div className="select-wrapper">
              <select 
                value={tripData.type} 
                onChange={(e) => setTripData({...tripData, type: e.target.value as TripData['type']})}
              >
                <option value="MOUNTAIN">MOUNTAIN</option>
                <option value="WATER">WATER</option>
                <option value="HIKING">HIKING</option>
              </select>
            </div>
          </div>

          <div className="form-item">
            <label>Сложность (1-5)</label>
            <input 
              type="number" 
              min="0" 
              max="5" 
              value={tripData.complexity === 0 ? '' : tripData.complexity} 
              onChange={(e) => handleNumberChange('complexity', e.target.value)} 
            />
          </div>

          <div className="form-item">
            <label>Дата начала</label>
            <input 
              type="datetime-local" 
              required 
              value={tripData.dateFrom} 
              onChange={(e) => setTripData({...tripData, dateFrom: e.target.value})} 
            />
          </div>

          <div className="form-item">
            <label>Дата завершения</label>
            <input 
              type="datetime-local" 
              required 
              value={tripData.dateTo} 
              onChange={(e) => setTripData({...tripData, dateTo: e.target.value})} 
            />
          </div>

          <div className="form-item">
            <label>Откуда</label>
            <input 
              type="text" 
              value={tripData.addressFrom} 
              onChange={(e) => setTripData({...tripData, addressFrom: e.target.value})} 
            />
          </div>

          <div className="form-item">
            <label>Куда</label>
            <input 
              type="text" 
              value={tripData.addressTo} 
              onChange={(e) => setTripData({...tripData, addressTo: e.target.value})} 
            />
          </div>

          <div className="form-item">
            <label>Цена</label>
            <input 
              type="number" 
              min="0"
              value={tripData.price === 0 ? '' : tripData.price} 
              onChange={(e) => handleNumberChange('price', e.target.value, true)} 
            />
          </div>

          <div className="form-item">
            <label>Макс. участников</label>
            <input 
              type="number" 
              min="0"
              value={tripData.maxParticipants === 0 ? '' : tripData.maxParticipants} 
              onChange={(e) => handleNumberChange('maxParticipants', e.target.value)} 
            />
          </div>

          <div className="form-item full-width">
            <label>Детальное описание</label>
            <textarea 
              rows={4} 
              value={tripData.detail} 
              onChange={(e) => setTripData({...tripData, detail: e.target.value})} 
            />
          </div>

          <div className="form-item full-width">
            <label>Что включено</label>
            <textarea 
              rows={2} 
              value={tripData.whatIncluded} 
              onChange={(e) => setTripData({...tripData, whatIncluded: e.target.value})} 
            />
          </div>

          {/* <div className="form-item full-width">
            <label>Условия отмены</label>
            <textarea 
              rows={2} 
              value={tripData.cancellationTerms} 
              onChange={(e) => setTripData({...tripData, cancellationTerms: e.target.value})} 
            />
          </div> */}

          <div className="form-item full-width">
            <label className="file-upload-label">
              <span>📸 Загрузить фотографии</span>
              <input 
                type="file" 
                multiple 
                accept="image/*" 
                onChange={handleFileChange} 
              />
            </label>
            
            {photos.length > 0 && (
              <div className="file-preview-container">
                <p>Выбрано файлов: {photos.length}</p>
                <div className="file-list">
                  {photos.map((file, index) => (
                    <div key={index} className="file-preview-item">
                      <span>{file.name}</span>
                      <button type="button" onClick={() => removePhoto(index)}>&times;</button>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>

          <button type="submit" className="submit-trip-btn" disabled={status.loading}>
            {status.loading ? 'Создание...' : 'Опубликовать путешествие'}
          </button>
        </form>

        {status.success && <div className="alert success">Путешествие успешно создано! Редирект...</div>}
        {status.error && <div className="alert error">{status.error}</div>}
      </div>
    </div>
  );
}