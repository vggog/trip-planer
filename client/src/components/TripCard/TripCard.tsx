import React from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './TripCard.module.css';

interface TripCardProps {
    trip: any;
    imageUrl?: string;
    showTravelStatus?: boolean;
}

const TripCard: React.FC<TripCardProps> = ({ trip, imageUrl, showTravelStatus = false }) => {
    const navigate = useNavigate();

    const now = new Date();
    const startDate = trip?.dateFrom ? new Date(trip.dateFrom) : null;
    const endDate = trip?.dateTo ? new Date(trip.dateTo) : null;

    const isInProgress =
        showTravelStatus &&
        startDate &&
        endDate &&
        !Number.isNaN(startDate.getTime()) &&
        !Number.isNaN(endDate.getTime()) &&
        now >= startDate &&
        now <= endDate;

    const isCompleted =
        showTravelStatus &&
        endDate &&
        !Number.isNaN(endDate.getTime()) &&
        now > endDate;

    const badgeText = isCompleted ? 'ЗАВЕРШЁН' : isInProgress ? 'В ПРОЦЕССЕ' : trip.type;
    const badgeClassName = isCompleted
        ? styles.statusCompleted
        : isInProgress
            ? styles.statusInProgress
            : trip.complexity > 3
                ? styles.difficultyHard
                : styles.difficultyEasy;

    const handleDetailsClick = () => {
        navigate(`/trips/${trip.id}`);
    };

    return (
        <div className={styles.routeCard}>
            <div 
                className={styles.routeImage} 
                style={{ backgroundImage: `url('${imageUrl || 'https://images.unsplash.com/photo-1551632811-561732d1e306?w=500'}')` }}
            >
                <div className={`${styles.routeDifficulty} ${badgeClassName}`}>
                    {badgeText}
                </div>
            </div>
            <div className={styles.routeContent}>
                <div className={styles.routeHeader}>
                    <div className={styles.routeTitle}>{trip.title}</div>
                    <div className={styles.routePrice}>{trip.price} ₽</div>
                </div>
                <p className={styles.routePoints}>{trip.addressFrom} → {trip.addressTo}</p>
                
                <div className={styles.routeStats}>
                    <div className={styles.stat}>
                        <span className={styles.statValue}>{trip.complexity}/5</span>
                        <span className={styles.statLabel}>Сложность</span>
                    </div>
                    <div className={styles.stat}>
                        <span className={styles.statValue}>{trip.maxParticipants}</span>
                        <span className={styles.statLabel}>Мест всего</span>
                    </div>
                </div>

                {/* Новая кнопка "Подробнее" */}
                <button className={styles.routeBtn} onClick={handleDetailsClick}>
                    Подробнее
                </button>
            </div>
        </div>
    );
};

export default TripCard;