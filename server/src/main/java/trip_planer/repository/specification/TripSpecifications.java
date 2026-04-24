package trip_planer.repository.specification;

import jakarta.persistence.criteria.Expression;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import trip_planer.model.entity.Trip;
import trip_planer.model.enums.TripType;
import trip_planer.util.DateTimeUtils;
import trip_planer.util.SQLFunctionName;
import trip_planer.util.SQLLiteralsName;
import trip_planer.util.TripFieldsName;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
public class TripSpecifications {
    public static Specification<Trip> hasNotStartedYet(LocalDateTime now) {
        return (root, query, cb) -> {
            if (now == null) return cb.conjunction();
            return cb.greaterThan(root.get(TripFieldsName.DATE_FROM), now);
        };
    }

    public static Specification<Trip> hasDateFrom(LocalDate dateFrom) {
        return (root, query, cb) -> {
            if (dateFrom == null) return cb.conjunction();
            Expression<LocalDate> datePart = cb.function(
                    SQLFunctionName.DATE, LocalDate.class,
                    root.get(TripFieldsName.DATE_FROM)
            );
            return cb.equal(datePart, dateFrom);
        };
    }

    public static Specification<Trip> hasDateTo(LocalDate dateTo) {
        return (root, query, cb) -> {
            if (dateTo == null) return cb.conjunction();
            Expression<LocalDate> datePart = cb.function(
                    SQLFunctionName.DATE, LocalDate.class,
                    root.get(TripFieldsName.DATE_TO)
            );
            return cb.equal(datePart, dateTo);
        };
    }

    public static Specification<Trip> hasDurationDays(Integer days) {
        return (root, query, cb) -> {
            if (days == null) return cb.conjunction();

            Expression<Double> epochTo = cb.function(
                    SQLFunctionName.DATE_PART, Double.class,
                    cb.literal(SQLLiteralsName.EPOCH), root.get(TripFieldsName.DATE_TO)
            );
            Expression<Double> epochFrom = cb.function(
                    SQLFunctionName.DATE_PART, Double.class,
                    cb.literal(SQLLiteralsName.EPOCH), root.get(TripFieldsName.DATE_FROM)
            );
            Expression<Double> diffSeconds = cb.diff(epochTo, epochFrom);
            Expression<Double> diffDays = cb.prod(diffSeconds, DateTimeUtils.secondsPerDayFactor());
            Expression<Long> roundedDays = cb.function(SQLFunctionName.ROUND, Long.class, diffDays);

            log.info("diffSeconds: {}; days: {}; diffInDays: {}", diffSeconds, days, (diffSeconds));
            return cb.equal(roundedDays, days.longValue());
        };
    }

    public static Specification<Trip> hasType(TripType type) {
        return (root, query, cb) -> {
            if (type == null) return cb.conjunction();
            return cb.equal(root.get(TripFieldsName.TYPE), type);
        };
    }

    public static Specification<Trip> priceBetween(Double minPrice, Double maxPrice) {
        return (root, query, cb) -> {
            if (minPrice == null && maxPrice == null) return cb.conjunction();

            if (minPrice != null && maxPrice != null) {
                return cb.between(root.get(TripFieldsName.PRICE), minPrice, maxPrice);
            } else if (minPrice != null) {
                return cb.greaterThanOrEqualTo(root.get(TripFieldsName.PRICE), minPrice);
            } else {
                return cb.lessThanOrEqualTo(root.get(TripFieldsName.PRICE), maxPrice);
            }
        };
    }
}
