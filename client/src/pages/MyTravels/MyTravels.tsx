import React, { useEffect, useState } from 'react';
import TripCard from '../../components/TripCard/TripCard';
import { TripService } from '../../services/trip.service';
import { API_CONFIG } from '../../config';
import { AuthService } from '../../services/auth.service';
import styles from './MyTravels.module.css';

type GuideTripFilter = 'all' | 'upcoming' | 'past';

const MyTravels: React.FC = () => {
    const [trips, setTrips] = useState<any[]>([]);
    const [tripImages, setTripImages] = useState<Record<number, string>>({});
    const [loading, setLoading] = useState(false);
    const [guideFilter, setGuideFilter] = useState<GuideTripFilter>('all');

    const role = AuthService.getRole();
    const isGuide = role === 'ROLE_GUIDE';
    const now = new Date();

    const displayedTrips = trips.filter((trip) => {
        if (!isGuide || guideFilter === 'all') {
            return true;
        }

        const tripEnd = trip?.dateTo ? new Date(trip.dateTo) : null;
        if (!tripEnd || Number.isNaN(tripEnd.getTime())) {
            return guideFilter !== 'past';
        }

        return guideFilter === 'past' ? tripEnd < now : tripEnd >= now;
    });

    useEffect(() => {
        const loadTrips = async () => {
            setLoading(true);
            try {
                const data = isGuide
                    ? await TripService.getGuideTrips()
                    : await TripService.getTravelerTrips();
                setTrips(data);
            } catch (e) {
                console.error('Load trips error:', e);
                setTrips([]);
            } finally {
                setLoading(false);
            }
        };

        loadTrips();
    }, [isGuide]);

    useEffect(() => {
        let isMounted = true;
        const objectUrls: string[] = [];

        const loadPreviewImages = async () => {
            if (trips.length === 0) {
                setTripImages({});
                return;
            }

            const previews = await Promise.all(
                trips.map(async (trip) => {
                    if (!trip.previewImage) {
                        return { id: trip.id, url: '' };
                    }

                    try {
                        const imageUrl = await TripService.getPhotoForTrip(`${API_CONFIG.BASE_URL}${trip.previewImage}`);
                        objectUrls.push(imageUrl);
                        return { id: trip.id, url: imageUrl };
                    } catch {
                        return { id: trip.id, url: '' };
                    }
                })
            );

            if (!isMounted) return;

            const nextImages: Record<number, string> = {};
            previews.forEach(({ id, url }) => {
                if (url) nextImages[id] = url;
            });
            setTripImages(nextImages);
        };

        loadPreviewImages();

        return () => {
            isMounted = false;
            objectUrls.forEach((url) => URL.revokeObjectURL(url));
        };
    }, [trips]);

    return (
        <div className={styles.wrapper}>
            <section className={styles.titleSection}>
                <div className={styles.container}>
                    <h1>Мои путешествия</h1>
                    {isGuide && (
                        <div className={styles.filterRow}>
                            <button
                                type="button"
                                className={`${styles.filterButton} ${guideFilter === 'all' ? styles.filterButtonActive : ''}`}
                                onClick={() => setGuideFilter('all')}
                            >
                                Все
                            </button>
                            <button
                                type="button"
                                className={`${styles.filterButton} ${guideFilter === 'upcoming' ? styles.filterButtonActive : ''}`}
                                onClick={() => setGuideFilter('upcoming')}
                            >
                                Предстоящие
                            </button>
                            <button
                                type="button"
                                className={`${styles.filterButton} ${guideFilter === 'past' ? styles.filterButtonActive : ''}`}
                                onClick={() => setGuideFilter('past')}
                            >
                                Прошедшие
                            </button>
                        </div>
                    )}
                </div>
            </section>

            <section className={styles.popularRoutes}>
                <div className={styles.routesGrid}>
                    {loading ? (
                        <p className={styles.emptyText}>Загрузка...</p>
                    ) : displayedTrips.length > 0 ? (
                        displayedTrips.map((trip) => (
                            <TripCard key={trip.id} trip={trip} imageUrl={tripImages[trip.id]} showTravelStatus />
                        ))
                    ) : (
                        <p className={styles.emptyText}>
                            {isGuide
                                ? guideFilter === 'past'
                                    ? 'У вас пока нет прошедших путешествий'
                                    : guideFilter === 'upcoming'
                                        ? 'У вас пока нет предстоящих путешествий'
                                        : 'У вас пока нет созданных путешествий'
                                : 'У вас пока нет путешествий'}
                        </p>
                    )}
                </div>
            </section>
        </div>
    );
};

export default MyTravels;
