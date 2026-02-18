# Tourism Hotel Booking System - Requirements Document

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [System Architecture](#2-system-architecture)
3. [Core Modules](#3-core-modules)
4. [Entity Relationship Design](#4-entity-relationship-design)
5. [Database Schema](#5-database-schema)
6. [API Specifications](#6-api-specifications)
7. [Authentication & Authorization](#7-authentication--authorization)
8. [Business Logic & Validation](#8-business-logic--validation)
9. [Error Handling](#9-error-handling)
10. [Testing Strategy](#10-testing-strategy)
11. [Deployment Configuration](#11-deployment-configuration)
12. [Future Microservices Strategy](#12-future-microservices-strategy)

---

## 1. Project Overview

### 1.1 Project Description
The Tourism Hotel Booking System is a comprehensive platform that enables guests to search hotels, check availability, create bookings, process payments, and receive notifications. Hotel managers can manage listings, rooms, pricing rules, and booking policies.

### 1.2 Course Context
**Course**: SWER313 Course Project  
**Architecture Evolution**: Single Spring Boot Monolith → Microservices → Cloud Deployment  
**Current Focus**: Step 1 - Modular Monolith Implementation

### 1.3 Key Stakeholders
- **Guests**: Browse hotels without registration, limited to 10 items per page
- **Users**: Registered guests who can book, review, and manage reservations
- **Hotel Managers**: Manage hotel listings, rooms, events, and bookings
- **Admins/Runners**: System administration, license approval, user support

### 1.4 Core Business Requirements

#### Functional Requirements (Step 1 Must-Haves)
1. **Hotel Catalog Management**
    - Hotels CRUD operations (admin/manager)
    - Room types CRUD with capacity, pricing, amenities
    - Browse/list hotels with filters and pagination
    - Hotel details with room types display

2. **Availability & Pricing Engine**
    - Real-time availability check by date range and guest count
    - Dynamic pricing rules (weekday/weekend, seasonal multipliers)
    - Prevent double-booking with pessimistic locking
    - Inventory management per room type

3. **Booking Management**
    - Create booking workflow (PENDING → CONFIRMED)
    - Cancellation with policy-based rules
    - Booking history for guests and managers
    - Multi-item bookings (rooms + events + trips)

4. **Payment Processing**
    - Mock payment integration with success/failure simulation
    - Multiple payment methods (Credit Card, Cash, Loyalty Points)
    - Refund processing based on cancellation policies
    - Payment transaction history

5. **Notification System**
    - Email notifications for booking confirmation/cancellation
    - Payment success/failure notifications
    - Event and trip reservation confirmations

#### Extended Features
6. **Event Management**
    - Hotel-hosted events (concerts, tours, workshops)
    - Event booking and cancellation
    - Event reviews and ratings

7. **Trip Management**
    - Guided trips with capacity and scheduling
    - Trip booking with group discounts
    - Difficulty levels and age restrictions

8. **Review System**
    - Hotel and event reviews with ratings
    - Review moderation and management
    - Aggregate rating calculations

9. **Loyalty Program**
    - Points earning on bookings
    - Points redemption for discounts
    - Tier-based benefits (Bronze, Silver, Gold, Platinum)

10. **Restaurant Integration**
    - Restaurant listings and reservations
    - Table management and availability
    - Menu integration

### 1.5 Technology Stack
- **Backend**: Java 17+ with Spring Boot 3.x
- **Build Tool**: Maven
- **Database**: PostgreSQL (primary choice for production scalability)
- **API Documentation**: OpenAPI 3.0 with Swagger UI
- **Testing**: JUnit 5, Spring Boot Test, Testcontainers
- **IDE**: IntelliJ IDEA (recommended)

---

## 2. System Architecture

### 2.1 Modular Monolith Design

The system is designed as a modular monolith with clear module boundaries that map directly to future microservices:


## System Architecture

![Architecture](Tourism Hotel Booking.png)


### 2.2 Module Boundaries

Each module follows a clean architecture pattern with distinct layers:

#### Module Structure Template
```
src/main/java/com/tourism/booking/
├── {module}/
│   ├── controller/     # REST endpoints
│   ├── service/        # Business logic
│   ├── repository/     # Data access
│   ├── entity/         # JPA entities
│   ├── dto/           # Data Transfer Objects
│   ├── mapper/        # Entity-DTO mapping
│   └── config/        # Module-specific configuration
```

#### Inter-Module Communication Rules
1. **Direct Method Calls**: Within monolith, modules communicate via service interfaces
2. **Event Publishing**: Use Spring Application Events for loose coupling
3. **Shared DTOs**: Common DTOs in shared package for cross-module communication
4. **Database Isolation**: Each module owns its tables (logical separation)

---

## 3. Core Modules

### 3.1 Authentication Module (`auth`)

**Responsibility**: User authentication, authorization, and session management

**Key Components**:
- JWT token generation and validation
- Role-based access control (RBAC)
- Password hashing and security
- User registration and login flows

**Entities**: [`User`](src/main/java/com/tourism/booking/auth/entity/User.java)

**APIs**:
- `POST /auth/login`
- `POST /auth/signup`
- `POST /auth/logout`
- `GET /auth/me`

### 3.2 Catalog Module (`catalog`)

**Responsibility**: Hotel, room type, and amenity management

**Key Components**:
- Hotel CRUD operations
- Room type management
- Amenity assignment
- Location management

**Entities**: [`Hotel`](src/main/java/com/tourism/booking/catalog/entity/Hotel.java), [`RoomType`](src/main/java/com/tourism/booking/catalog/entity/RoomType.java), [`Amenity`](src/main/java/com/tourism/booking/catalog/entity/Amenity.java), [`Location`](src/main/java/com/tourism/booking/catalog/entity/Location.java)

**APIs**:
- `GET /hotels`
- `POST /hotels`
- `GET /hotels/{id}`
- `POST /hotels/{id}/room-types`

### 3.3 Availability/Pricing Module (`availability`)

**Responsibility**: Room availability tracking and dynamic pricing

**Key Components**:
- Inventory management
- Pricing rule engine
- Availability checking
- Room locking mechanism

**Entities**: [`Inventory`](src/main/java/com/tourism/booking/availability/entity/Inventory.java), [`PricingRule`](src/main/java/com/tourism/booking/availability/entity/PricingRule.java)

**APIs**:
- `GET /availability/check`
- `POST /pricing/calculate`
- `POST /inventory/lock`

### 3.4 Booking Module (`booking`)

**Responsibility**: Booking lifecycle management

**Key Components**:
- Booking creation and management
- Cancellation policies
- Booking item management
- Status transitions

**Entities**: [`Booking`](src/main/java/com/tourism/booking/booking/entity/Booking.java), [`BookingItem`](src/main/java/com/tourism/booking/booking/entity/BookingItem.java)

**APIs**:
- `POST /bookings`
- `GET /bookings/{id}`
- `PATCH /bookings/{id}/cancel`

### 3.5 Payment Module (`payment`)

**Responsibility**: Payment processing and transaction management

**Key Components**:
- Payment intent creation
- Mock payment gateway integration
- Refund processing
- Transaction history

**Entities**: [`Payment`](src/main/java/com/tourism/booking/payment/entity/Payment.java)

**APIs**:
- `POST /payments`
- `POST /payments/{id}/refund`
- `GET /payments/history`

### 3.6 Notification Module (`notification`)

**Responsibility**: Email and notification delivery

**Key Components**:
- Email template management
- Notification queuing
- Delivery status tracking
- Retry mechanisms

**Entities**: [`Notification`](src/main/java/com/tourism/booking/notification/entity/Notification.java)

**APIs**:
- `POST /internal/notifications`
- `GET /me/notifications`

### 3.7 Review Module (`review`)

**Responsibility**: Review and rating management

**Key Components**:
- Review creation and moderation
- Rating aggregation
- Review validation rules

**Entities**: [`Review`](src/main/java/com/tourism/booking/review/entity/Review.java)

**APIs**:
- `POST /hotels/{id}/reviews`
- `GET /hotels/{id}/reviews`

### 3.8 Loyalty Module (`loyalty`)

**Responsibility**: Loyalty points and rewards management

**Key Components**:
- Points earning and redemption
- Tier management
- Transaction history

**Entities**: [`LoyaltyAccount`](src/main/java/com/tourism/booking/loyalty/entity/LoyaltyAccount.java), [`LoyaltyTransaction`](src/main/java/com/tourism/booking/loyalty/entity/LoyaltyTransaction.java)

**APIs**:
- `GET /me/loyalty`
- `POST /me/loyalty/redeem`

---

## 4. Entity Relationship Design

### 4.1 Core Entity Overview

The system consists of the following primary entities and their relationships:

**User Management Entities:**
- User (with roles: GUEST, USER, HOTEL_MANAGER, ADMIN)
- LoyaltyAccount
- LoyaltyTransaction

**Catalog Entities:**
- Location
- Place (base entity for Hotel, Restaurant, Trip, Event)
- Hotel
- RoomType
- Amenity
- HotelAmenity (junction table)

**Availability & Pricing Entities:**
- Inventory
- PricingRule
- RoomLock

**Booking Entities:**
- Booking
- BookingItem
- EventReservation
- TripBooking
- TableReservation

**Payment Entities:**
- Payment
- PaymentMethod
- Refund

**Content Entities:**
- Event
- Trip
- Restaurant
- Review

**System Entities:**
- Notification
- CancellationPolicy
- Wishlist

### 4.2 Entity Relationship Diagram

**Primary Relationships:**

1. **User → Hotel**: One-to-Many (Hotel.createdByUserId)
2. **Hotel → Location**: Many-to-One (Hotel.locationId)
3. **Hotel → RoomType**: One-to-Many
4. **Hotel → Amenity**: Many-to-Many (via HotelAmenity)
5. **RoomType → Inventory**: One-to-Many
6. **RoomType → PricingRule**: One-to-Many
7. **User → Booking**: One-to-Many
8. **Booking → BookingItem**: One-to-Many
9. **BookingItem → RoomType**: Many-to-One
10. **Booking → Payment**: One-to-Many
11. **User → Review**: One-to-Many
12. **Hotel → Review**: One-to-Many (via targetType + targetId)
13. **Event → Review**: One-to-Many (via targetType + targetId)
14. **User → LoyaltyAccount**: One-to-One
15. **LoyaltyAccount → LoyaltyTransaction**: One-to-Many
16. **Hotel → Event**: One-to-Many
17. **User → EventReservation**: One-to-Many
18. **User → TripBooking**: One-to-Many
19. **User → TableReservation**: One-to-Many
20. **Booking → Notification**: One-to-Many

---

## 5. Database Schema

### 5.1 User Management Tables

#### 5.1.1 `users` Table

**Purpose**: Stores all user accounts including guests, registered users, hotel managers, and admins.

**Columns:**
- `user_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `email` (VARCHAR(255), UNIQUE, NOT NULL)
- `username` (VARCHAR(100), UNIQUE, NOT NULL)
- `password_hash` (VARCHAR(255), NOT NULL) - BCrypt hashed password
- `first_name` (VARCHAR(100), NOT NULL)
- `last_name` (VARCHAR(100), NOT NULL)
- `birth_date` (DATE, NOT NULL)
- `gender` (ENUM('MALE', 'FEMALE', 'OTHER'), NOT NULL)
- `phone` (VARCHAR(20), NULLABLE)
- `passport_id` (VARCHAR(50), NULLABLE)
- `nationality` (VARCHAR(100), NULLABLE)
- `marital_status` (ENUM('SINGLE', 'MARRIED', 'DIVORCED', 'WIDOWED'), NULLABLE)
- `family_members_count` (INTEGER, DEFAULT 0)
- `has_kids` (BOOLEAN, DEFAULT FALSE)
- `role` (ENUM('GUEST', 'USER', 'HOTEL_MANAGER', 'ADMIN'), NOT NULL, DEFAULT 'USER')
- `status` (ENUM('ACTIVE', 'SUSPENDED'), NOT NULL, DEFAULT 'ACTIVE')
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`user_id`)
- UNIQUE INDEX (`email`)
- UNIQUE INDEX (`username`)
- INDEX (`role`)
- INDEX (`status`)

**Constraints:**
- Email must be valid format
- Username: 3-100 characters, alphanumeric and underscores only
- Password hash: minimum 60 characters (BCrypt standard)

#### 5.1.2 `loyalty_accounts` Table

**Purpose**: Stores loyalty program accounts for users.

**Columns:**
- `loyalty_account_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `user_id` (BIGINT, UNIQUE, NOT NULL, FOREIGN KEY → users.user_id)
- `points_balance` (INTEGER, NOT NULL, DEFAULT 0, CHECK >= 0)
- `tier` (ENUM('BRONZE', 'SILVER', 'GOLD', 'PLATINUM'), NOT NULL, DEFAULT 'BRONZE')
- `lifetime_points` (INTEGER, NOT NULL, DEFAULT 0, CHECK >= 0)
- `status` (ENUM('ACTIVE', 'SUSPENDED'), NOT NULL, DEFAULT 'ACTIVE')
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`loyalty_account_id`)
- UNIQUE INDEX (`user_id`)
- INDEX (`tier`)

**Business Rules:**
- One account per user (enforced by UNIQUE constraint)
- Points balance cannot go negative
- Tier calculated based on lifetime_points thresholds:
    - BRONZE: 0-999 points
    - SILVER: 1000-4999 points
    - GOLD: 5000-19999 points
    - PLATINUM: 20000+ points

#### 5.1.3 `loyalty_transactions` Table

**Purpose**: Audit log for all loyalty point transactions.

**Columns:**
- `transaction_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `type` (ENUM('EARN', 'REDEEM', 'ADJUST'), NOT NULL)
- `points` (INTEGER, NOT NULL) - Positive for EARN, negative for REDEEM/ADJUST
- `reason` (VARCHAR(100), NOT NULL) - e.g., 'BOOKING_CONFIRMED', 'ADMIN_ADJUST', 'PROMO'
- `related_type` (ENUM('BOOKING', 'PAYMENT', 'EVENT_RESERVATION', 'TRIP_BOOKING', 'ADMIN'), NULLABLE)
- `related_id` (BIGINT, NULLABLE) - ID of related entity
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`transaction_id`)
- INDEX (`user_id`)
- INDEX (`type`)
- INDEX (`related_type`, `related_id`)
- INDEX (`created_at`)

### 5.2 Catalog Tables

#### 5.2.1 `locations` Table

**Purpose**: Stores geographic location information for hotels, restaurants, events, and trips.

**Columns:**
- `location_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `country` (VARCHAR(100), NOT NULL)
- `city` (VARCHAR(100), NOT NULL)
- `address_line1` (VARCHAR(255), NOT NULL)
- `address_line2` (VARCHAR(255), NULLABLE)
- `postal_code` (VARCHAR(20), NULLABLE)
- `region` (VARCHAR(100), NULLABLE) - State/province
- `landmark` (VARCHAR(255), NULLABLE)
- `latitude` (DECIMAL(10, 8), NULLABLE) - For geolocation
- `longitude` (DECIMAL(11, 8), NULLABLE) - For geolocation
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`location_id`)
- INDEX (`country`, `city`)
- SPATIAL INDEX (`latitude`, `longitude`) - For proximity searches

#### 5.2.2 `places` Table

**Purpose**: Generic base entity for all place types (Hotel, Restaurant, Trip, Event).

**Columns:**
- `place_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `type` (ENUM('HOTEL', 'RESTAURANT', 'TRIP', 'EVENT'), NOT NULL)
- `name` (VARCHAR(255), NOT NULL)
- `description` (TEXT, NULLABLE)
- `phone` (VARCHAR(20), NULLABLE)
- `email` (VARCHAR(255), NULLABLE)
- `website_url` (VARCHAR(500), NULLABLE)
- `location_id` (BIGINT, NOT NULL, FOREIGN KEY → locations.location_id)
- `main_photo_url` (VARCHAR(500), NULLABLE)
- `avg_rating` (DECIMAL(3, 2), NULLABLE, CHECK >= 0 AND <= 5) - Cached value
- `reviews_count` (INTEGER, NOT NULL, DEFAULT 0)
- `status` (ENUM('DRAFT', 'PUBLISHED', 'SUSPENDED'), NOT NULL, DEFAULT 'DRAFT')
- `created_by_user_id` (BIGINT, NULLABLE, FOREIGN KEY → users.user_id)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`place_id`)
- INDEX (`type`, `status`)
- INDEX (`location_id`)
- INDEX (`avg_rating`)
- FULLTEXT INDEX (`name`, `description`) - For search

#### 5.2.3 `hotels` Table

**Purpose**: Hotel-specific information extending Place entity.

**Columns:**
- `hotel_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `place_id` (BIGINT, UNIQUE, NOT NULL, FOREIGN KEY → places.place_id)
- `stars` (INTEGER, NOT NULL, CHECK >= 1 AND <= 5)
- `license_number` (VARCHAR(100), UNIQUE, NULLABLE)
- `license_document_url` (VARCHAR(500), NULLABLE)
- `license_status` (ENUM('PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'EXPIRED'), NOT NULL, DEFAULT 'PENDING_APPROVAL')
- `license_rejection_reason` (TEXT, NULLABLE)
- `accepted_client_types` (JSON, NULLABLE) - Array: ['FAMILY', 'GIRLS_ONLY', 'BOYS_ACCEPTABLE']
- `accepted_payment_types` (JSON, NULLABLE) - Array: ['VISA', 'CASH', 'LOYALTY_POINTS']
- `contact_admin_url` (VARCHAR(500), NULLABLE) - Support page URL
- `created_by_user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`hotel_id`)
- UNIQUE INDEX (`place_id`)
- UNIQUE INDEX (`license_number`)
- INDEX (`license_status`)
- INDEX (`stars`)

**Business Rules:**
- Hotel must be linked to a Place entity
- License approval required before hotel becomes active
- Only ADMIN can approve/reject licenses

#### 5.2.4 `place_photos` Table

**Purpose**: Stores multiple photos for places (hotels, restaurants, events, trips).

**Columns:**
- `photo_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `place_id` (BIGINT, NOT NULL, FOREIGN KEY → places.place_id ON DELETE CASCADE)
- `photo_url` (VARCHAR(500), NOT NULL)
- `display_order` (INTEGER, NOT NULL, DEFAULT 0)
- `is_primary` (BOOLEAN, DEFAULT FALSE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`photo_id`)
- INDEX (`place_id`, `display_order`)
- INDEX (`is_primary`)

#### 5.2.5 `room_types` Table

**Purpose**: Defines room types available in hotels.

**Columns:**
- `room_type_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `hotel_id` (BIGINT, NOT NULL, FOREIGN KEY → hotels.hotel_id ON DELETE CASCADE)
- `name` (VARCHAR(100), NOT NULL) - e.g., 'Single', 'Double', 'Suite'
- `description` (TEXT, NULLABLE)
- `capacity` (INTEGER, NOT NULL, CHECK > 0) - Total capacity
- `base_price` (DECIMAL(10, 2), NOT NULL, CHECK >= 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD') - ISO 4217 code
- `max_adults` (INTEGER, NOT NULL, CHECK > 0)
- `max_children` (INTEGER, NOT NULL, DEFAULT 0, CHECK >= 0)
- `services` (JSON, NULLABLE) - Array of services per room: ['WiFi', 'TV', 'Minibar']
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`room_type_id`)
- INDEX (`hotel_id`)
- INDEX (`base_price`)

#### 5.2.6 `amenities` Table

**Purpose**: Master list of available amenities.

**Columns:**
- `amenity_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `name` (VARCHAR(100), UNIQUE, NOT NULL) - e.g., 'WiFi', 'Parking', 'Pool'
- `icon` (VARCHAR(100), NULLABLE) - Icon identifier or URL
- `description` (TEXT, NULLABLE)
- `category` (ENUM('BASIC', 'PREMIUM', 'LUXURY'), NOT NULL, DEFAULT 'BASIC')
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`amenity_id`)
- UNIQUE INDEX (`name`)

#### 5.2.7 `hotel_amenities` Table

**Purpose**: Junction table linking hotels to amenities.

**Columns:**
- `hotel_amenity_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `hotel_id` (BIGINT, NOT NULL, FOREIGN KEY → hotels.hotel_id ON DELETE CASCADE)
- `amenity_id` (BIGINT, NOT NULL, FOREIGN KEY → amenities.amenity_id ON DELETE CASCADE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`hotel_amenity_id`)
- UNIQUE INDEX (`hotel_id`, `amenity_id`) - Prevent duplicates

### 5.3 Availability & Pricing Tables

#### 5.3.1 `inventory` Table

**Purpose**: Tracks room availability per room type per date.

**Columns:**
- `inventory_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `room_type_id` (BIGINT, NOT NULL, FOREIGN KEY → room_types.room_type_id ON DELETE CASCADE)
- `date` (DATE, NOT NULL)
- `total_rooms` (INTEGER, NOT NULL, CHECK >= 0)
- `reserved_rooms` (INTEGER, NOT NULL, DEFAULT 0, CHECK >= 0)
- `available_rooms` (INTEGER, NOT NULL, GENERATED ALWAYS AS (total_rooms - reserved_rooms) STORED)
- `lock_expiration_time` (TIMESTAMP, NULLABLE) - For pessimistic locking
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`inventory_id`)
- UNIQUE INDEX (`room_type_id`, `date`) - One record per room type per date
- INDEX (`date`)
- INDEX (`available_rooms`)

**Business Rules:**
- `reserved_rooms` cannot exceed `total_rooms`
- `available_rooms` is computed automatically
- Lock expiration used for booking reservation holds

#### 5.3.2 `pricing_rules` Table

**Purpose**: Defines dynamic pricing rules for room types.

**Columns:**
- `pricing_rule_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `room_type_id` (BIGINT, NOT NULL, FOREIGN KEY → room_types.room_type_id ON DELETE CASCADE)
- `rule_type` (ENUM('WEEKEND', 'SEASONAL', 'HOLIDAY', 'DISCOUNT', 'DEMAND_BASED'), NOT NULL)
- `name` (VARCHAR(100), NULLABLE) - Human-readable rule name
- `start_date` (DATE, NOT NULL)
- `end_date` (DATE, NOT NULL)
- `modifier_type` (ENUM('PERCENTAGE', 'FIXED'), NOT NULL)
- `modifier_value` (DECIMAL(10, 2), NOT NULL) - Percentage (0-100) or fixed amount
- `priority` (INTEGER, NOT NULL, DEFAULT 0) - Higher priority rules apply first
- `is_active` (BOOLEAN, NOT NULL, DEFAULT TRUE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`pricing_rule_id`)
- INDEX (`room_type_id`, `start_date`, `end_date`)
- INDEX (`rule_type`, `is_active`)
- INDEX (`priority`)

**Business Rules:**
- Rules with higher priority are evaluated first
- Multiple rules can apply, calculated sequentially
- Percentage modifiers: positive = increase, negative = decrease
- Fixed modifiers: positive = add, negative = subtract

#### 5.3.3 `room_locks` Table

**Purpose**: Temporary locks on rooms during booking process.

**Columns:**
- `lock_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `room_type_id` (BIGINT, NOT NULL, FOREIGN KEY → room_types.room_type_id)
- `start_date` (DATE, NOT NULL)
- `end_date` (DATE, NOT NULL)
- `quantity` (INTEGER, NOT NULL, CHECK > 0)
- `user_id` (BIGINT, NULLABLE, FOREIGN KEY → users.user_id)
- `booking_id` (BIGINT, NULLABLE, FOREIGN KEY → bookings.booking_id)
- `expires_at` (TIMESTAMP, NOT NULL)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`lock_id`)
- INDEX (`room_type_id`, `start_date`, `end_date`)
- INDEX (`expires_at`) - For cleanup of expired locks
- INDEX (`booking_id`)

**Business Rules:**
- Locks expire after 15 minutes (configurable)
- Automatic cleanup of expired locks
- Locks prevent double-booking during checkout

### 5.4 Booking Tables

#### 5.4.1 `bookings` Table

**Purpose**: Main booking entity for hotel room reservations.

**Columns:**
- `booking_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `booking_code` (VARCHAR(20), UNIQUE, NOT NULL) - Human-readable code: 'HTL-2026-001234'
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `hotel_id` (BIGINT, NOT NULL, FOREIGN KEY → hotels.hotel_id)
- `status` (ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'CHECKED_IN', 'CHECKED_OUT', 'NO_SHOW'), NOT NULL, DEFAULT 'PENDING')
- `total_amount` (DECIMAL(10, 2), NOT NULL, CHECK >= 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD')
- `check_in_date` (DATE, NOT NULL)
- `check_out_date` (DATE, NOT NULL)
- `number_of_guests` (INTEGER, NOT NULL, CHECK > 0)
- `number_of_adults` (INTEGER, NOT NULL, CHECK > 0)
- `number_of_children` (INTEGER, NOT NULL, DEFAULT 0, CHECK >= 0)
- `special_requests` (TEXT, NULLABLE)
- `cancellation_policy_id` (BIGINT, NULLABLE, FOREIGN KEY → cancellation_policies.cancellation_policy_id)
- `cancelled_at` (TIMESTAMP, NULLABLE)
- `cancellation_reason` (TEXT, NULLABLE)
- `refund_amount` (DECIMAL(10, 2), NULLABLE, DEFAULT 0)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`booking_id`)
- UNIQUE INDEX (`booking_code`)
- INDEX (`user_id`)
- INDEX (`hotel_id`)
- INDEX (`status`)
- INDEX (`check_in_date`, `check_out_date`)
- INDEX (`created_at`)

**Business Rules:**
- Booking code format: 'HTL-{YEAR}-{SEQUENTIAL}'
- Check-out date must be after check-in date
- Status transitions: PENDING → CONFIRMED → CHECKED_IN → CHECKED_OUT
- Cancellation only allowed before check-in

#### 5.4.2 `booking_items` Table

**Purpose**: Individual room reservations within a booking.

**Columns:**
- `booking_item_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `booking_id` (BIGINT, NOT NULL, FOREIGN KEY → bookings.booking_id ON DELETE CASCADE)
- `room_type_id` (BIGINT, NOT NULL, FOREIGN KEY → room_types.room_type_id)
- `check_in_date` (DATE, NOT NULL)
- `check_out_date` (DATE, NOT NULL)
- `quantity` (INTEGER, NOT NULL, CHECK > 0) - Number of rooms
- `price_per_night` (DECIMAL(10, 2), NOT NULL, CHECK >= 0)
- `total_price` (DECIMAL(10, 2), NOT NULL, CHECK >= 0) - quantity × price_per_night × nights
- `status` (ENUM('PENDING', 'CONFIRMED', 'CANCELLED'), NOT NULL, DEFAULT 'PENDING')
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`booking_item_id`)
- INDEX (`booking_id`)
- INDEX (`room_type_id`)
- INDEX (`check_in_date`, `check_out_date`)

**Business Rules:**
- Total price = quantity × price_per_night × number_of_nights
- Status must match or be more restrictive than parent booking status

#### 5.4.3 `cancellation_policies` Table

**Purpose**: Defines cancellation rules and refund percentages.

**Columns:**
- `cancellation_policy_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `hotel_id` (BIGINT, NULLABLE, FOREIGN KEY → hotels.hotel_id) - NULL = default policy
- `name` (VARCHAR(100), NOT NULL) - e.g., 'Flexible', 'Moderate', 'Strict'
- `description` (TEXT, NULLABLE)
- `days_before_checkin` (INTEGER, NOT NULL) - Days before check-in
- `refund_percentage` (DECIMAL(5, 2), NOT NULL, CHECK >= 0 AND <= 100)
- `is_default` (BOOLEAN, NOT NULL, DEFAULT FALSE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`cancellation_policy_id`)
- INDEX (`hotel_id`)
- INDEX (`days_before_checkin`)

**Business Rules:**
- Policies evaluated in order: most days before check-in first
- Example: 7+ days = 90% refund, 3-7 days = 50%, <3 days = 10%

### 5.5 Event & Trip Tables

#### 5.5.1 `events` Table

**Purpose**: Hotel-hosted events (concerts, tours, workshops, restaurant discounts).

**Columns:**
- `event_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `place_id` (BIGINT, NULLABLE, FOREIGN KEY → places.place_id) - If event is a Place
- `hotel_id` (BIGINT, NOT NULL, FOREIGN KEY → hotels.hotel_id)
- `created_by_user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `title` (VARCHAR(255), NOT NULL)
- `description` (TEXT, NULLABLE)
- `category` (ENUM('CONCERT', 'TOUR', 'WORKSHOP', 'KIDS', 'FOOD', 'CULTURE', 'RESTAURANT_DISCOUNT', 'OTHER'), NOT NULL)
- `language` (ENUM('AR', 'EN', 'BOTH'), NOT NULL, DEFAULT 'BOTH')
- `tags` (JSON, NULLABLE) - Array: ['family', 'outdoor', 'music']
- `start_date_time` (TIMESTAMP, NOT NULL)
- `end_date_time` (TIMESTAMP, NOT NULL)
- `timezone` (VARCHAR(50), NOT NULL, DEFAULT 'UTC')
- `location_type` (ENUM('HOTEL', 'OUTSIDE'), NOT NULL, DEFAULT 'HOTEL')
- `address` (VARCHAR(255), NULLABLE) - If location_type = OUTSIDE
- `city` (VARCHAR(100), NULLABLE)
- `latitude` (DECIMAL(10, 8), NULLABLE)
- `longitude` (DECIMAL(11, 8), NULLABLE)
- `price` (DECIMAL(10, 2), NOT NULL, DEFAULT 0, CHECK >= 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD')
- `capacity_total` (INTEGER, NOT NULL, CHECK > 0)
- `capacity_available` (INTEGER, NOT NULL) - Calculated from reservations
- `min_participants` (INTEGER, NULLABLE, DEFAULT 1)
- `max_per_user` (INTEGER, NULLABLE) - Maximum tickets per user
- `booking_cutoff_minutes` (INTEGER, NULLABLE, DEFAULT 60) - Close reservations X minutes before start
- `banner_image_url` (VARCHAR(500), NULLABLE)
- `status` (ENUM('DRAFT', 'PUBLISHED', 'CANCELLED', 'ENDED'), NOT NULL, DEFAULT 'DRAFT')
- `is_featured` (BOOLEAN, NOT NULL, DEFAULT FALSE)
- `requires_approval` (BOOLEAN, NOT NULL, DEFAULT FALSE) - Manager must approve reservations
- `cancellation_policy` (TEXT, NULLABLE) - e.g., 'Free until 24 hours before'
- `refund_percent` (DECIMAL(5, 2), NULLABLE, CHECK >= 0 AND <= 100)
- `avg_rating` (DECIMAL(3, 2), NULLABLE, CHECK >= 0 AND <= 5)
- `reviews_count` (INTEGER, NOT NULL, DEFAULT 0)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`event_id`)
- INDEX (`hotel_id`)
- INDEX (`category`)
- INDEX (`status`)
- INDEX (`start_date_time`, `end_date_time`)
- INDEX (`is_featured`)
- FULLTEXT INDEX (`title`, `description`)

**Business Rules:**
- End date must be after start date
- Capacity available = capacity_total - confirmed_reservations
- Events with category 'RESTAURANT_DISCOUNT' link to restaurant discounts

#### 5.5.2 `event_reservations` Table

**Purpose**: User reservations for events.

**Columns:**
- `reservation_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `reservation_code` (VARCHAR(20), UNIQUE, NOT NULL) - 'EVT-2026-001234'
- `event_id` (BIGINT, NOT NULL, FOREIGN KEY → events.event_id)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `participants_count` (INTEGER, NOT NULL, CHECK > 0)
- `total_amount` (DECIMAL(10, 2), NOT NULL, CHECK >= 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD')
- `status` (ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'ATTENDED', 'NO_SHOW'), NOT NULL, DEFAULT 'PENDING')
- `notes` (TEXT, NULLABLE)
- `contact_phone` (VARCHAR(20), NULLABLE)
- `cancelled_at` (TIMESTAMP, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`reservation_id`)
- UNIQUE INDEX (`reservation_code`)
- INDEX (`event_id`)
- INDEX (`user_id`)
- INDEX (`status`)

**Business Rules:**
- Participants count cannot exceed event max_per_user
- Status PENDING if requires_approval = true
- Auto-confirm if requires_approval = false and payment succeeds

#### 5.5.3 `trips` Table

**Purpose**: Guided trips and tours.

**Columns:**
- `trip_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `place_id` (BIGINT, NOT NULL, FOREIGN KEY → places.place_id)
- `hotel_id` (BIGINT, NULLABLE, FOREIGN KEY → hotels.hotel_id) - If organized by hotel
- `provider_type` (ENUM('HOTEL', 'AGENCY', 'PLATFORM'), NOT NULL)
- `provider_id` (BIGINT, NULLABLE) - Manager/agency ID
- `name` (VARCHAR(255), NOT NULL) - Inherited from Place or custom
- `description` (TEXT, NULLABLE)
- `start_date_time` (TIMESTAMP, NOT NULL)
- `end_date_time` (TIMESTAMP, NOT NULL)
- `timezone` (VARCHAR(50), NOT NULL, DEFAULT 'UTC')
- `duration_minutes` (INTEGER, NULLABLE) - Alternative to end_date_time
- `duration_days` (INTEGER, NULLABLE) - For multi-day trips
- `price` (DECIMAL(10, 2), NOT NULL, CHECK >= 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD')
- `capacity_total` (INTEGER, NOT NULL, CHECK > 0)
- `max_per_user` (INTEGER, NULLABLE) - Maximum participants per booking
- `booking_deadline` (TIMESTAMP, NULLABLE) - Last date to book
- `status` (ENUM('DRAFT', 'PUBLISHED', 'CANCELLED', 'FINISHED'), NOT NULL, DEFAULT 'DRAFT')
- `itinerary` (TEXT, NULLABLE) - Trip schedule details
- `meeting_point` (VARCHAR(255), NULLABLE)
- `includes` (TEXT, NULLABLE) - 'transport, guide, lunch...'
- `excludes` (TEXT, NULLABLE)
- `difficulty_level` (ENUM('EASY', 'MEDIUM', 'HARD'), NULLABLE)
- `min_age` (INTEGER, NULLABLE)
- `required_equipment` (JSON, NULLABLE) - Array of equipment needed
- `insurance_required` (BOOLEAN, DEFAULT FALSE)
- `weather_dependency` (BOOLEAN, DEFAULT FALSE)
- `is_featured` (BOOLEAN, DEFAULT FALSE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`trip_id`)
- INDEX (`place_id`)
- INDEX (`hotel_id`)
- INDEX (`start_date_time`)
- INDEX (`status`)

#### 5.5.4 `trip_bookings` Table

**Purpose**: User bookings for trips.

**Columns:**
- `trip_booking_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `booking_code` (VARCHAR(20), UNIQUE, NOT NULL) - 'TRP-2026-001234'
- `trip_id` (BIGINT, NOT NULL, FOREIGN KEY → trips.trip_id)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `participants_count` (INTEGER, NOT NULL, CHECK > 0)
- `total_amount` (DECIMAL(10, 2), NOT NULL, CHECK >= 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD')
- `discount_percentage` (DECIMAL(5, 2), NULLABLE, DEFAULT 0) - Group discount if >= 10 participants
- `status` (ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'NO_SHOW'), NOT NULL, DEFAULT 'PENDING')
- `special_requests` (TEXT, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`trip_booking_id`)
- UNIQUE INDEX (`booking_code`)
- INDEX (`trip_id`)
- INDEX (`user_id`)
- INDEX (`status`)

**Business Rules:**
- Group discount: 5% if participants_count >= 10
- Participants count cannot exceed trip capacity

#### 5.5.5 `trip_waitlist` Table

**Purpose**: Waitlist for full trips.

**Columns:**
- `waitlist_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `trip_id` (BIGINT, NOT NULL, FOREIGN KEY → trips.trip_id)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `participants_count` (INTEGER, NOT NULL, CHECK > 0)
- `status` (ENUM('ACTIVE', 'CONFIRMED', 'CANCELLED'), NOT NULL, DEFAULT 'ACTIVE')
- `notified_at` (TIMESTAMP, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`waitlist_id`)
- UNIQUE INDEX (`trip_id`, `user_id`) - One waitlist entry per user per trip
- INDEX (`status`)

**Business Rules:**
- Auto-confirm when spot becomes available
- Notify user when confirmed

### 5.6 Restaurant Tables

#### 5.6.1 `restaurants` Table

**Purpose**: Restaurant information.

**Columns:**
- `restaurant_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `place_id` (BIGINT, NOT NULL, FOREIGN KEY → places.place_id)
- `hotel_id` (BIGINT, NULLABLE, FOREIGN KEY → hotels.hotel_id) - If restaurant belongs to hotel
- `cuisine_type` (VARCHAR(100), NULLABLE) - e.g., 'Italian', 'Mediterranean'
- `price_range` (ENUM('BUDGET', 'MODERATE', 'EXPENSIVE', 'LUXURY'), NULLABLE)
- `opening_hours` (JSON, NULLABLE) - Weekly schedule
- `menu_url` (VARCHAR(500), NULLABLE)
- `avg_rating` (DECIMAL(3, 2), NULLABLE, CHECK >= 0 AND <= 5)
- `reviews_count` (INTEGER, NOT NULL, DEFAULT 0)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`restaurant_id`)
- UNIQUE INDEX (`place_id`)
- INDEX (`hotel_id`)
- INDEX (`cuisine_type`)

#### 5.6.2 `table_reservations` Table

**Purpose**: Restaurant table reservations.

**Columns:**
- `reservation_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `reservation_code` (VARCHAR(20), UNIQUE, NOT NULL) - 'RST-2026-001234'
- `restaurant_id` (BIGINT, NOT NULL, FOREIGN KEY → restaurants.restaurant_id)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `booking_id` (BIGINT, NULLABLE, FOREIGN KEY → bookings.booking_id) - If linked to hotel booking
- `guest_count` (INTEGER, NOT NULL, CHECK > 0)
- `reservation_date_time` (TIMESTAMP, NOT NULL) - Millisecond precision
- `duration_minutes` (INTEGER, NOT NULL, DEFAULT 120) - Max 2 hours default
- `special_occasion` (VARCHAR(100), NULLABLE) - e.g., 'Birthday', 'Anniversary'
- `table_id` (BIGINT, NULLABLE) - Assigned table (if table management system exists)
- `table_type` (ENUM('STANDARD', 'PREMIUM', 'OUTDOOR'), NULLABLE)
- `pre_order_items` (JSON, NULLABLE) - Array of menu item IDs
- `status` (ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'NO_SHOW'), NOT NULL, DEFAULT 'PENDING')
- `cancelled_at` (TIMESTAMP, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`reservation_id`)
- UNIQUE INDEX (`reservation_code`)
- INDEX (`restaurant_id`, `reservation_date_time`)
- INDEX (`user_id`)
- INDEX (`booking_id`)
- INDEX (`status`)

**Business Rules:**
- Automatic smallest available table selection
- Premium table assignment for special occasions
- Max reservation duration: 2 hours (configurable)
- Millisecond precision for time slot management

### 5.7 Payment Tables

#### 5.7.1 `payments` Table

**Purpose**: Payment transactions for bookings, events, trips, and restaurant reservations.

**Columns:**
- `payment_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `payment_code` (VARCHAR(20), UNIQUE, NOT NULL) - 'PAY-2026-001234'
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `related_type` (ENUM('BOOKING', 'EVENT_RESERVATION', 'TRIP_BOOKING', 'TABLE_RESERVATION'), NOT NULL)
- `related_id` (BIGINT, NOT NULL) - ID of related entity
- `amount` (DECIMAL(10, 2), NOT NULL, CHECK > 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD')
- `payment_method` (ENUM('CREDIT_CARD', 'DEBIT_CARD', 'CASH', 'LOYALTY_POINTS', 'ONLINE_WALLET', 'APPLE_PAY', 'SPLIT'), NOT NULL)
- `payment_status` (ENUM('PENDING', 'PROCESSING', 'SUCCEEDED', 'FAILED', 'REFUNDED', 'PARTIALLY_REFUNDED'), NOT NULL, DEFAULT 'PENDING')
- `payment_intent_id` (VARCHAR(100), NULLABLE) - External payment gateway ID
- `transaction_id` (VARCHAR(100), NULLABLE) - External transaction ID
- `split_between_users` (JSON, NULLABLE) - Array of {userId, amount} for split payments
- `fraud_detection_flag` (BOOLEAN, DEFAULT FALSE)
- `processed_at` (TIMESTAMP, NULLABLE)
- `failed_at` (TIMESTAMP, NULLABLE)
- `failure_reason` (TEXT, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`payment_id`)
- UNIQUE INDEX (`payment_code`)
- INDEX (`user_id`)
- INDEX (`related_type`, `related_id`)
- INDEX (`payment_status`)
- INDEX (`payment_method`)

**Business Rules:**
- Payment must succeed before booking/reservation is confirmed
- Split payments: sum of amounts must equal total amount
- Fraud detection flag triggers manual review

#### 5.7.2 `refunds` Table

**Purpose**: Tracks refund transactions.

**Columns:**
- `refund_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `payment_id` (BIGINT, NOT NULL, FOREIGN KEY → payments.payment_id)
- `refund_code` (VARCHAR(20), UNIQUE, NOT NULL) - 'REF-2026-001234'
- `amount` (DECIMAL(10, 2), NOT NULL, CHECK > 0)
- `currency` (VARCHAR(3), NOT NULL, DEFAULT 'USD')
- `refund_percentage` (DECIMAL(5, 2), NOT NULL, CHECK >= 0 AND <= 100)
- `reason` (TEXT, NULLABLE) - Cancellation reason
- `status` (ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'), NOT NULL, DEFAULT 'PENDING')
- `processed_at` (TIMESTAMP, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`refund_id`)
- UNIQUE INDEX (`refund_code`)
- INDEX (`payment_id`)
- INDEX (`status`)

**Business Rules:**
- Refund amount cannot exceed original payment amount
- Refund percentage based on cancellation policy

### 5.8 Review Tables

#### 5.8.1 `reviews` Table

**Purpose**: User reviews for hotels, events, trips, and restaurants.

**Columns:**
- `review_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `reviewer_user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `target_type` (ENUM('HOTEL', 'EVENT', 'TRIP', 'RESTAURANT'), NOT NULL)
- `target_id` (BIGINT, NOT NULL) - ID of hotel/event/trip/restaurant
- `rating` (INTEGER, NOT NULL, CHECK >= 1 AND <= 5)
- `comment` (TEXT, NULLABLE)
- `photos` (JSON, NULLABLE) - Array of photo URLs
- `visit_date` (DATE, NULLABLE) - Date of stay/visit
- `event_date` (DATE, NULLABLE) - For event reviews
- `status` (ENUM('PUBLISHED', 'HIDDEN', 'REPORTED'), NOT NULL, DEFAULT 'PUBLISHED')
- `reply_from_manager` (TEXT, NULLABLE)
- `reply_at` (TIMESTAMP, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`review_id`)
- UNIQUE INDEX (`reviewer_user_id`, `target_type`, `target_id`) - One review per user per target
- INDEX (`target_type`, `target_id`)
- INDEX (`rating`)
- INDEX (`status`)
- FULLTEXT INDEX (`comment`)

**Business Rules:**
- Hotel review: Only if user had CONFIRMED booking and checkout date passed
- Event review: Only if user had CONFIRMED reservation and event ended
- One review per user per target (enforced by UNIQUE constraint)

#### 5.8.2 `review_reports` Table

**Purpose**: User reports of inappropriate reviews.

**Columns:**
- `report_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `review_id` (BIGINT, NOT NULL, FOREIGN KEY → reviews.review_id)
- `reporter_user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `reason` (ENUM('SPAM', 'INAPPROPRIATE', 'FAKE', 'OTHER'), NOT NULL)
- `description` (TEXT, NULLABLE)
- `status` (ENUM('PENDING', 'REVIEWED', 'RESOLVED', 'DISMISSED'), NOT NULL, DEFAULT 'PENDING')
- `reviewed_by_admin_id` (BIGINT, NULLABLE, FOREIGN KEY → users.user_id)
- `reviewed_at` (TIMESTAMP, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`report_id`)
- INDEX (`review_id`)
- INDEX (`status`)

### 5.9 Notification Tables

#### 5.9.1 `notifications` Table

**Purpose**: System notifications sent to users.

**Columns:**
- `notification_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `recipient_user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `recipient_email` (VARCHAR(255), NOT NULL) - Snapshot in case email changes
- `channel` (ENUM('EMAIL', 'SMS', 'PUSH'), NOT NULL, DEFAULT 'EMAIL')
- `type` (ENUM('BOOKING_CONFIRMED', 'BOOKING_CANCELLED', 'PAYMENT_SUCCEEDED', 'PAYMENT_FAILED', 'EVENT_RESERVED', 'EVENT_CANCELLED', 'TRIP_CONFIRMED', 'TRIP_CANCELLED', 'REVIEW_PUBLISHED', 'LOYALTY_POINTS_EARNED'), NOT NULL)
- `title` (VARCHAR(255), NOT NULL) - Email subject
- `message` (TEXT, NOT NULL) - Email body/template output
- `status` (ENUM('PENDING', 'SENT', 'FAILED'), NOT NULL, DEFAULT 'PENDING')
- `related_type` (ENUM('BOOKING', 'PAYMENT', 'EVENT_RESERVATION', 'TRIP_BOOKING', 'REVIEW', 'LOYALTY'), NULLABLE)
- `related_id` (BIGINT, NULLABLE) - ID of related entity
- `error_message` (TEXT, NULLABLE)
- `retry_count` (INTEGER, NOT NULL, DEFAULT 0)
- `scheduled_at` (TIMESTAMP, NULLABLE) - For delayed sending
- `sent_at` (TIMESTAMP, NULLABLE)
- `is_read` (BOOLEAN, NOT NULL, DEFAULT FALSE)
- `read_at` (TIMESTAMP, NULLABLE)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`notification_id`)
- INDEX (`recipient_user_id`, `status`)
- INDEX (`type`)
- INDEX (`is_read`)
- INDEX (`scheduled_at`) - For scheduled notifications

**Business Rules:**
- Max retry count: 3 (configurable)
- Auto-retry failed notifications with exponential backoff

### 5.10 Additional Tables

#### 5.10.1 `wishlists` Table

**Purpose**: User wishlists for hotels, events, and trips.

**Columns:**
- `wishlist_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `item_type` (ENUM('HOTEL', 'EVENT', 'TRIP'), NOT NULL)
- `item_id` (BIGINT, NOT NULL)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`wishlist_id`)
- UNIQUE INDEX (`user_id`, `item_type`, `item_id`) - Prevent duplicates

#### 5.10.2 `user_preferences` Table

**Purpose**: User preferences for personalized experience.

**Columns:**
- `preference_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `preference_key` (VARCHAR(100), NOT NULL) - e.g., 'language', 'currency', 'notifications_enabled'
- `preference_value` (TEXT, NULLABLE) - JSON or string value
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`preference_id`)
- UNIQUE INDEX (`user_id`, `preference_key`)

#### 5.10.3 `discounts` Table

**Purpose**: Discount codes and promotions.

**Columns:**
- `discount_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `code` (VARCHAR(50), UNIQUE, NOT NULL) - Promo code
- `name` (VARCHAR(100), NOT NULL)
- `description` (TEXT, NULLABLE)
- `discount_type` (ENUM('PERCENTAGE', 'FIXED'), NOT NULL)
- `discount_value` (DECIMAL(10, 2), NOT NULL, CHECK > 0)
- `applicable_to` (ENUM('BOOKING', 'EVENT', 'TRIP', 'RESTAURANT', 'ALL'), NOT NULL)
- `min_purchase_amount` (DECIMAL(10, 2), NULLABLE)
- `max_discount_amount` (DECIMAL(10, 2), NULLABLE) - Cap for percentage discounts
- `start_date` (DATE, NOT NULL)
- `end_date` (DATE, NOT NULL)
- `usage_limit` (INTEGER, NULLABLE) - Total uses allowed
- `usage_count` (INTEGER, NOT NULL, DEFAULT 0)
- `user_limit` (INTEGER, NULLABLE) - Uses per user
- `is_active` (BOOLEAN, NOT NULL, DEFAULT TRUE)
- `created_by_admin_id` (BIGINT, NULLABLE, FOREIGN KEY → users.user_id)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`discount_id`)
- UNIQUE INDEX (`code`)
- INDEX (`is_active`, `start_date`, `end_date`)

#### 5.10.4 `discount_usage` Table

**Purpose**: Tracks discount code usage.

**Columns:**
- `usage_id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- `discount_id` (BIGINT, NOT NULL, FOREIGN KEY → discounts.discount_id)
- `user_id` (BIGINT, NOT NULL, FOREIGN KEY → users.user_id)
- `related_type` (ENUM('BOOKING', 'EVENT_RESERVATION', 'TRIP_BOOKING', 'TABLE_RESERVATION'), NOT NULL)
- `related_id` (BIGINT, NOT NULL)
- `discount_amount` (DECIMAL(10, 2), NOT NULL)
- `created_at` (TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP)

**Indexes:**
- PRIMARY KEY (`usage_id`)
- INDEX (`discount_id`, `user_id`)
- INDEX (`related_type`, `related_id`)

---

## 6. API Specifications

### 6.1 Authentication APIs

#### 6.1.1 Login
- **Endpoint**: `POST /auth/login`
- **Authentication**: None (public)
- **Request Body**:
    - `emailOrUsername` (String, required): Email or username
    - `password` (String, required): Plain text password
- **Response 200 OK**:
    - `token` (String): JWT token
    - `user` (Object):
        - `id` (Long)
        - `username` (String)
        - `email` (String)
        - `role` (Enum: GUEST, USER, HOTEL_MANAGER, ADMIN)
- **Error Responses**:
    - `401 Unauthorized`: Invalid credentials
    - `400 Bad Request`: Missing required fields

#### 6.1.2 Sign Up
- **Endpoint**: `POST /auth/signup`
- **Authentication**: None (public)
- **Request Body**:
    - `email` (String, required, unique)
    - `username` (String, required, unique, 3-100 chars)
    - `password` (String, required, min 8 chars)
    - `firstName` (String, required)
    - `lastName` (String, required)
    - `birthDate` (Date, required, format: YYYY-MM-DD)
    - `gender` (Enum: MALE, FEMALE, OTHER, required)
    - `phone` (String, optional)
    - `passportId` (String, optional)
    - `nationality` (String, optional)
    - `familyInfo` (Object, optional):
        - `maritalStatus` (Enum: SINGLE, MARRIED, DIVORCED, WIDOWED)
        - `familyMembersCount` (Integer)
        - `hasKids` (Boolean)
- **Response 201 Created**:
    - Same as login response
- **Error Responses**:
    - `409 Conflict`: Email or username already exists
    - `400 Bad Request`: Validation errors

#### 6.1.3 Get Current User
- **Endpoint**: `GET /auth/me`
- **Authentication**: Required (JWT token)
- **Response 200 OK**:
    - Full user profile object

### 6.2 Hotel Catalog APIs

#### 6.2.1 List Hotels
- **Endpoint**: `GET /hotels`
- **Authentication**: Optional (public for guests, authenticated for users)
- **Query Parameters**:
    - `page` (Integer, default: 0)
    - `size` (Integer, default: 10, max: 100)
    - `city` (String, optional)
    - `stars` (Integer, optional, 1-5)
    - `minRating` (Decimal, optional, 0-5)
    - `q` (String, optional): Search query
    - `sort` (Enum: newest, rating_desc, price_asc, optional)
- **Response 200 OK**:
    - `content` (Array): Hotel objects
    - `page` (Integer)
    - `size` (Integer)
    - `totalElements` (Long)
    - `totalPages` (Integer)

#### 6.2.2 Get Hotel Details
- **Endpoint**: `GET /hotels/{hotelId}`
- **Authentication**: Optional
- **Response 200 OK**:
    - Full hotel object with room types, amenities, location, photos, reviews summary

#### 6.2.3 Create Hotel (Manager)
- **Endpoint**: `POST /hotels`
- **Authentication**: Required (HOTEL_MANAGER or ADMIN)
- **Request Body**:
    - `name` (String, required)
    - `description` (String, optional)
    - `stars` (Integer, required, 1-5)
    - `photos` (Array of Strings, optional): Photo URLs
    - `licenseNumber` (String, required)
    - `licenseDocumentUrl` (String, optional)
    - `location` (Object, required):
        - `country` (String)
        - `city` (String)
        - `addressLine1` (String)
        - `latitude` (Decimal, optional)
        - `longitude` (Decimal, optional)
    - `acceptedClientTypes` (Array, optional): ['FAMILY', 'GIRLS_ONLY', 'BOYS_ACCEPTABLE']
    - `acceptedPaymentTypes` (Array, optional): ['VISA', 'CASH', 'LOYALTY_POINTS']
- **Response 201 Created**:
    - Hotel object with `status: PENDING_APPROVAL`
- **Error Responses**:
    - `403 Forbidden`: Not authorized
    - `400 Bad Request`: Validation errors

#### 6.2.4 Approve/Reject Hotel (Admin)
- **Endpoint**: `PATCH /admin/hotels/{hotelId}/approve` or `/reject`
- **Authentication**: Required (ADMIN only)
- **Request Body** (for reject):
    - `reason` (String, required)
- **Response 200 OK**: Updated hotel object

### 6.3 Room Type APIs

#### 6.3.1 List Room Types
- **Endpoint**: `GET /hotels/{hotelId}/room-types`
- **Authentication**: Optional
- **Response 200 OK**: Array of room type objects

#### 6.3.2 Create Room Type (Manager)
- **Endpoint**: `POST /hotels/{hotelId}/room-types`
- **Authentication**: Required (HOTEL_MANAGER or ADMIN)
- **Request Body**:
    - `name` (String, required)
    - `description` (String, optional)
    - `capacity` (Integer, required, > 0)
    - `basePrice` (Decimal, required, >= 0)
    - `currency` (String, default: 'USD')
    - `maxAdults` (Integer, required, > 0)
    - `maxChildren` (Integer, default: 0)
    - `services` (Array of Strings, optional): ['WiFi', 'TV', 'Minibar']
- **Response 201 Created**: Room type object

### 6.4 Availability & Pricing APIs

#### 6.4.1 Check Availability
- **Endpoint**: `GET /availability/check`
- **Authentication**: Optional
- **Query Parameters**:
    - `roomTypeId` (Long, required)
    - `startDate` (Date, required, format: YYYY-MM-DD)
    - `endDate` (Date, required)
    - `quantity` (Integer, default: 1)
- **Response 200 OK**:
    - `available` (Boolean)
    - `availableRooms` (Integer)
    - `availabilityPerDay` (Array): Daily availability breakdown

#### 6.4.2 Calculate Price
- **Endpoint**: `POST /pricing/calculate`
- **Authentication**: Optional
- **Request Body**:
    - `roomTypeId` (Long, required)
    - `checkInDate` (Date, required)
    - `checkOutDate` (Date, required)
    - `promoCode` (String, optional)
- **Response 200 OK**:
    - `basePrice` (Decimal)
    - `appliedRules` (Array): Pricing rules applied
    - `discountAmount` (Decimal)
    - `finalPrice` (Decimal)
    - `currency` (String)

#### 6.4.3 Lock Rooms
- **Endpoint**: `POST /inventory/lock`
- **Authentication**: Required (USER)
- **Request Body**:
    - `roomTypeId` (Long, required)
    - `startDate` (Date, required)
    - `endDate` (Date, required)
    - `quantity` (Integer, required)
- **Response 200 OK**:
    - `lockId` (Long)
    - `expiresAt` (Timestamp)

### 6.5 Booking APIs

#### 6.5.1 Create Booking
- **Endpoint**: `POST /bookings`
- **Authentication**: Required (USER)
- **Request Body**:
    - `hotelId` (Long, required)
    - `roomTypeId` (Long, required)
    - `checkInDate` (Date, required)
    - `checkOutDate` (Date, required)
    - `numberOfAdults` (Integer, required)
    - `numberOfChildren` (Integer, default: 0)
    - `specialRequests` (String, optional)
    - `tripIds` (Array of Longs, optional)
    - `restaurantReservationIds` (Array of Longs, optional)
- **Response 201 Created**:
    - Booking object with `status: PENDING`
- **Error Responses**:
    - `409 Conflict`: Room not available
    - `400 Bad Request`: Invalid dates or capacity exceeded

#### 6.5.2 Confirm Booking
- **Endpoint**: `PUT /bookings/{bookingId}/confirm`
- **Authentication**: Required (USER or HOTEL_MANAGER)
- **Response 200 OK**: Updated booking with `status: CONFIRMED`

#### 6.5.3 Cancel Booking
- **Endpoint**: `PATCH /bookings/{bookingId}/cancel`
- **Authentication**: Required (USER or HOTEL_MANAGER)
- **Request Body**:
    - `reason` (String, optional)
- **Response 200 OK**: Updated booking with refund amount
- **Error Responses**:
    - `403 Forbidden`: Already checked in or past cancellation deadline

#### 6.5.4 Get My Bookings
- **Endpoint**: `GET /me/bookings`
- **Authentication**: Required (USER)
- **Query Parameters**:
    - `status` (Enum: UPCOMING, PAST, CANCELLED, optional)
    - `page` (Integer, default: 0)
    - `size` (Integer, default: 10)
- **Response 200 OK**: Paginated booking list

### 6.6 Payment APIs

#### 6.6.1 Process Payment
- **Endpoint**: `POST /payments`
- **Authentication**: Required (USER)
- **Request Body**:
    - `bookingId` (Long, required) - Or eventReservationId, tripBookingId, etc.
    - `amount` (Decimal, required)
    - `paymentMethod` (Enum: CREDIT_CARD, CASH, LOYALTY_POINTS, ONLINE_WALLET, APPLE_PAY, required)
    - `splitBetweenUsers` (Array, optional): [{userId, amount}]
- **Response 200 OK**:
    - Payment object with `status: SUCCEEDED` or `FAILED`
- **Error Responses**:
    - `402 Payment Required`: Insufficient funds or payment failed
    - `400 Bad Request`: Invalid payment method

#### 6.6.2 Refund Payment
- **Endpoint**: `POST /payments/{paymentId}/refund`
- **Authentication**: Required (USER or ADMIN)
- **Request Body**:
    - `reason` (String, optional)
- **Response 200 OK**: Refund object

#### 6.6.3 Get Payment History
- **Endpoint**: `GET /me/payments`
- **Authentication**: Required (USER)
- **Query Parameters**:
    - `page` (Integer, default: 0)
    - `size` (Integer, default: 10)
- **Response 200 OK**: Paginated payment list

### 6.7 Event APIs

#### 6.7.1 List Events
- **Endpoint**: `GET /events`
- **Authentication**: Optional
- **Query Parameters**:
    - `city` (String, optional)
    - `hotelId` (Long, optional)
    - `category` (Enum, optional)
    - `dateFrom` (Date, optional)
    - `dateTo` (Date, optional)
    - `minPrice` (Decimal, optional)
    - `maxPrice` (Decimal, optional)
    - `q` (String, optional)
    - `page` (Integer, default: 0)
    - `size` (Integer, default: 10)
    - `sort` (Enum: soonest, cheapest, rating, optional)
- **Response 200 OK**: Paginated event list

#### 6.7.2 Create Event (Manager)
- **Endpoint**: `POST /hotels/{hotelId}/events`
- **Authentication**: Required (HOTEL_MANAGER or ADMIN)
- **Request Body**:
    - `title` (String, required)
    - `description` (String, optional)
    - `category` (Enum, required)
    - `startDateTime` (Timestamp, required)
    - `endDateTime` (Timestamp, required)
    - `price` (Decimal, required, >= 0)
    - `capacityTotal` (Integer, required, > 0)
    - `photos` (Array of Strings, optional)
    - `status` (Enum: DRAFT, PUBLISHED, default: DRAFT)
- **Response 201 Created**: Event object

#### 6.7.3 Reserve Event
- **Endpoint**: `POST /events/{eventId}/reservations`
- **Authentication**: Required (USER)
- **Request Body**:
    - `participantsCount` (Integer, required, > 0)
    - `notes` (String, optional)
    - `contactPhone` (String, optional)
- **Response 201 Created**: Event reservation object

### 6.8 Review APIs

#### 6.8.1 Add Hotel Review
- **Endpoint**: `POST /hotels/{hotelId}/reviews`
- **Authentication**: Required (USER)
- **Request Body**:
    - `rating` (Integer, required, 1-5)
    - `comment` (String, optional)
    - `photos` (Array of Strings, optional)
- **Response 201 Created**: Review object
- **Error Responses**:
    - `403 Forbidden`: No confirmed booking or checkout not passed
    - `409 Conflict`: Already reviewed

#### 6.8.2 List Hotel Reviews
- **Endpoint**: `GET /hotels/{hotelId}/reviews`
- **Authentication**: Optional
- **Query Parameters**:
    - `page` (Integer, default: 0)
    - `size` (Integer, default: 10)
    - `sort` (Enum: newest, highest, lowest, optional)
- **Response 200 OK**: Paginated review list

#### 6.8.3 Get Review Summary
- **Endpoint**: `GET /hotels/{hotelId}/reviews/summary`
- **Authentication**: Optional
- **Response 200 OK**:
    - `avgRating` (Decimal)
    - `count` (Integer)
    - `breakdown` (Object): {1: count, 2: count, ..., 5: count}

### 6.9 Loyalty APIs

#### 6.9.1 Get My Loyalty Account
- **Endpoint**: `GET /me/loyalty`
- **Authentication**: Required (USER)
- **Response 200 OK**:
    - `pointsBalance` (Integer)
    - `tier` (Enum: BRONZE, SILVER, GOLD, PLATINUM)
    - `lifetimePoints` (Integer)

#### 6.9.2 Redeem Points
- **Endpoint**: `POST /me/loyalty/redeem`
- **Authentication**: Required (USER)
- **Request Body**:
    - `points` (Integer, required, > 0)
    - `bookingId` (Long, optional)
- **Response 200 OK**: Updated balance and redemption result
- **Error Responses**:
    - `400 Bad Request`: Not enough points

### 6.10 Notification APIs

#### 6.10.1 Get My Notifications
- **Endpoint**: `GET /me/notifications`
- **Authentication**: Required (USER)
- **Query Parameters**:
    - `page` (Integer, default: 0)
    - `size` (Integer, default: 10)
    - `status` (Enum: PENDING, SENT, FAILED, optional)
    - `type` (Enum, optional)
- **Response 200 OK**: Paginated notification list

#### 6.10.2 Mark Notification as Read
- **Endpoint**: `PATCH /me/notifications/{notificationId}/read`
- **Authentication**: Required (USER)
- **Response 200 OK**: Updated notification

---

## 7. Authentication & Authorization

### 7.1 Authentication Mechanism

**JWT (JSON Web Token) Based Authentication:**
- Tokens issued upon successful login/signup
- Token contains: user ID, username, email, role
- Token expiration: 24 hours (configurable)
- Refresh token mechanism: Optional for Step 1

**Password Security:**
- Passwords hashed using BCrypt (strength: 10)
- Minimum password length: 8 characters
- Password requirements: At least one uppercase, one lowercase, one number

### 7.2 Role-Based Access Control (RBAC)

**Roles and Permissions:**

1. **GUEST** (No token required)
    - Browse hotels (pagination limit: 10)
    - View hotel details
    - View room types
    - View events (pagination limit: 10)
    - Cannot: Book, review, or access user-specific data

2. **USER** (Registered user)
    - All GUEST permissions
    - Create bookings
    - Cancel own bookings
    - Create reviews (with validation)
    - Reserve events and trips
    - Manage profile
    - View booking history
    - Manage wishlist
    - Redeem loyalty points
    - Cannot: Manage hotels, approve licenses

3. **HOTEL_MANAGER**
    - All USER permissions
    - Create/update own hotels
    - Manage room types for own hotels
    - Create/update events for own hotels
    - View bookings for own hotels
    - Accept/decline reservations
    - Manage pricing rules
    - Set inventory
    - Add discounts for restaurants
    - Contact admin for support
    - Cannot: Approve licenses, manage other hotels

4. **ADMIN** (Runner/Support)
    - All permissions
    - Approve/reject hotel licenses
    - Suspend/activate users and hotels
    - View all bookings
    - Manage cancellation policies
    - Adjust loyalty points
    - View system analytics
    - Moderate reviews

### 7.3 Authorization Rules

**Resource Ownership:**
- Users can only modify their own bookings, reviews, and profile
- Hotel managers can only manage hotels they created
- Admins can access all resources

**Business Rule Enforcement:**
- Review creation: Validated against booking history
- Booking cancellation: Validated against cancellation policy
- Payment: Validated against booking ownership

---

## 8. Business Logic & Validation

### 8.1 Booking Validation Rules

1. **Availability Check:**
    - Must verify room availability for entire date range
    - Check-in date must be in the future (or same day if before cutoff time)
    - Check-out date must be after check-in date
    - Minimum stay: 1 night
    - Maximum stay: Configurable (default: 30 nights)

2. **Capacity Validation:**
    - Number of guests cannot exceed room type capacity
    - Adults + children = total guests
    - Children count cannot exceed max_children for room type

3. **Double-Booking Prevention:**
    - Pessimistic locking during booking creation
    - Lock expiration: 15 minutes
    - Transaction isolation: SERIALIZABLE for critical sections

4. **Status Transitions:**
    - PENDING → CONFIRMED (after payment success)
    - CONFIRMED → CANCELLED (before check-in)
    - CONFIRMED → CHECKED_IN (on check-in date)
    - CHECKED_IN → CHECKED_OUT (on check-out date)

### 8.2 Pricing Calculation Rules

1. **Base Price:**
    - Start with room type base_price

2. **Rule Application Order:**
    - Rules sorted by priority (highest first)
    - Seasonal rules evaluated first
    - Weekend rules applied next
    - Holiday rules applied
    - Demand-based pricing (if implemented)

3. **Modifier Types:**
    - PERCENTAGE: Applied to base price (e.g., +20% for weekend)
    - FIXED: Added/subtracted from base price (e.g., +$50 for holiday)

4. **Final Price:**
    - Sum of base price + all applicable modifiers
    - Discount codes applied last
    - Loyalty point redemption applied last

### 8.3 Cancellation Policy Rules

1. **Policy Evaluation:**
    - Find applicable policy based on days before check-in
    - Policies evaluated in descending order of days_before_checkin
    - First matching policy applies

2. **Refund Calculation:**
    - Refund amount = total_amount × (refund_percentage / 100)
    - Minimum refund: 0
    - Maximum refund: total_amount

3. **Cancellation Deadlines:**
    - Free cancellation: If policy allows 100% refund
    - Partial refund: Based on policy
    - No refund: If past deadline or policy = 0%

### 8.4 Review Validation Rules

1. **Hotel Review Eligibility:**
    - User must have at least one CONFIRMED booking for the hotel
    - Check-out date must have passed
    - User cannot have already reviewed this hotel

2. **Event Review Eligibility:**
    - User must have CONFIRMED reservation for the event
    - Event end_date_time must have passed
    - User cannot have already reviewed this event

3. **Review Content:**
    - Rating: Required, 1-5 integer
    - Comment: Optional, max 2000 characters
    - Photos: Optional, max 5 photos per review

### 8.5 Loyalty Points Rules

1. **Points Earning:**
    - Earned on successful payment for booking/event/trip
    - Formula: floor(totalPaid / 10) → 1 point per $10
    - Points credited after payment status = SUCCEEDED

2. **Tier Calculation:**
    - Based on lifetime_points (not current balance)
    - BRONZE: 0-999 points
    - SILVER: 1000-4999 points
    - GOLD: 5000-19999 points
    - PLATINUM: 20000+ points
    - Tier updated automatically on points transaction

3. **Points Redemption:**
    - Minimum redemption: 100 points
    - Exchange rate: 100 points = $1 discount
    - Cannot redeem more than available balance
    - Redemption applied at payment time

4. **Points Reversal:**
    - On booking cancellation: Points reversed if refund issued
    - Reversal amount = original earned points × (refund_percentage / 100)

### 8.6 Event Reservation Rules

1. **Capacity Management:**
    - Check available capacity before reservation
    - Available = capacity_total - confirmed_reservations
    - Cannot exceed max_per_user limit

2. **Booking Cutoff:**
    - Reservations closed X minutes before event start (booking_cutoff_minutes)
    - Default: 60 minutes

3. **Approval Workflow:**
    - If requires_approval = true: Status = PENDING, manager must approve
    - If requires_approval = false: Status = CONFIRMED on payment success

### 8.7 Payment Validation Rules

1. **Payment Method Validation:**
    - CREDIT_CARD: Requires card details (mock in Step 1)
    - CASH: Only available for on-site payments
    - LOYALTY_POINTS: Must have sufficient balance
    - ONLINE_WALLET: Requires wallet integration (mock in Step 1)

2. **Amount Validation:**
    - Payment amount must match booking total (or less if partial payment allowed)
    - Split payments: Sum of split amounts = total amount

3. **Payment Status Flow:**
    - PENDING → PROCESSING → SUCCEEDED/FAILED
    - Failed payments can be retried
    - Refunded payments: Status = REFUNDED or PARTIALLY_REFUNDED

---

## 9. Error Handling

### 9.1 Error Response Format

All error responses follow a consistent structure:

```json
{
  "timestamp": "2026-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/bookings",
  "errors": [
    {
      "field": "checkInDate",
      "message": "Check-in date must be in the future"
    }
  ]
}
```

### 9.2 HTTP Status Codes

- **200 OK**: Successful GET, PUT, PATCH requests
- **201 Created**: Successful POST requests creating resources
- **204 No Content**: Successful DELETE requests
- **400 Bad Request**: Validation errors, malformed requests
- **401 Unauthorized**: Missing or invalid authentication token
- **403 Forbidden**: Authenticated but not authorized for action
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource conflict (e.g., duplicate email, room unavailable)
- **422 Unprocessable Entity**: Business rule violation
- **500 Internal Server Error**: Unexpected server errors

### 9.3 Error Categories

1. **Validation Errors (400):**
    - Missing required fields
    - Invalid data format
    - Out of range values

2. **Authentication Errors (401):**
    - Invalid credentials
    - Expired token
    - Missing token

3. **Authorization Errors (403):**
    - Insufficient permissions
    - Resource ownership violation

4. **Business Logic Errors (409, 422):**
    - Room not available
    - Duplicate review
    - Invalid status transition
    - Insufficient points

5. **System Errors (500):**
    - Database connection failures
    - External service failures
    - Unexpected exceptions

### 9.4 Error Logging

- All errors logged with:
    - Timestamp
    - User ID (if authenticated)
    - Request path and method
    - Error message and stack trace
    - Request payload (sanitized)

---

## 10. Testing Strategy

### 10.1 Unit Testing

**Coverage Requirements:**
- Service layer: Minimum 80% code coverage
- Repository layer: Critical queries tested
- Utility classes: 100% coverage

**Testing Tools:**
- JUnit 5
- Mockito for mocking dependencies
- AssertJ for fluent assertions

**Key Areas:**
- Business logic validation
- Price calculation algorithms
- Availability checking
- Cancellation policy evaluation
- Points earning/redemption logic

### 10.2 Integration Testing

**Testcontainers for Database:**
- PostgreSQL container for integration tests
- Test data setup and teardown
- Transaction rollback after each test

**API Integration Tests:**
- Test complete request/response cycles
- Validate database state changes
- Test error scenarios

**Key Test Scenarios:**
1. End-to-end booking flow:
    - Check availability → Create booking → Process payment → Confirm booking
2. Cancellation flow:
    - Cancel booking → Calculate refund → Process refund → Update inventory
3. Review creation:
    - Validate eligibility → Create review → Update aggregate ratings

### 10.3 Test Data Management

**Test Fixtures:**
- Reusable test data builders
- Factory methods for entities
- Seed data for common scenarios

**Test Isolation:**
- Each test runs in isolated transaction
- Database state reset between tests
- No shared mutable state

---

## 11. Deployment Configuration

### 11.1 Environment Variables

**Database Configuration:**
- `DB_HOST`: Database hostname
- `DB_PORT`: Database port (default: 5432)
- `DB_NAME`: Database name
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password

**Application Configuration:**
- `SERVER_PORT`: Application server port (default: 8080)
- `JWT_SECRET`: Secret key for JWT token signing
- `JWT_EXPIRATION`: Token expiration in milliseconds (default: 86400000)
- `BCRYPT_ROUNDS`: BCrypt strength (default: 10)

**Email Configuration (for notifications):**
- `SMTP_HOST`: SMTP server hostname
- `SMTP_PORT`: SMTP server port
- `SMTP_USERNAME`: SMTP username
- `SMTP_PASSWORD`: SMTP password
- `EMAIL_FROM`: Sender email address

**Feature Flags:**
- `ENABLE_EMAIL_NOTIFICATIONS`: Enable/disable email sending (default: true)
- `ENABLE_LOYALTY_PROGRAM`: Enable/disable loyalty features (default: true)
- `MAX_PAGINATION_SIZE`: Maximum page size for guests (default: 10)

### 11.2 Database Migration

**Liquibase or Flyway:**
- Version-controlled database schema changes
- Migration scripts for each release
- Rollback scripts for failed migrations

**Initial Schema:**
- Create all tables in correct order (respecting foreign keys)
- Create indexes
- Insert seed data (amenities, default cancellation policies)

### 11.3 Application Properties

**Spring Boot Configuration:**
- Profile-based configuration (dev, test, prod)
- Database connection pooling
- JPA/Hibernate settings
- Logging configuration

**Security Configuration:**
- CORS settings
- JWT token settings
- Password encoder configuration

---

## 12. Future Microservices Strategy

### 12.1 Service Decomposition Plan

**Target Microservices (Step 2):**

1. **Catalog Service**
    - Hotels, room types, amenities
    - Location management
    - Place management

2. **Availability/Pricing Service**
    - Inventory management
    - Pricing rule engine
    - Availability checking

3. **Booking Service**
    - Booking lifecycle
    - Booking items
    - Cancellation policies

4. **Payment Service**
    - Payment processing
    - Refund management
    - Transaction history

5. **Notification Service**
    - Email/SMS/Push notifications
    - Notification queuing
    - Template management

**Additional Services (Optional):**
- Review Service
- Loyalty Service
- Event Service
- Trip Service

### 12.2 Inter-Service Communication

**Synchronous Communication (REST):**
- Booking Service → Availability Service: Check availability
- Booking Service → Payment Service: Process payment
- Payment Service → Loyalty Service: Earn points

**Asynchronous Communication (RabbitMQ):**
- Booking Service → Notification Service: Booking confirmed event
- Payment Service → Notification Service: Payment succeeded event
- Booking Service → Availability Service: Release inventory on cancellation

### 12.3 Data Ownership

**Database per Service:**
- Each service owns its database
- No shared databases
- Eventual consistency for cross-service data

**Data Synchronization:**
- Event-driven updates
- Read models for cross-service queries
- Saga pattern for distributed transactions

### 12.4 Migration Strategy

**Phase 1: Extract Services:**
- Start with Notification Service (least dependencies)
- Then Payment Service
- Then Availability/Pricing Service
- Finally Booking Service

**Phase 2: API Gateway:**
- Spring Cloud Gateway
- Route requests to appropriate services
- Handle authentication/authorization

**Phase 3: Event Bus:**
- RabbitMQ setup
- Convert direct calls to events
- Implement event handlers

**Phase 4: Resilience:**
- Circuit breakers (Resilience4j)
- Retry mechanisms
- Timeout configurations

---

## 13. Best Practices & Design Patterns

### 13.1 Architecture Patterns

1. **Modular Monolith Pattern:**
    - Clear module boundaries
    - Independent deployability preparation
    - Shared database with logical separation

2. **Repository Pattern:**
    - Abstract data access layer
    - Easy to swap implementations
    - Testable with mocks

3. **DTO Pattern:**
    - Separate API models from domain models
    - Versioning support
    - Security (hide internal fields)

4. **Service Layer Pattern:**
    - Business logic encapsulation
    - Transaction management
    - Cross-cutting concerns

### 13.2 Code Quality Standards

1. **Naming Conventions:**
    - Classes: PascalCase
    - Methods: camelCase
    - Constants: UPPER_SNAKE_CASE
    - Packages: lowercase with dots

2. **Code Organization:**
    - One class per file
    - Package by feature, not layer
    - Shared components in common package

3. **Documentation:**
    - JavaDoc for public APIs
    - README for setup instructions
    - API documentation with OpenAPI/Swagger

### 13.3 Performance Considerations

1. **Database Optimization:**
    - Proper indexing strategy
    - Query optimization
    - Connection pooling
    - Lazy loading for associations

2. **Caching Strategy:**
    - Cache hotel listings (with TTL)
    - Cache pricing calculations
    - Cache user sessions

3. **Pagination:**
    - Always paginate list endpoints
    - Default page size: 10
    - Maximum page size: 100

### 13.4 Security Best Practices

1. **Password Security:**
    - Never store plain passwords
    - Use BCrypt with strength 10+
    - Enforce password complexity

2. **API Security:**
    - JWT token expiration
    - HTTPS in production
    - Input validation and sanitization
    - SQL injection prevention (use parameterized queries)

3. **Data Protection:**
    - Encrypt sensitive data at rest
    - PII (Personally Identifiable Information) handling
    - GDPR compliance considerations

---
