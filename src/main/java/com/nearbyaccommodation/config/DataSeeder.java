package com.nearbyaccommodation.config;

import com.nearbyaccommodation.entity.Accommodation;
import com.nearbyaccommodation.entity.Admin;
import com.nearbyaccommodation.entity.Booking;
import com.nearbyaccommodation.entity.Device;
import com.nearbyaccommodation.entity.Driver;
import com.nearbyaccommodation.entity.Room;
import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.enums.AccommodationType;
import com.nearbyaccommodation.enums.BookingStatus;
import com.nearbyaccommodation.enums.DriverAvailabilityStatus;
import com.nearbyaccommodation.enums.PaymentStatus;
import com.nearbyaccommodation.enums.RoomAvailabilityStatus;
import com.nearbyaccommodation.enums.RoomType;
import com.nearbyaccommodation.repository.AccommodationRepository;
import com.nearbyaccommodation.repository.AdminRepository;
import com.nearbyaccommodation.repository.BookingRepository;
import com.nearbyaccommodation.repository.DeviceRepository;
import com.nearbyaccommodation.repository.DriverRepository;
import com.nearbyaccommodation.repository.RoomRepository;
import com.nearbyaccommodation.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final AccommodationRepository accommodationRepository;
    private final RoomRepository roomRepository;
    private final DriverRepository driverRepository;
    private final DeviceRepository deviceRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            AdminRepository adminRepository,
            AccommodationRepository accommodationRepository,
            RoomRepository roomRepository,
            DriverRepository driverRepository,
            DeviceRepository deviceRepository,
            BookingRepository bookingRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.accommodationRepository = accommodationRepository;
        this.roomRepository = roomRepository;
        this.driverRepository = driverRepository;
        this.deviceRepository = deviceRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Override
    public void run(String... args) {
        if (accommodationRepository.count() > 0) {
            log.info("Data already seeded - skipping");
            return;
        }

        log.info("Seeding database with sample data...");

        User adminUser = createUserIfNotExists("admin@navcom.com", "Admin", "NAVCOM", "+255700000000", "admin123", "admin");
        Admin adminEntity = adminRepository.findByUserUserId(adminUser.getUserId())
                .orElseGet(() -> {
                    Admin a = new Admin();
                    a.setUser(adminUser);
                    a.setAdminLevel("PLATFORM_ADMIN");
                    a.setActive(true);
                    return adminRepository.save(a);
                });

        User customAdminUser = createUserIfNotExists("chanlanmiddle08@gmail.com", "Chanlan", "Middle", "+255700000001", "Magufuli@2027", "admin");
        adminRepository.findByUserUserId(customAdminUser.getUserId())
                .orElseGet(() -> {
                    Admin a = new Admin();
                    a.setUser(customAdminUser);
                    a.setAdminLevel("PLATFORM_ADMIN");
                    a.setActive(true);
                    return adminRepository.save(a);
                });

        User endUser = createUserIfNotExists("juma@example.com", "Juma", "Mwakinyali", "+255712345678", "password123", "enduser");
        User secondUser = createUserIfNotExists("anna@example.com", "Anna", "Mwangi", "+255723456789", "password123", "enduser");

        List<Driver> drivers = seedDrivers();

        List<Accommodation> accommodations = seedAccommodations(adminEntity);
        for (Accommodation acc : accommodations) {
            seedRooms(acc);
        }

        seedDevices(endUser);
        seedDevices(secondUser);

        seedBookings(accommodations, endUser, drivers);

        log.info("Database seeded successfully with {} accommodations, {} drivers, {} bookings",
                accommodations.size(), drivers.size(), 3);
    }

    private User createUserIfNotExists(String email, String firstName, String lastName, String phone, String password, String userType) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    User u = new User();
                    u.setFirstName(firstName);
                    u.setLastName(lastName);
                    u.setEmail(email);
                    u.setPhoneNumber(phone);
                    u.setPasswordHash(passwordEncoder.encode(password));
                    u.setUserType(userType);
                    u.setActive(true);
                    return userRepository.save(u);
                });
    }

    private List<Driver> seedDrivers() {
        Driver d1 = new Driver();
        d1.setFirstName("Hamza");
        d1.setLastName("Khamis");
        d1.setPhoneNumber("+255765432109");
        d1.setEmail("hamza@example.com");
        d1.setLicenseNumber("DL-2024-001");
        d1.setVehicleType("Toyota RAV4");
        d1.setVehicleRegistrationNumber("TZB-1234-X");
        d1.setVehicleCapacity(4);
        d1.setCurrentLatitude(new BigDecimal("-6.8050000"));
        d1.setCurrentLongitude(new BigDecimal("39.2720000"));
        d1.setAvailabilityStatus(DriverAvailabilityStatus.AVAILABLE);
        d1.setActive(true);
        d1.setCreatedAt(Instant.now());
        d1.setUpdatedAt(Instant.now());
        driverRepository.save(d1);

        Driver d2 = new Driver();
        d2.setFirstName("Salma");
        d2.setLastName("Abdallah");
        d2.setPhoneNumber("+255754321098");
        d2.setEmail("salma@example.com");
        d2.setLicenseNumber("DL-2024-002");
        d2.setVehicleType("Suzuki Swift");
        d2.setVehicleRegistrationNumber("TZA-5678-Y");
        d2.setVehicleCapacity(3);
        d2.setCurrentLatitude(new BigDecimal("-6.8100000"));
        d2.setCurrentLongitude(new BigDecimal("39.2900000"));
        d2.setAvailabilityStatus(DriverAvailabilityStatus.AVAILABLE);
        d2.setActive(true);
        d2.setCreatedAt(Instant.now());
        d2.setUpdatedAt(Instant.now());
        driverRepository.save(d2);

        return List.of(d1, d2);
    }

    private List<Accommodation> seedAccommodations(Admin admin) {
        String hotelAmenities = "[\"Free WiFi\",\"Parking\",\"Restaurant\",\"Room Service\",\"Swimming Pool\",\"Airport Shuttle\"]";
        String guestHouseAmenities = "[\"Free WiFi\",\"Parking\",\"Breakfast Included\"]";
        List<SeedAccommodation> seeds = List.of(
                new SeedAccommodation("Dar es Salaam Serena Hotel", AccommodationType.HOTEL,
                        "Luxury waterfront hotel in the heart of Dar es Salaam with ocean views, pool, and fine dining.",
                        "Dar es Salaam", "Ilala", "Kivukoni", "Ohio Street",
                        "-6.8150000", "39.2890000", "+255222111000", "reservations@serena.co.tz", true,
                        "https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=800",
                        "[\"https://images.unsplash.com/photo-1562778612-e1e0cda9915c?w=800\"]",
                        hotelAmenities,
                        "Free cancellation up to 24 hours before check-in."),
                new SeedAccommodation("Harbour View Suites", AccommodationType.HOTEL,
                        "Modern serviced apartments overlooking Dar es Salaam harbour. Ideal for business travelers.",
                        "Dar es Salaam", "Ilala", "Kivukoni", "Sokoine Drive",
                        "-6.8200000", "39.2830000", "+255222111001", "info@harbourview.tz", true,
                        "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800",
                        "[\"https://images.unsplash.com/photo-1582719508461-905c673771fd?w=800\"]",
                        hotelAmenities,
                        "Free cancellation up to 24 hours before check-in."),
                new SeedAccommodation("Kariakoo Budget Inn", AccommodationType.GUEST_HOUSE,
                        "Clean, affordable rooms near Kariakoo Market. Great for budget-conscious travelers.",
                        "Dar es Salaam", "Ilala", "Kariakoo", "Mikoroshoni Street",
                        "-6.8280000", "39.2760000", "+255222111002", "kariakooinn@example.com", false,
                        "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=800",
                        "[\"https://images.unsplash.com/photo-1590490360182-c33d57733427?w=800\"]",
                        guestHouseAmenities,
                        "Free cancellation up to 24 hours before check-in."),
                new SeedAccommodation("Mbezi Beach Resort", AccommodationType.HOTEL,
                        "Beachfront resort with private beach access, restaurant, and water sports activities.",
                        "Dar es Salaam", "Kinondoni", "Mbezi Beach", "Bagamoyo Road",
                        "-6.7380000", "39.2250000", "+255222111003", "info@mbeachresort.tz", true,
                        "https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=800",
                        "[\"https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=800\"]",
                        hotelAmenities,
                        "Free cancellation up to 48 hours before check-in. 50% charge for late cancellation."),
                new SeedAccommodation("Sinza Comfort Lodge", AccommodationType.GUEST_HOUSE,
                        "Quiet guest house in Sinza neighborhood. Walking distance to shops and restaurants.",
                        "Dar es Salaam", "Kinondoni", "Sinza", "Morogoro Road",
                        "-6.7950000", "39.2580000", "+255222111004", "sinzacl@example.com", true,
                        "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?w=800",
                        "[\"https://images.unsplash.com/photo-1564013799919-ab600027ffc6?w=800\"]",
                        guestHouseAmenities,
                        "Free cancellation up to 24 hours before check-in."),
                new SeedAccommodation("Ubungo Plaza Hotel", AccommodationType.HOTEL,
                        "Conveniently located near Ubungo bus terminal. All rooms have AC and WiFi.",
                        "Dar es Salaam", "Ubungo", "Ubungo", "Nyerere Road",
                        "-6.8060000", "39.2150000", "+255222111005", "booking@ubungoplaza.tz", false,
                        "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800",
                        "[\"https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=800\"]",
                        hotelAmenities,
                        "Free cancellation up to 24 hours before check-in.")
        );

        return seeds.stream().map(s -> {
            Accommodation a = new Accommodation();
            a.setCreatedByAdmin(admin);
            a.setAccommodationName(s.name);
            a.setAccommodationType(s.type);
            a.setDescription(s.desc);
            a.setRegion(s.region);
            a.setDistrict(s.district);
            a.setWard(s.ward);
            a.setStreetAddress(s.street);
            a.setLatitude(new BigDecimal(s.lat));
            a.setLongitude(new BigDecimal(s.lng));
            a.setContactPhone(s.phone);
            a.setContactEmail(s.email);
            a.setPhotoUrl(s.photoUrl);
            a.setGalleryPhotos(s.galleryPhotos);
            a.setAmenities(s.amenities);
            a.setCancellationPolicy(s.cancellationPolicy);
            a.setVerified(s.verified);
            a.setActive(true);
            a.setCreatedAt(Instant.now());
            a.setUpdatedAt(Instant.now());
            return accommodationRepository.save(a);
        }).toList();
    }

    private void seedRooms(Accommodation acc) {
        List<SeedRoom> seeds;
        if (acc.getAccommodationType() == AccommodationType.HOTEL) {
            seeds = List.of(
                    new SeedRoom(RoomType.SINGLE, "Standard Single", 1, 0, new BigDecimal("45000"), 10, 8),
                    new SeedRoom(RoomType.DOUBLE, "Standard Double", 2, 1, new BigDecimal("65000"), 8, 6),
                    new SeedRoom(RoomType.DELUXE, "Deluxe Room", 2, 2, new BigDecimal("95000"), 5, 4),
                    new SeedRoom(RoomType.SUITE, "Executive Suite", 3, 2, new BigDecimal("150000"), 3, 2)
            );
        } else {
            seeds = List.of(
                    new SeedRoom(RoomType.SINGLE, "Single Room", 1, 0, new BigDecimal("25000"), 5, 4),
                    new SeedRoom(RoomType.DOUBLE, "Double Room", 2, 1, new BigDecimal("38000"), 4, 3),
                    new SeedRoom(RoomType.FAMILY, "Family Room", 4, 2, new BigDecimal("55000"), 3, 2)
            );
        }
        seeds.forEach(s -> {
            Room r = new Room();
            r.setAccommodation(acc);
            r.setRoomType(s.type);
            r.setRoomName(s.name);
            r.setDescription("Comfortable " + s.name.toLowerCase() + " at " + acc.getAccommodationName());
            r.setCapacityAdults(s.adults);
            r.setCapacityChildren(s.children);
            r.setPriceTzs(s.price);
            r.setAvailabilityStatus(RoomAvailabilityStatus.AVAILABLE);
            r.setTotalUnits(s.total);
            r.setAvailableUnits(s.available);
            r.setCreatedAt(Instant.now());
            r.setUpdatedAt(Instant.now());
            roomRepository.save(r);
        });
    }

    private void seedDevices(User user) {
        List<Object[]> data = List.of(
                new Object[]{"Front Door Camera", "Online", "-6.8150", "39.2890"},
                new Object[]{"Lobby Sensor", "Online", "-6.8151", "39.2891"},
                new Object[]{"Parking Gate", "Warning", "-6.8155", "39.2895"},
                new Object[]{"Pool Area Monitor", "Offline", "-6.8145", "39.2885"},
                new Object[]{"Kitchen Thermostat", "Online", "-6.8148", "39.2888"}
        );
        data.forEach(d -> {
            Device device = new Device();
            device.setDeviceName((String) d[0]);
            device.setStatus((String) d[1]);
            device.setLatitude(new BigDecimal((String) d[2]));
            device.setLongitude(new BigDecimal((String) d[3]));
            device.setUser(user);
            deviceRepository.save(device);
        });
    }

    private void seedBookings(List<Accommodation> accommodations, User user, List<Driver> drivers) {
        LocalDate now = LocalDate.now();

        List<Room> rooms1 = roomRepository.findByAccommodationAccommodationIdOrderByPriceTzsAsc(accommodations.get(1).getAccommodationId());
        if (!rooms1.isEmpty()) {
            Booking b1 = new Booking();
            b1.setUser(user);
            b1.setAccommodation(accommodations.get(1));
            b1.setRoom(rooms1.get(0));
            b1.setDriver(drivers.get(0));
            b1.setCheckInDate(now);
            b1.setCheckOutDate(now.plusDays(3));
            b1.setNumberOfAdults(2);
            b1.setNumberOfChildren(1);
            b1.setNumberOfRooms(1);
            b1.setPricePerRoomTzs(new BigDecimal("65000"));
            b1.setTotalAmountTzs(new BigDecimal("195000"));
            b1.setBookingStatus(BookingStatus.CONFIRMED);
            b1.setPaymentStatus(PaymentStatus.PAID);
            b1.setTransportRequired(true);
            b1.setPickupLocation("Julius Nyerere International Airport");
            b1.setBookedAt(Instant.now());
            b1.setUpdatedAt(Instant.now());
            bookingRepository.save(b1);
        }

        List<Room> rooms2 = roomRepository.findByAccommodationAccommodationIdOrderByPriceTzsAsc(accommodations.get(3).getAccommodationId());
        if (!rooms2.isEmpty()) {
            Booking b2 = new Booking();
            b2.setUser(user);
            b2.setAccommodation(accommodations.get(3));
            b2.setRoom(rooms2.get(0));
            b2.setCheckInDate(now.plusDays(7));
            b2.setCheckOutDate(now.plusDays(10));
            b2.setNumberOfAdults(2);
            b2.setNumberOfChildren(0);
            b2.setNumberOfRooms(2);
            b2.setPricePerRoomTzs(new BigDecimal("95000"));
            b2.setTotalAmountTzs(new BigDecimal("570000"));
            b2.setBookingStatus(BookingStatus.PENDING);
            b2.setPaymentStatus(PaymentStatus.UNPAID);
            b2.setTransportRequired(false);
            b2.setBookedAt(Instant.now());
            b2.setUpdatedAt(Instant.now());
            bookingRepository.save(b2);
        }

        List<Room> rooms3 = roomRepository.findByAccommodationAccommodationIdOrderByPriceTzsAsc(accommodations.get(0).getAccommodationId());
        if (!rooms3.isEmpty()) {
            Booking b3 = new Booking();
            b3.setUser(user);
            b3.setAccommodation(accommodations.get(0));
            b3.setRoom(rooms3.get(0));
            b3.setCheckInDate(now.minusDays(5));
            b3.setCheckOutDate(now.minusDays(2));
            b3.setNumberOfAdults(1);
            b3.setNumberOfChildren(0);
            b3.setNumberOfRooms(1);
            b3.setPricePerRoomTzs(new BigDecimal("45000"));
            b3.setTotalAmountTzs(new BigDecimal("135000"));
            b3.setBookingStatus(BookingStatus.COMPLETED);
            b3.setPaymentStatus(PaymentStatus.PAID);
            b3.setTransportRequired(true);
            b3.setPickupLocation("Dar es Salaam City Centre");
            b3.setDriver(drivers.get(1));
            b3.setBookedAt(Instant.now());
            b3.setUpdatedAt(Instant.now());
            bookingRepository.save(b3);
        }
    }

    private record SeedAccommodation(String name, AccommodationType type, String desc,
                                     String region, String district, String ward, String street,
                                     String lat, String lng, String phone, String email, boolean verified,
                                     String photoUrl, String galleryPhotos, String amenities,
                                     String cancellationPolicy) {}
    private record SeedRoom(RoomType type, String name, int adults, int children,
                            BigDecimal price, int total, int available) {}
}
