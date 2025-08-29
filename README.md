# Fitness Application

A Java-based fitness application that manages gyms, users, classes, and bookings across multiple cities.

## Requirements

### Core Requirements
1. **Gym Management**
   - Support multiple gyms across cities
   - Different workout types (Cardio, Strength, Yoga, etc.)
   - Class scheduling and capacity management
   - Trainer assignment and management

2. **User Management**
   - User registration and profiles
   - Membership management
   - Booking history
   - Workout preferences

3. **Class Management**
   - Create and schedule classes
   - Handle class capacity
   - Manage waitlists
   - Track attendance

4. **Booking System**
   - Book classes
   - Cancel bookings
   - Handle waitlists
   - Send notifications

### Implementation Details

#### What We Implemented

1. **Gym Management**
   - `Gym` class with location and capacity
   - `WorkoutType` enum for different classes
   - `Trainer` class for instructor management
   - City-based gym organization

2. **User Management**
   - `User` class with profile and preferences
   - `Membership` class for subscription management
   - `BookingHistory` for tracking user activities
   - User preferences and restrictions

3. **Class Management**
   - `FitnessClass` class for class details
   - `Schedule` class for timing management
   - `Waitlist` implementation
   - Capacity tracking

4. **Booking System**
   - `Booking` class for reservation management
   - `NotificationService` for user alerts
   - `WaitlistManager` for handling overflow
   - Booking validation and conflict resolution

#### Technical Implementation

1. **Data Management**
   - In-memory repositories for:
     - Users
     - Gyms
     - Classes
     - Bookings
   - Thread-safe operations
   - Proper error handling

2. **Business Logic**
   - Booking validation
   - Capacity management
   - Waitlist handling
   - Schedule conflict resolution

3. **Error Handling**
   - Custom exceptions for:
     - `BookingException`
     - `CapacityExceededException`
     - `InvalidScheduleException`
   - Proper error logging
   - Graceful error recovery

4. **Testing**
   - Multiple test scenarios
   - Edge case handling
   - Capacity testing
   - Schedule conflict testing

## Features

- **Multi-City Support**
  - Add new cities easily
  - City-specific gym management
  - Location-based class scheduling

- **User Management**
  - User registration
  - Profile management
  - Membership tracking
  - Booking history

- **Class Management**
  - Multiple workout types
  - Flexible scheduling
  - Capacity management
  - Waitlist handling

- **Booking System**
  - Real-time booking
  - Cancellation handling
  - Waitlist management
  - Notification system

## Architecture

The system follows a clean architecture pattern with the following components:

### Models
- `User`: User profile and preferences
- `Gym`: Gym details and location
- `FitnessClass`: Class details and schedule
- `Booking`: Reservation information
- `Trainer`: Instructor details
- `Membership`: Subscription information

### Services
- `BookingService`: Handles class bookings
- `NotificationService`: Manages user notifications
- `WaitlistService`: Handles waitlist management
- `ScheduleService`: Manages class scheduling

### Repositories
- `UserRepository`: User data persistence
- `GymRepository`: Gym data persistence
- `ClassRepository`: Class data persistence
- `BookingRepository`: Booking data persistence

## Getting Started

### Prerequisites
- Java 11 or higher
- Maven (for building)

### Building the Project
```bash
mvn clean install
```

### Running the Application
```bash
java -cp target/classes org.fitness.FitnessApplication
```

## Example Usage

The application demonstrates several scenarios:

1. **User Registration**
   - Create new user
   - Set preferences
   - Choose membership

2. **Class Booking**
   - Browse available classes
   - Check capacity
   - Make booking
   - Handle waitlist

3. **Class Management**
   - Create new class
   - Assign trainer
   - Set capacity
   - Manage schedule

4. **Multi-City Operations**
   - Add new city
   - Set up gyms
   - Schedule classes
   - Handle bookings

## Future Enhancements

1. **User Experience**
   - Mobile app integration
   - Real-time notifications
   - Personalized recommendations
   - Social features

2. **Business Features**
   - Payment integration
   - Membership management
   - Analytics dashboard
   - Marketing tools

3. **Technical Improvements**
   - Database integration
   - API development
   - Performance optimization
   - Scalability improvements

4. **Additional Features**
   - Virtual classes
   - Progress tracking
   - Community features
   - Integration with wearables

## Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details. 