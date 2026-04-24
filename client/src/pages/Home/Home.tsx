import React, { useEffect, useRef, useState } from 'react';
import { TripService } from '../../services/trip.service';
import TripCard from '../../components/TripCard/TripCard';
import { API_CONFIG } from '../../config';
import styles from './Home.module.css';

const initialFilters = {
    title: '',
    type: '',
    dateFrom: '',
    dateTo: '',
    page: 1,
    size: 6
};

export default function Home() {
    const [trips, setTrips] = useState<any[]>([]);
    const [tripImages, setTripImages] = useState<Record<number, string>>({});
    const [loading, setLoading] = useState(false);
    const [loadingMore, setLoadingMore] = useState(false);
    const [hasMore, setHasMore] = useState(false);
    const [filters, setFilters] = useState(initialFilters);
    const loadMoreRef = useRef<HTMLDivElement | null>(null);

    const loadTrips = async (currentFilters = filters, append = false) => {
        if (append) {
            setLoadingMore(true);
        } else {
            setLoading(true);
        }

        try {
            const data = await TripService.getAllTrips(currentFilters);
            const nextTrips = Array.isArray(data?.content) ? data.content : [];

            setTrips((prevTrips) => (append ? [...prevTrips, ...nextTrips] : nextTrips));
            setHasMore(Boolean(data) && !data.last && nextTrips.length > 0);
        } catch (e) {
            console.error('Search error:', e);
            if (!append) {
                setTrips([]);
            }
            setHasMore(false);
        } finally {
            if (append) {
                setLoadingMore(false);
            } else {
                setLoading(false);
            }
        }
    };

    useEffect(() => {
        loadTrips(initialFilters);
    }, []);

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

    useEffect(() => {
        const target = loadMoreRef.current;

        if (!target || loading || loadingMore || !hasMore) {
            return;
        }

        const observer = new IntersectionObserver(
            (entries) => {
                const entry = entries[0];
                if (!entry?.isIntersecting) return;

                const nextFilters = {
                    ...filters,
                    page: filters.page + 1,
                    size: 6,
                };

                setFilters(nextFilters);
                loadTrips(nextFilters, true);
            },
            {
                rootMargin: '300px 0px',
            }
        );

        observer.observe(target);

        return () => observer.disconnect();
    }, [filters, hasMore, loading, loadingMore]);

    const handleSearch = (e: React.FormEvent) => {
        e.preventDefault();
        const nextFilters = { ...filters, page: 1, size: 6 };
        setFilters(nextFilters);
        loadTrips(nextFilters);
    };

    const resetFilters = () => {
        setFilters(initialFilters);
        loadTrips(initialFilters);
    };

    const isFiltersActive =
        filters.title !== initialFilters.title ||
        filters.type !== initialFilters.type ||
        filters.dateFrom !== initialFilters.dateFrom ||
        filters.dateTo !== initialFilters.dateTo;

    return (
        <div className={styles.wrapper}>
            <section className={styles.hero}>
                <div className={styles.heroContent}>
                    <h1>Откройте мир пеших приключений</h1>

                    <div className={styles.searchCard}>
                        <form onSubmit={handleSearch} className={styles.searchForm}>
                            <div className={styles.formGroup}>
                                <label>Название маршрута</label>
                                <input
                                    type="text"
                                    placeholder="Например: Эльбрус, Алтай..."
                                    value={filters.title}
                                    onChange={(e) => setFilters({ ...filters, title: e.target.value })}
                                />
                            </div>

                            <div className={styles.formGroup}>
                                <label>Дата начала</label>
                                <input
                                    type="date"
                                    value={filters.dateFrom}
                                    onChange={(e) => setFilters({ ...filters, dateFrom: e.target.value })}
                                />
                            </div>

                            <div className={styles.formGroup}>
                                <label>Дата окончания</label>
                                <input
                                    type="date"
                                    value={filters.dateTo}
                                    onChange={(e) => setFilters({ ...filters, dateTo: e.target.value })}
                                />
                            </div>

                            <div className={styles.formGroup}>
                                <label>Тип маршрута</label>
                                <select
                                    value={filters.type}
                                    onChange={(e) => setFilters({ ...filters, type: e.target.value })}
                                >
                                    <option value="">Все типы</option>
                                    <option value="HIKING">Пеший</option>
                                    <option value="MOUNTAIN">Горный</option>
                                    <option value="WATER">Водный</option>
                                </select>
                            </div>

                            <button type="submit" className={styles.searchBtn}>
                                {loading ? 'Поиск...' : 'Найти маршруты'}
                            </button>

                            {isFiltersActive && (
                                <button type="button" className={styles.resetBtn} onClick={resetFilters}>
                                    Очистить фильтры
                                </button>
                            )}
                        </form>
                    </div>
                </div>
            </section>

            <section className={styles.popularRoutes}>
                <div className={styles.routesGrid}>
                    {trips.length > 0 ? (
                        trips.map((trip) => (
                            <TripCard key={trip.id} trip={trip} imageUrl={tripImages[trip.id]} showTravelStatus />
                        ))
                    ) : (
                        <p className={styles.emptyText}>Маршруты не найдены</p>
                    )}
                </div>

                {trips.length > 0 && hasMore && <div ref={loadMoreRef} className={styles.loadMoreTrigger} />}
                {loadingMore && <p className={styles.loadingMoreText}>Загрузка...</p>}
            </section>
        </div>
    );
}
