import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { TripService, TripReview } from '../../services/trip.service';
import styles from './TripDetail.module.css';
import { API_CONFIG } from '../../config';
import Lightbox from '../../components/Lightbox/Lightbox';
import { AuthService } from '../../services/auth.service';
import { ProfileService } from '../../services/profile.service';

const TripDetails: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [trip, setTrip] = useState<any>(null);
    const [loading, setLoading] = useState(true);
    const [images, setImages] = useState<string[]>([]);
    const [isAlreadyBooked, setIsAlreadyBooked] = useState(false);
    const [bookingError, setBookingError] = useState<string | null>(null);
    const [isBooking, setIsBooking] = useState(false);
    const [showSuccess, setShowSuccess] = useState(false); // Для успеха
    
    // Состояние лайтбокса
    const [lbOpen, setLbOpen] = useState(false);
    const [lbIndex, setLbIndex] = useState(0);
    const [reviews, setReviews] = useState<TripReview[]>([]);
    const [reviewsLoading, setReviewsLoading] = useState(false);
    const [currentTravelerId, setCurrentTravelerId] = useState<number | null>(null);
    const [reviewText, setReviewText] = useState('');
    const [reviewRating, setReviewRating] = useState(0);
    const [reviewSubmitting, setReviewSubmitting] = useState(false);
    const [reviewError, setReviewError] = useState<string | null>(null);
    const [reviewSuccess, setReviewSuccess] = useState(false);

    useEffect(() => {
        if (id) {
            TripService.getById(id)
                .then(async (data) => {
                    setTrip(data);
                    if (data.mediaUrls && data.mediaUrls.length > 0) {
                        // Исправлено: await внутри асинхронного колбэка then
                        const processed = await Promise.all(
                            data.mediaUrls.map((path: string) => 
                                TripService.getPhotoForTrip(`${API_CONFIG.BASE_URL}${path}`)
                            )
                        );
                        setImages(processed.filter(url => url !== ''));
                    }
                })
                .catch(err => console.error(err))
                .finally(() => setLoading(false));
        }
    }, [id]);

    const loadReviews = React.useCallback(() => {
        if (!id) return;
        setReviewsLoading(true);
        TripService.getReviewsForTrip(id)
            .then(setReviews)
            .catch((err) => {
                console.error(err);
                setReviews([]);
            })
            .finally(() => setReviewsLoading(false));
    }, [id]);

    useEffect(() => {
        loadReviews();
    }, [loadReviews]);

    useEffect(() => {
        if (!id || !AuthService.isAuthenticated() || AuthService.getRole() !== 'ROLE_TRAVELER') {
            setIsAlreadyBooked(false);
            return;
        }

        TripService.getTravelerTrips()
            .then((travelerTrips) => {
                const alreadyBooked = travelerTrips.some((travelerTrip: any) => String(travelerTrip.id) === String(id));
                setIsAlreadyBooked(alreadyBooked);
            })
            .catch(() => setIsAlreadyBooked(false));
    }, [id]);

    useEffect(() => {
        if (!AuthService.isAuthenticated() || AuthService.getRole() !== 'ROLE_TRAVELER') {
            setCurrentTravelerId(null);
            return;
        }
        ProfileService.getTravelerProfile()
            .then((p) => setCurrentTravelerId(p.id))
            .catch(() => setCurrentTravelerId(null));
    }, [id]);

    const openLightbox = (index: number) => {
        setLbIndex(index);
        setLbOpen(true);
        document.body.style.overflow = 'hidden';
    };

    const closeLightbox = () => {
        setLbOpen(false);
        document.body.style.overflow = 'auto';
    };

    const renderStars = (rating: number) => {
        const n = Math.min(5, Math.max(0, Math.round(Number(rating)) || 0));
        return (
            <span className={styles.stars} aria-label={`Оценка ${n} из 5`}>
                {Array.from({ length: 5 }, (_, i) => (
                    <span key={i} className={i < n ? styles.starFilled : styles.starEmpty}>★</span>
                ))}
            </span>
        );
    };

    if (loading) return <div className={styles.loader}>Загрузка...</div>;
    if (!trip) return <div className={styles.error}>Маршрут не найден</div>;

    const formatDateWithTime = (dateStr: string) => {
        const date = new Date(dateStr);
        return {
            day: date.toLocaleDateString('ru-RU', { day: '2-digit', month: 'long', year: 'numeric' }),
            time: date.toLocaleTimeString('ru-RU', { hour: '2-digit', minute: '2-digit' })
        };
    };

    // Логика проверки доступа
    const token = AuthService.getToken();
    const role = AuthService.getRole();
    const isTraveler = role === 'ROLE_TRAVELER';

    // Показываем если: (не залогинен) ИЛИ (залогинен и роль Путешественник)
    const canBook = !token || isTraveler;

    const now = new Date();
    const tripStart = new Date(trip.dateFrom);
    const tripEnd = new Date(trip.dateTo);
    const hasValidTripDates = !Number.isNaN(tripStart.getTime()) && !Number.isNaN(tripEnd.getTime());
    const isTripCompleted = hasValidTripDates && now > tripEnd;
    const isTripInProgress = hasValidTripDates && now >= tripStart && now <= tripEnd;

    const bookingStatusMessage = isTripCompleted
        ? 'Бронирование закрыто: путешествие завершено'
        : isTripInProgress
            ? 'Бронирование закрыто: путешествие уже началось'
            : isTraveler && isAlreadyBooked
                ? 'Забронировано'
                : null;

    const canShowBookingButton = canBook && !bookingStatusMessage;

    const hasUserReview =
        currentTravelerId !== null && reviews.some((r) => r.travelerId === currentTravelerId);
    const canAddReview =
        AuthService.isAuthenticated() &&
        isTraveler &&
        isAlreadyBooked &&
        isTripCompleted &&
        !reviewsLoading &&
        !hasUserReview;

    const handleReviewSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!id || !canAddReview) return;
        const text = reviewText.trim();
        if (!text) {
            setReviewError('Введите текст отзыва');
            return;
        }
        if (reviewRating < 1 || reviewRating > 5) {
            setReviewError('Выберите оценку');
            return;
        }
        setReviewError(null);
        setReviewSubmitting(true);
        try {
            await TripService.addReview({
                tripId: Number(id),
                text,
                rating: reviewRating,
            });
            setReviewSuccess(true);
            setReviewText('');
            setReviewRating(0);
            loadReviews();
        } catch (err: unknown) {
            setReviewError(err instanceof Error ? err.message : 'Не удалось отправить отзыв');
        } finally {
            setReviewSubmitting(false);
        }
    };

    const handleBooking = async () => {
        if (!AuthService.isAuthenticated()) {
            navigate('/login');
            return;
        }

        setBookingError(null);
        setIsBooking(true);

        try {
            await TripService.createBooking(Number(id));
            
            // Показываем красивое уведомление
            setShowSuccess(true);
            
            // Ждем 2 секунды, чтобы пользователь успел прочитать, и редиректим
            setTimeout(() => {
                navigate('/my-travels');
            }, 2000);

        } catch (err: any) {
            setBookingError(err.message || 'Ошибка бронирования');
            setIsBooking(false);
        }
    };

    const handleGuideTripsClick = () => {
        if (!trip?.guideId) return;

        navigate(`/guides/${trip.guideId}/trips`, {
            state: {
                guideName: trip.guideName,
            },
        });
    };

    return (
        <div className={styles.container}>
            {showSuccess && (
            <div className={styles.successToast}>
                <div className={styles.toastIcon}>✓</div>
                <div className={styles.toastText}>
                    <strong>Успешно!</strong>
                    <span>Бронирование подтверждено</span>
                </div>
            </div>
        )}

            <button className={styles.backBtn} onClick={() => navigate(-1)}>← Назад</button>
            
            <header className={styles.header}>
                <h1>{trip.title}</h1>
                <span className={styles.tripType}>{trip.type}</span>
            </header>

            <div className={styles.mainInfo}>
                <section className={styles.descriptionCard}>
                    <div className={styles.detailsSection}>
                        <h2>График похода</h2>
                        <div className={styles.dateTimeline}>
                            <div className={styles.timelineItem}>
                                <div className={styles.timelinePoint}>●</div>
                                <div className={styles.timelineContent}>
                                    <span className={styles.timelineLabel}>Старт</span>
                                    <span className={styles.timelineDate}>{formatDateWithTime(trip.dateFrom).day}</span>
                                    <span className={styles.timelineTime}>{formatDateWithTime(trip.dateFrom).time}</span>
                                </div>
                            </div>
                            <div className={styles.timelineConnector}></div>
                            <div className={styles.timelineItem}>
                                <div className={styles.timelinePoint}>●</div>
                                <div className={styles.timelineContent}>
                                    <span className={styles.timelineLabel}>Финиш</span>
                                    <span className={styles.timelineDate}>{formatDateWithTime(trip.dateTo).day}</span>
                                    <span className={styles.timelineTime}>{formatDateWithTime(trip.dateTo).time}</span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div className={styles.detailsSection}>
                        <h2>О маршруте</h2>
                        <p className={styles.detailText}>{trip.detail}</p>
                    </div>
                    
                    <div className={styles.detailsSection}>
                        <h3>Что включено</h3>
                        <p>{trip.whatIncluded}</p>
                    </div>
                    
                    {/* <div className={styles.detailsSection}>
                        <h3>Условия отмены</h3>
                        <p>{trip.cancellationTerms}</p>
                    </div> */}

                    {images.length > 0 && (
                        <div className={styles.detailsSection}>
                            <h2 className={styles.sectionTitle}>Галерея маршрута</h2>
                            <div className={styles.photoGrid}>
                                {images.map((imgUrl, index) => (
                                    <div key={index} className={styles.photoItem} onClick={() => openLightbox(index)}>
                                        <img 
                                            src={imgUrl} 
                                            alt={`Вид маршрута ${index + 1}`} 
                                            className={styles.tripImage} 
                                        />
                                    </div>
                                ))}
                            </div>
                        </div>
                    )}

                    <div className={styles.detailsSection}>
                        <h2 className={styles.sectionTitle}>Отзывы</h2>

                        {canAddReview && (
                            <form className={styles.reviewForm} onSubmit={handleReviewSubmit}>
                                <p className={styles.reviewFormHint}>Оцените поездку и поделитесь впечатлениями</p>
                                <div className={styles.reviewRatingRow}>
                                    <span className={styles.reviewRatingLabel}>Оценка</span>
                                    <div className={styles.reviewStarPick}>
                                        {[1, 2, 3, 4, 5].map((star) => (
                                            <button
                                                key={star}
                                                type="button"
                                                className={`${styles.reviewStarBtn} ${star <= reviewRating ? styles.reviewStarBtnActive : ''}`}
                                                onClick={() => setReviewRating(star)}
                                                aria-label={`${star} из 5`}
                                            >
                                                ★
                                            </button>
                                        ))}
                                    </div>
                                </div>
                                <textarea
                                    className={styles.reviewTextarea}
                                    rows={4}
                                    placeholder="Ваш отзыв..."
                                    value={reviewText}
                                    onChange={(e) => setReviewText(e.target.value)}
                                    disabled={reviewSubmitting}
                                />
                                {reviewError && <div className={styles.reviewFormError}>{reviewError}</div>}
                                {reviewSuccess && (
                                    <div className={styles.reviewFormSuccess}>Спасибо, отзыв опубликован</div>
                                )}
                                <button
                                    type="submit"
                                    className={styles.reviewSubmitBtn}
                                    disabled={reviewSubmitting}
                                >
                                    {reviewSubmitting ? 'Отправка...' : 'Отправить отзыв'}
                                </button>
                            </form>
                        )}

                        {isTraveler &&
                            AuthService.isAuthenticated() &&
                            isAlreadyBooked &&
                            !isTripCompleted &&
                            !hasUserReview && (
                                <p className={styles.reviewsHint}>
                                    Отзыв можно оставить после окончания путешествия
                                </p>
                            )}

                        {reviewsLoading ? (
                            <p className={styles.reviewsHint}>Загрузка отзывов...</p>
                        ) : reviews.length === 0 ? (
                            <p className={styles.reviewsHint}>Пока нет отзывов</p>
                        ) : (
                            <ul className={styles.reviewsList}>
                                {reviews.map((review, idx) => (
                                    <li key={`${review.travelerId}-${idx}`} className={styles.reviewItem}>
                                        <div className={styles.reviewHeader}>
                                            <span className={styles.reviewAuthor}>{review.travelerName}</span>
                                            {renderStars(review.rating)}
                                        </div>
                                        <p className={styles.reviewText}>{review.text}</p>
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>
                </section>

                <aside className={styles.sidebar}>
                    <div className={styles.priceCard}>
                        <div className={styles.price}>{trip.price} ₽</div>
                        <div className={styles.spots}>
                            {trip.hasAvailableSpots 
                                ? `Мест осталось: ${trip.maxParticipants - trip.currentParticipants}` 
                                : "Мест нет"}
                        </div>
                        {canShowBookingButton && (
                            <>
                                <button 
                                    className={styles.bookBtn} 
                                    disabled={!trip.hasAvailableSpots || isBooking || showSuccess}
                                    onClick={handleBooking}
                                >
                                    {isBooking ? 'Секунду...' : showSuccess ? 'Готово!' : 'Забронировать'}
                                </button>
                                
                                {bookingError && <div className={styles.bookingError}>{bookingError}</div>}
                            </>
                        )}
                        {canBook && bookingStatusMessage && (
                            <div className={styles.bookingStatus}>{bookingStatusMessage}</div>
                        )}
                    </div>

                    <div className={styles.guideCard}>
                        <h3>Ваш гид</h3>
                        <p><strong>Имя:</strong> {trip.guideName}</p>
                        <p><strong>Email:</strong> {trip.guideEmail}</p>
                        <button
                            type="button"
                            className={styles.guideTripsBtn}
                            onClick={handleGuideTripsClick}
                        >
                            Все путешествия гида
                        </button>
                    </div>
                </aside>
            </div>

            {lbOpen && (
                <Lightbox 
                    images={images} 
                    currentIndex={lbIndex} 
                    onClose={closeLightbox} 
                    onNavigate={setLbIndex} 
                />
            )}
        </div>
    );
};

export default TripDetails;
