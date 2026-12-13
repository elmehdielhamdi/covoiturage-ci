package fr.univ.covoiturage;

import fr.univ.covoiturage.model.Rating;
import fr.univ.covoiturage.model.RequestRefusal;
import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.repository.RatingRepository;
import fr.univ.covoiturage.repository.RequestRefusalRepository;
import fr.univ.covoiturage.repository.RideRequestRepository;
import fr.univ.covoiturage.repository.TripRepository;
import fr.univ.covoiturage.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TestSupport {
    private TestSupport() {
    }

    public static void inject(Object target, String fieldName, Object value) {
        Field field = findField(target.getClass(), fieldName);
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static void setId(Object entity, Long id) {
        Field field = findField(entity.getClass(), "id");
        try {
            field.setAccessible(true);
            field.set(entity, id);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static UserAccount user(long id, String firstName, String lastName, String email) {
        UserAccount user = new UserAccount();
        setId(user, id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPasswordHash("$2a$10$TqQrLKjRQDA2WHCEgYyE7upMsBuj4kShkLvmR/Bk.Qh.Nl86JvXIm");
        user.setAvailableSeats(0);
        return user;
    }

    public static RideRequest rideRequest(long id, UserAccount passenger, RequestStatus status) {
        return rideRequest(id, passenger, status, "Campus", "Station", LocalDateTime.now());
    }

    public static RideRequest rideRequest(long id, UserAccount passenger, RequestStatus status, int requestedSeats) {
        return rideRequest(id, passenger, status, "Campus", "Station", requestedSeats, LocalDateTime.now());
    }

    public static RideRequest rideRequest(
            long id,
            UserAccount passenger,
            RequestStatus status,
            String pickupLocation,
            String destination,
            LocalDateTime createdAt
    ) {
        return rideRequest(id, passenger, status, pickupLocation, destination, 1, createdAt);
    }

    public static RideRequest rideRequest(
            long id,
            UserAccount passenger,
            RequestStatus status,
            String pickupLocation,
            String destination,
            int requestedSeats,
            LocalDateTime createdAt
    ) {
        RideRequest request = new RideRequest();
        setId(request, id);
        request.setPassenger(passenger);
        request.setStatus(status);
        request.setPickupLocation(pickupLocation);
        request.setDestination(destination);
        request.setRequestedSeats(requestedSeats);
        request.setCreatedAt(createdAt);
        return request;
    }

    public static Trip trip(long id, RideRequest rideRequest, UserAccount driver, UserAccount passenger, TripStatus status) {
        Trip trip = new Trip();
        setId(trip, id);
        trip.setRideRequest(rideRequest);
        trip.setDriver(driver);
        trip.setPassenger(passenger);
        trip.setStatus(status);
        trip.setCreatedAt(LocalDateTime.now());
        return trip;
    }

    public static RequestRefusal refusal(long id, RideRequest rideRequest, UserAccount driver) {
        RequestRefusal refusal = new RequestRefusal();
        setId(refusal, id);
        refusal.setRideRequest(rideRequest);
        refusal.setDriver(driver);
        refusal.setCreatedAt(LocalDateTime.now());
        return refusal;
    }

    public static Rating rating(long id, Trip trip, UserAccount rater, UserAccount ratedUser, int score) {
        Rating rating = new Rating();
        setId(rating, id);
        rating.setTrip(trip);
        rating.setRater(rater);
        rating.setRatedUser(ratedUser);
        rating.setScore(score);
        rating.setCreatedAt(LocalDateTime.now());
        return rating;
    }

    private static Field findField(Class<?> type, String fieldName) {
        Class<?> current = type;

        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException exception) {
                current = current.getSuperclass();
            }
        }

        throw new IllegalArgumentException("Field not found: " + fieldName);
    }

    private static boolean sameUser(UserAccount left, UserAccount right) {
        return left != null && right != null && left.getId() != null && left.getId().equals(right.getId());
    }

    private static boolean sameRequest(RideRequest left, RideRequest right) {
        return left != null && right != null && left.getId() != null && left.getId().equals(right.getId());
    }

    private static boolean sameTrip(Trip left, Trip right) {
        return left != null && right != null && left.getId() != null && left.getId().equals(right.getId());
    }

    public static final class FakeUserRepository extends UserRepository {
        private final List<UserAccount> users = new ArrayList<>();
        private long nextId = 1;

        public UserAccount add(UserAccount user) {
            users.add(user);
            nextId = Math.max(nextId, user.getId() + 1);
            return user;
        }

        public List<UserAccount> all() {
            return users;
        }

        @Override
        public void save(UserAccount user) {
            if (user.getId() == null) {
                setId(user, nextId++);
            }

            users.add(user);
        }

        @Override
        public UserAccount findById(Long id) {
            return users.stream()
                    .filter(user -> user.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public UserAccount findByIdForUpdate(Long id) {
            return findById(id);
        }

        @Override
        public UserAccount findByEmail(String email) {
            return users.stream()
                    .filter(user -> user.getEmail().equals(email))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public boolean existsByEmail(String email) {
            return findByEmail(email) != null;
        }
    }

    public static final class FakeRideRequestRepository extends RideRequestRepository {
        private final List<RideRequest> requests = new ArrayList<>();
        private final FakeRequestRefusalRepository requestRefusalRepository;
        private long nextId = 1;

        public FakeRideRequestRepository() {
            this(null);
        }

        public FakeRideRequestRepository(FakeRequestRefusalRepository requestRefusalRepository) {
            this.requestRefusalRepository = requestRefusalRepository;
        }

        public RideRequest add(RideRequest request) {
            requests.add(request);
            nextId = Math.max(nextId, request.getId() + 1);
            return request;
        }

        public List<RideRequest> all() {
            return requests;
        }

        @Override
        public void save(RideRequest rideRequest) {
            if (rideRequest.getId() == null) {
                setId(rideRequest, nextId++);
            }

            requests.add(rideRequest);
        }

        @Override
        public RideRequest findById(Long id) {
            return requests.stream()
                    .filter(request -> request.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public RideRequest findByIdForUpdate(Long id) {
            return findById(id);
        }

        @Override
        public List<RideRequest> findAvailableForDriver(UserAccount driver) {
            Integer availableSeats = driver.getAvailableSeats();

            return requests.stream()
                    .filter(request -> request.getStatus() == RequestStatus.PENDING)
                    .filter(request -> !sameUser(request.getPassenger(), driver))
                    .filter(request -> availableSeats != null
                            && request.getRequestedSeats() != null
                            && request.getRequestedSeats() <= availableSeats)
                    .filter(request -> requestRefusalRepository == null
                            || !requestRefusalRepository.existsByRideRequestAndDriver(request, driver))
                    .sorted(Comparator.comparing(RideRequest::getCreatedAt).reversed())
                    .toList();
        }

        @Override
        public List<RideRequest> findByPassenger(UserAccount passenger) {
            return requests.stream()
                    .filter(request -> sameUser(request.getPassenger(), passenger))
                    .sorted(Comparator.comparing(RideRequest::getCreatedAt).reversed())
                    .toList();
        }

        @Override
        public RideRequest findActiveByPassenger(UserAccount passenger) {
            return requests.stream()
                    .filter(request -> sameUser(request.getPassenger(), passenger))
                    .filter(request -> request.getStatus() == RequestStatus.PENDING)
                    .sorted(Comparator.comparing(RideRequest::getCreatedAt).reversed())
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public RideRequest findByIdAndPassenger(Long id, UserAccount passenger) {
            return requests.stream()
                    .filter(request -> request.getId().equals(id))
                    .filter(request -> sameUser(request.getPassenger(), passenger))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public RideRequest findByIdAndPassengerForUpdate(Long id, UserAccount passenger) {
            return findByIdAndPassenger(id, passenger);
        }
    }

    public static final class FakeRequestRefusalRepository extends RequestRefusalRepository {
        private final List<RequestRefusal> refusals = new ArrayList<>();
        private long nextId = 1;

        public RequestRefusal add(RequestRefusal refusal) {
            refusals.add(refusal);
            nextId = Math.max(nextId, refusal.getId() + 1);
            return refusal;
        }

        public List<RequestRefusal> all() {
            return refusals;
        }

        @Override
        public void save(RequestRefusal requestRefusal) {
            if (requestRefusal.getId() == null) {
                setId(requestRefusal, nextId++);
            }

            refusals.add(requestRefusal);
        }

        @Override
        public boolean existsByRideRequestAndDriver(RideRequest rideRequest, UserAccount driver) {
            return refusals.stream()
                    .anyMatch(refusal -> sameRequest(refusal.getRideRequest(), rideRequest)
                            && sameUser(refusal.getDriver(), driver));
        }

        @Override
        public List<RequestRefusal> findByDriver(UserAccount driver) {
            return refusals.stream()
                    .filter(refusal -> sameUser(refusal.getDriver(), driver))
                    .sorted(Comparator.comparing(RequestRefusal::getCreatedAt).reversed())
                    .toList();
        }
    }

    public static final class FakeTripRepository extends TripRepository {
        private final List<Trip> trips = new ArrayList<>();
        private long nextId = 1;

        public Trip add(Trip trip) {
            trips.add(trip);
            nextId = Math.max(nextId, trip.getId() + 1);
            return trip;
        }

        public List<Trip> all() {
            return trips;
        }

        @Override
        public void save(Trip trip) {
            if (trip.getId() == null) {
                setId(trip, nextId++);
            }

            trips.add(trip);
        }

        @Override
        public Trip findById(Long id) {
            return trips.stream()
                    .filter(trip -> trip.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public List<Trip> findByParticipant(UserAccount participant) {
            return trips.stream()
                    .filter(trip -> sameUser(trip.getDriver(), participant)
                            || sameUser(trip.getPassenger(), participant))
                    .sorted(Comparator.comparing(Trip::getCreatedAt).reversed())
                    .toList();
        }

        @Override
        public List<Trip> findByPassenger(UserAccount passenger) {
            return trips.stream()
                    .filter(trip -> sameUser(trip.getPassenger(), passenger))
                    .sorted(Comparator.comparing(Trip::getCreatedAt).reversed())
                    .toList();
        }

        @Override
        public List<Trip> findByDriver(UserAccount driver) {
            return trips.stream()
                    .filter(trip -> sameUser(trip.getDriver(), driver))
                    .sorted(Comparator.comparing(Trip::getCreatedAt).reversed())
                    .toList();
        }

        @Override
        public Trip findByIdAndParticipant(Long id, UserAccount participant) {
            return trips.stream()
                    .filter(trip -> trip.getId().equals(id))
                    .filter(trip -> sameUser(trip.getDriver(), participant)
                            || sameUser(trip.getPassenger(), participant))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public Trip findByIdAndPassenger(Long id, UserAccount passenger) {
            return trips.stream()
                    .filter(trip -> trip.getId().equals(id))
                    .filter(trip -> sameUser(trip.getPassenger(), passenger))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public Trip findByIdAndDriver(Long id, UserAccount driver) {
            return trips.stream()
                    .filter(trip -> trip.getId().equals(id))
                    .filter(trip -> sameUser(trip.getDriver(), driver))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public Trip findByIdAndParticipantForUpdate(Long id, UserAccount participant) {
            return findByIdAndParticipant(id, participant);
        }

        @Override
        public Trip findByIdAndDriverForUpdate(Long id, UserAccount driver) {
            return findByIdAndDriver(id, driver);
        }

        @Override
        public Trip findActiveByPassenger(UserAccount passenger) {
            return trips.stream()
                    .filter(trip -> trip.getStatus() == TripStatus.IN_PROGRESS)
                    .filter(trip -> sameUser(trip.getPassenger(), passenger))
                    .sorted(Comparator.comparing(Trip::getCreatedAt).reversed())
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public boolean existsByRideRequest(RideRequest rideRequest) {
            return trips.stream().anyMatch(trip -> sameRequest(trip.getRideRequest(), rideRequest));
        }

        @Override
        public boolean existsActiveByDriver(UserAccount driver) {
            return trips.stream()
                    .filter(trip -> trip.getStatus() == TripStatus.IN_PROGRESS)
                    .anyMatch(trip -> sameUser(trip.getDriver(), driver));
        }

        @Override
        public boolean existsActiveByPassenger(UserAccount passenger) {
            return trips.stream()
                    .filter(trip -> trip.getStatus() == TripStatus.IN_PROGRESS)
                    .anyMatch(trip -> sameUser(trip.getPassenger(), passenger));
        }
    }

    public static final class FakeRatingRepository extends RatingRepository {
        private final List<Rating> ratings = new ArrayList<>();
        private long nextId = 1;

        public Rating add(Rating rating) {
            ratings.add(rating);
            nextId = Math.max(nextId, rating.getId() + 1);
            return rating;
        }

        public List<Rating> all() {
            return ratings;
        }

        @Override
        public void save(Rating rating) {
            if (rating.getId() == null) {
                setId(rating, nextId++);
            }

            ratings.add(rating);
        }

        @Override
        public Rating findByTripAndRater(Trip trip, UserAccount rater) {
            return ratings.stream()
                    .filter(rating -> sameTrip(rating.getTrip(), trip))
                    .filter(rating -> sameUser(rating.getRater(), rater))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public boolean existsByTripAndRater(Trip trip, UserAccount rater) {
            return findByTripAndRater(trip, rater) != null;
        }
    }

    public static final class FakeHttpExchange {
        private final Map<String, Object> attributes = new HashMap<>();
        private final Map<String, String> parameters = new HashMap<>();
        private boolean sessionCreated;

        public HttpServletRequest request() {
            InvocationHandler handler = (proxy, method, args) -> handleRequestMethod(method, args);
            return (HttpServletRequest) Proxy.newProxyInstance(
                    HttpServletRequest.class.getClassLoader(),
                    new Class<?>[]{HttpServletRequest.class},
                    handler
            );
        }

        public void parameter(String name, String value) {
            parameters.put(name, value);
        }

        private Object handleRequestMethod(Method method, Object[] args) {
            String name = method.getName();

            if ("getSession".equals(name) && (args == null || args.length == 0)) {
                sessionCreated = true;
                return session();
            }

            if ("getSession".equals(name) && args != null && args.length == 1) {
                boolean create = Boolean.TRUE.equals(args[0]);

                if (create) {
                    sessionCreated = true;
                }

                return sessionCreated ? session() : null;
            }

            if ("getParameter".equals(name)) {
                return parameters.get((String) args[0]);
            }

            return defaultValue(method);
        }

        private HttpSession session() {
            InvocationHandler handler = (proxy, method, args) -> handleSessionMethod(method, args);
            return (HttpSession) Proxy.newProxyInstance(
                    HttpSession.class.getClassLoader(),
                    new Class<?>[]{HttpSession.class},
                    handler
            );
        }

        private Object handleSessionMethod(Method method, Object[] args) {
            String name = method.getName();

            if ("getAttribute".equals(name)) {
                return attributes.get((String) args[0]);
            }

            if ("setAttribute".equals(name)) {
                attributes.put((String) args[0], args[1]);
                return null;
            }

            if ("removeAttribute".equals(name)) {
                attributes.remove((String) args[0]);
                return null;
            }

            if ("invalidate".equals(name)) {
                attributes.clear();
                sessionCreated = false;
                return null;
            }

            return defaultValue(method);
        }

        private Object defaultValue(Method method) {
            Class<?> returnType = method.getReturnType();

            if (returnType == boolean.class) {
                return false;
            }

            if (returnType == int.class) {
                return 0;
            }

            if (returnType == long.class) {
                return 0L;
            }

            return null;
        }
    }
}
