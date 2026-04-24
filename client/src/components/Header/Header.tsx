import React, { useState, useEffect, useRef } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthService } from '../../services/auth.service';
import { ProfileService } from '../../services/profile.service';
import './Header.css';
import { API_CONFIG } from '../../config';
import defaultAvatar from '../../static/without_avatar.png';

export default function Header() {
  const navigate = useNavigate();
  const fileInputRef = useRef<HTMLInputElement>(null);
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const [profile, setProfile] = useState<any>(null);
  
  const [avatarSrc, setAvatarSrc] = useState<string>(defaultAvatar);
  
  const isAuthenticated = AuthService.isAuthenticated();
  const role = AuthService.getRole();

  const loadAuthorizedAvatar = async (path: string) => {
    try {
      const fullUrl = `${API_CONFIG.BASE_URL}${path}`;
      const objectUrl = await ProfileService.getAvatarWithAuth(fullUrl);
      setAvatarSrc(objectUrl);
      return objectUrl;
    } catch (err) {
      console.error("Avatar error:", err);
      setAvatarSrc(defaultAvatar);
      return null;
    }
  };

  useEffect(() => {
    if (isAuthenticated) {
      refreshProfile();
    } else {
      setProfile(null);
      setAvatarSrc(defaultAvatar);
      setIsMenuOpen(false);
    }
    
    return () => {
      if (avatarSrc.startsWith('blob:')) {
        URL.revokeObjectURL(avatarSrc);
      }
    };
  }, [isAuthenticated, role]);

  useEffect(() => {
    let currentBlob: string | null = null;

    if (profile?.avatarUrl) {
      loadAuthorizedAvatar(profile.avatarUrl).then(url => {
        currentBlob = url;
      });
    }

    return () => {
      if (currentBlob) URL.revokeObjectURL(currentBlob);
    };
  }, [profile]);

  const toggleMenu = () => setIsMenuOpen(!isMenuOpen);
  const closeMenu = () => setIsMenuOpen(false);

  const handleLogout = () => {
    AuthService.logout();
    setProfile(null);
    setAvatarSrc(defaultAvatar);
    closeMenu();
    navigate('/login');
  };

  const refreshProfile = () => {
    const loadAction = role === 'ROLE_GUIDE' 
      ? ProfileService.getProfile() 
      : ProfileService.getTravelerProfile();
      
    loadAction
      .then(setProfile)
      .catch(err => console.error("Ошибка загрузки профиля:", err));
  };

  const triggerFileInput = () => {
    fileInputRef.current?.click();
  };

  const handleAvatarChange = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;

    try {
      if (role === 'ROLE_GUIDE') {
        await ProfileService.updateGuideAvatar(file);
        refreshProfile();
      } 
      else if (role === 'ROLE_TRAVELER') {
        await ProfileService.updateTravelerAvatar(file);
        refreshProfile();
      }
    } catch (err) {
      console.error("Ошибка обновления фото:", err);
      alert("Не удалось обновить аватар.");
    }
  };

  return (
    <header className="main-header">
      <div className="header-container">
        <Link to="/" className="header-brand-box" onClick={closeMenu}>
          TrailPlanner
        </Link>
        
        <div className="header-right-actions">
          {isAuthenticated ? (
            <button className="hamburger-btn" onClick={toggleMenu}>
              <span className="hamburger-line">☰</span>
            </button>
          ) : (
            <button onClick={() => navigate('/login')} className="login-btn-simple">
              Войти
            </button>
          )}
        </div>
      </div>

      <div className={`side-drawer ${isMenuOpen ? 'open' : ''}`}>
        <button className="drawer-close-x" onClick={toggleMenu}>&times;</button>
        
        <div className="drawer-inner-content">
          {profile && (
            <div className="drawer-profile-card">
              <div className="avatar-upload-container" onClick={triggerFileInput} title="Изменить фото">
                <img 
                  src={avatarSrc} 
                  alt="Avatar" 
                  className="drawer-avatar" 
                />
                <div className="avatar-edit-overlay">
                  <span>Изменить</span>
                </div>
              </div>

              <input 
                type="file" 
                ref={fileInputRef} 
                onChange={handleAvatarChange} 
                style={{ display: 'none' }} 
                accept="image/*" 
              />

              <h3 className="drawer-name">{profile.firstName} {profile.lastName}</h3>
              <div className="drawer-contact-info">
                <p><strong>Email:</strong> {profile.email}</p>
                <p><strong>Тел:</strong> {profile.phoneNumber || 'не указан'}</p>
              </div>

              {/* {role === 'ROLE_GUIDE' && (
                <div className={`drawer-status-label ${profile.verified ? 'approved' : 'pending'}`}>
                  {profile.verified ? 'Подтверждён' : 'Ожидает верификации'}
                </div>
              )} */}
            </div>
          )}

          <nav className="drawer-nav-links">
            {role === 'ROLE_GUIDE' && profile && (
              <>
                {!profile.verified ? (
                  <Link to="/verify" onClick={closeMenu} className="highlight-link">
                    Пройти верификацию
                  </Link>
                ) : (
                  <Link to="/create-trip" onClick={closeMenu}>
                    Создать путешествие
                  </Link>
                )}
              </>
            )}

            <Link to="/chats" onClick={closeMenu}>Чаты</Link>

            <Link to="/my-travels" onClick={closeMenu}>Мои путешествия</Link>
            
            <div className="drawer-divider"></div>
            <button className="drawer-logout-btn" onClick={handleLogout}>Выйти</button>
          </nav>
        </div>
      </div>

      {isMenuOpen && <div className="drawer-overlay" onClick={toggleMenu}></div>}
    </header>
  );
}
