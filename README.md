# Conference Management System

A comprehensive web-based conference management system built with **Java Spring Boot**, **Thymeleaf**, **Bootstrap**, and **PostgreSQL** (via Supabase).

## 🎯 Features

### Authentication & Authorization
- Session-based authentication (HttpSession, no JWT)
- Four distinct user roles: Attendee, Author, Organizer, Admin
- Role-based access control

### 👥 User Roles

#### Attendee
- Browse and search conferences
- View conference details
- Register for conferences
- Make payments with mock payment gateway
- View payment history and receipts
- Track registrations

#### Author/Researcher
- Submit papers to open conferences
- Edit/withdraw submissions
- Track submission status (Pending/Approved/Rejected)
- View reviewer feedback
- Optional submission fee payment

#### Organizer
- Create and manage conferences
- Set fees, deadlines, and tracks
- Review and approve/reject submissions
- Manage attendees
- View payments and registrations
- Post announcements
- Account approval required by admin

#### Admin
- Manage all users and roles
- Approve/reject organizer applications
- Monitor conferences
- View all transactions
- Handle refunds
- Basic analytics and reporting
- System oversight and complaints

### 📋 Entities

- **User**: User accounts with roles and approval status
- **Conference**: Conference details with dates, fees, and deadlines
- **Submission**: Paper submissions with status tracking
- **Registration**: Conference registrations and attendance
- **Payment**: Transaction history with mock payment processing
- **Announcement**: Organizer announcements for conferences

### 💳 Payment Module

- Mock payment gateway (80% success rate for demonstration)
- Payment status: SUCCESS, FAILED, PENDING
- Receipt generation
- Refund request functionality
- Transaction history

## 🛠️ Tech Stack

- **Backend**: Java 17, Spring Boot 3.2.0
- **Frontend**: Thymeleaf, Bootstrap 5
- **Database**: PostgreSQL (Supabase)
- **ORM**: Spring Data JPA, Hibernate
- **Build**: Maven
- **Session Management**: HttpSession

## 📦 Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+ (or Supabase account)
- Git

## 🚀 Quick Start

### 1. Clone/Setup Project

```bash
cd conference-management-system
```

### 2. Configure Database

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://your-host:5432/your-database
spring.datasource.username=your-username
spring.datasource.password=your-password
```

**For Supabase**:
1. Create a Supabase project
2. Get connection details from Project Settings > Database > Connection string
3. Update the properties file with Supabase credentials

### 3. Build Project

```bash
mvn clean install
```

### 4. Run Application

```bash
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`

## 📝 Default Credentials

For initial testing, you can create users through the registration page.

### Admin Setup
To create an admin user:
1. Register as a regular user
2. Manually update the database:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE email = 'your_email@example.com';
   ```

## 📂 Project Structure

```
conference-management-system/
├── src/main/java/com/conference/
│   ├── ConferenceManagementApplication.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── DashboardController.java
│   │   ├── ConferenceController.java
│   │   ├── PaymentController.java
│   │   ├── SubmissionController.java
│   │   ├── OrganizerController.java
│   │   └── AdminController.java
│   ├── service/
│   │   ├── UserService.java
│   │   ├── ConferenceService.java
│   │   ├── SubmissionService.java
│   │   ├── RegistrationService.java
│   │   ├── PaymentService.java
│   │   ├── AnnouncementService.java
│   │   └── FileUploadService.java
│   ├── entity/
│   │   ├── User.java
│   │   ├── Conference.java
│   │   ├── Submission.java
│   │   ├── Registration.java
│   │   ├── Payment.java
│   │   └── Announcement.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── ConferenceRepository.java
│   │   ├── SubmissionRepository.java
│   │   ├── RegistrationRepository.java
│   │   ├── PaymentRepository.java
│   │   └── AnnouncementRepository.java
│   └── exception/
│       └── ResourceNotFoundException.java
├── src/main/resources/
│   ├── application.properties
│   └── templates/
│       ├── auth/
│       │   ├── login.html
│       │   └── register.html
│       ├── conference/
│       │   ├── list.html
│       │   └── detail.html
│       ├── submission/
│       │   ├── list.html
│       │   └── create.html
│       ├── payment/
│       │   ├── create.html
│       │   ├── receipt.html
│       │   └── history.html
│       ├── dashboard/
│       │   ├── attendee-dashboard.html
│       │   ├── author-dashboard.html
│       │   ├── organizer-dashboard.html
│       │   └── admin-dashboard.html
│       └── organizer/
│           ├── conferences.html
│           └── submissions.html
├── pom.xml
└── README.md
```

## 🔑 Key Features Explained

### Session-Based Authentication
- User credentials validated against database
- Session stored in HttpSession
- User info (ID, email, name, role) available across requests
- Automatic logout on session timeout (30 minutes default)

### File Upload
- Supported formats: PDF, PPT, PPTX, DOC, DOCX
- Max file size: 10MB
- Files stored in `uploads/files/` directory
- Unique filename generation using UUID

### Mock Payment Gateway
- 80% success rate for demonstration
- Unique transaction IDs
- Receipt generation with payment details
- Refund request tracking

### Role-Based Access
- **Attendee**: View conferences, register, make payments
- **Author**: Submit papers, track status, view feedback
- **Organizer**: Manage conferences and submissions (requires admin approval)
- **Admin**: System-wide management and oversight

## 🧪 Testing User Flows

### Attendee Flow
1. Register as Attendee
2. Browse Conferences
3. Register for a conference
4. Complete payment (mock)
5. View receipt and payment history

### Author Flow
1. Register as Author
2. Navigate to "Submit New Paper"
3. Fill submission details and upload paper
4. Track submission status
5. View reviewer feedback

### Organizer Flow
1. Register as Organizer
2. Wait for admin approval
3. Create a new conference
4. Publish the conference
5. Review submissions
6. Approve/reject papers
7. Manage attendees
8. Post announcements

### Admin Flow
1. Access admin dashboard
2. Review pending organizers
3. Approve/reject applications
4. Monitor payments
5. View analytics

## ⚙️ Configuration

### Server Configuration
- Port: 8080
- Session timeout: 30 minutes
- Max file upload: 10MB

### Database Configuration
- Auto-create/update tables: Yes
- Batch processing: Enabled
- SQL formatting: Enabled in debug mode

## 🔒 Security Features

- Password encoding with BCrypt
- SQL injection protection via prepared statements
- Session-based token management
- Role-based authorization
- Input validation with constraints

## 📊 Database Schema

Key tables:
- `users` - User accounts and roles
- `conferences` - Conference information
- `submissions` - Paper submissions
- `registrations` - Conference registrations
- `payments` - Payment transactions
- `announcements` - Conference announcements

## 🐛 Troubleshooting

### Database Connection Issues
- Verify database is running
- Check connection string in application.properties
- Ensure database credentials are correct
- Check firewall/network connectivity

### File Upload Issues
- Ensure `uploads/files/` directory exists with write permissions
- Check file size and format
- Review logs for detailed error messages

### Session Timeout
- Session expires after 30 minutes of inactivity
- Increase timeout in application.properties: `server.servlet.session.timeout=60m`

## 📈 Future Enhancements

- JWT-based API authentication
- Advanced analytics and reporting
- Email notifications
- Conference schedule/agenda management
- Real payment gateway integration
- Two-factor authentication
- Mobile app support
- Real-time notifications
- Advanced search and filtering

## 📝 License

This project is provided as-is for educational purposes.

## 🤝 Contributing

Feel free to fork and submit pull requests for improvements.

## 📞 Support

For issues and questions, please refer to the project documentation or contact the development team.

---

**Build Status**: ✅ Ready for Development
**Last Updated**: April 2024
