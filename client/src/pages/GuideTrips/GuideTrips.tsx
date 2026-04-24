import React, { useEffect, useState } from 'react';
import { useLocation, useParams } from 'react-router-dom';
import TripCard from '../../components/TripCard/TripCard';
import { TripService } from '../../services/trip.service';
import { API_CONFIG } from '../../config';
import styles from '../MyTravels/MyTravels.module.css';

type LocationState = {
    guideName?: string;
};

type GuideTripFilter = 'all' | 'upcoming' | 'past';

const GuideTrips: React.FC = () => {
    const { guideId } = useParams<{ guideId: string }>();
    const location = useLocation();
    const state = location.state as LocationState | null;

    const [trips, setTrips] = useState<any[]>([]);
    const [tripImages, setTripImages] = useState<Record<number, string>>({});
    const [loading, setLoading] = useState(false);
    const [tripFilter, setTripFilter] = useState<GuideTripFilter>('all');

    const guideName = state?.guideName?.trim() || 'гида';
    const now = new Date();

    const displayedTrips = trips.filter((trip) => {
        if (tripFilter === 'all') {
            return true;
        }

        const tripEnd = trip?.dateTo ? new Date(trip.dateTo) : null;
        if (!tripEnd || Number.isNaN(tripEnd.getTime())) {
            return tripFilter !== 'past';
        }

        return tripFilter === 'past' ? tripEnd < now : tripEnd >= now;
    });

    useEffect(() => {
        if (!guideId) {
            setTrips([]);
            return;
        }

        const loadGuideTrips = async () => {
            setLoading(true);
            try {
                const data = await TripService.getTripsByGuideId(guideId);
                setTrips(data);
            } catch (e) {
                console.error('Load guide trips error:', e);
                setTrips([]);
            } finally {
                setLoading(false);
            }
        };

        loadGuideTrips();
    }, [guideId]);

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
                    <h1>Гид {guideName}</h1>
                    <div className={styles.filterRow}>
                        <button
                            type="button"
                            className={`${styles.filterButton} ${tripFilter === 'all' ? styles.filterButtonActive : ''}`}
                            onClick={() => setTripFilter('all')}
                        >
                            Все
                        </button>
                        <button
                            type="button"
                            className={`${styles.filterButton} ${tripFilter === 'upcoming' ? styles.filterButtonActive : ''}`}
                            onClick={() => setTripFilter('upcoming')}
                        >
                            Предстоящие
                        </button>
                        <button
                            type="button"
                            className={`${styles.filterButton} ${tripFilter === 'past' ? styles.filterButtonActive : ''}`}
                            onClick={() => setTripFilter('past')}
                        >
                            Прошедшие
                        </button>
                    </div>
                </div>
            </section>

            <section className={styles.popularRoutes}>
                <div className={styles.routesGrid}>
                    {loading ? (
                        <p className={styles.emptyText}>Загрузка...</p>
                    ) : displayedTrips.length > 0 ? (
                        displayedTrips.map((trip) => (
                            <TripCard key={trip.id} trip={trip} imageUrl={tripImages[trip.id]} />
                        ))
                    ) : (
                        <p className={styles.emptyText}>
                            {tripFilter === 'past'
                                ? 'У этого гида пока нет прошедших путешествий'
                                : tripFilter === 'upcoming'
                                    ? 'У этого гида пока нет предстоящих путешествий'
                                    : 'У этого гида пока нет путешествий'}
                        </p>
                    )}
                </div>
            </section>
        </div>
    );
};

export default GuideTrips;
