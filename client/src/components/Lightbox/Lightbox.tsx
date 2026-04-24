// components/Lightbox/Lightbox.tsx
import React, { useEffect, useCallback } from 'react';

interface LightboxProps {
    images: string[];
    currentIndex: number;
    onClose: () => void;
    onNavigate: (newIndex: number) => void;
}

const Lightbox: React.FC<LightboxProps> = ({ images, currentIndex, onClose, onNavigate }) => {
    const total = images.length;

    // Проверки для отображения кнопок
    const hasPrev = currentIndex > 0;
    const hasNext = currentIndex < total - 1;

    const next = useCallback((e?: React.MouseEvent) => {
        e?.stopPropagation();
        if (hasNext) onNavigate(currentIndex + 1);
    }, [currentIndex, hasNext, onNavigate]);

    const prev = useCallback((e?: React.MouseEvent) => {
        e?.stopPropagation();
        if (hasPrev) onNavigate(currentIndex - 1);
    }, [currentIndex, hasPrev, onNavigate]);

    useEffect(() => {
        const handleKeys = (e: KeyboardEvent) => {
            if (e.key === 'Escape') onClose();
            if (e.key === 'ArrowRight') next();
            if (e.key === 'ArrowLeft') prev();
        };
        window.addEventListener('keydown', handleKeys);
        return () => window.removeEventListener('keydown', handleKeys);
    }, [onClose, next, prev]);

    return (
        <div style={styles.overlay} onClick={onClose}>
            <button style={styles.closeBtn} onClick={onClose}>&times;</button>
            
            {/* Кнопка Влево: показываем только если фото НЕ первое */}
            {hasPrev && (
                <button style={{...styles.navBtn, left: '20px'}} onClick={prev}>&#8249;</button>
            )}

            <div style={styles.imgWrapper} onClick={e => e.stopPropagation()}>
                <img src={images[currentIndex]} style={styles.img} alt="Full view" />
                <div style={styles.counter}>{currentIndex + 1} / {total}</div>
            </div>

            {/* Кнопка Вправо: показываем только если фото НЕ последнее */}
            {hasNext && (
                <button style={{...styles.navBtn, right: '20px'}} onClick={next}>&#8250;</button>
            )}
        </div>
    );
};

const styles: Record<string, React.CSSProperties> = {
    overlay: { position: 'fixed', top: 0, left: 0, width: '100%', height: '100%', backgroundColor: 'rgba(0,0,0,0.95)', zIndex: 2000, display: 'flex', alignItems: 'center', justifyContent: 'center', cursor: 'zoom-out' },
    imgWrapper: { position: 'relative', maxWidth: '85%', maxHeight: '85%', cursor: 'default' },
    img: { maxWidth: '100%', maxHeight: '85vh', borderRadius: '4px', boxShadow: '0 0 30px rgba(0,0,0,0.5)', userSelect: 'none' },
    navBtn: { position: 'absolute', background: 'none', border: 'none', color: 'white', fontSize: '60px', cursor: 'pointer', zIndex: 2001, padding: '20px', transition: 'opacity 0.2s' },
    closeBtn: { position: 'absolute', top: '20px', right: '30px', background: 'none', border: 'none', color: 'white', fontSize: '40px', cursor: 'pointer', zIndex: 2002 },
    counter: { color: 'white', textAlign: 'center', marginTop: '15px', fontSize: '14px', opacity: 0.7 }
};

export default Lightbox;