# E-Commerce Application with Razorpay Payment Integration

A Spring Boot e-commerce backend application with integrated Razorpay payment gateway for processing secure online payments.

## Features

✨ **Core Features**
- Product management and catalog
- Shopping cart functionality
- Order management
- **Razorpay payment gateway integration**
- Payment verification with signature validation
- Order status tracking
- Mock payment mode for testing

🔒 **Security**
- HMAC SHA256 signature verification for payments
- Order validation before payment processing
- Secure credential management using environment variables
- Input validation on all endpoints

🚀 **Technology Stack**
- **Backend**: Spring Boot 4.0.1
- **Database**: MongoDB
- **Payment Gateway**: Razorpay
- **Language**: Java 25
- **Build Tool**: Maven

## Prerequisites

Before you begin, ensure you have:

- **Java 17+** - [Download here](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.6+** - [Download here](https://maven.apache.org/download.cgi)
- **MongoDB** - [Download here](https://www.mongodb.com/try/download/community) or use [MongoDB Atlas](https://www.mongodb.com/cloud/atlas)
- **Git** - [Download here](https://git-scm.com/)
- **Razorpay Account** - [Sign up here](https://razorpay.com)

## Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/ecommerce.git
cd ecommerce
```

### 2. Install Dependencies

```bash
./mvnw clean install
```

Or on Windows:
```cmd
mvnw.cmd clean install
```

### 3. Configure Environment Variables

Create a `.env` file or set system variables:

**For Windows PowerShell:**
```powershell
$env:RAZORPAY_KEY_ID = "your_razorpay_key_id"
$env:RAZORPAY_KEY_SECRET = "your_razorpay_key_secret"
$env:RAZORPAY_WEBHOOK_SECRET = "your_webhook_secret"
$env:MONGODB_URI = "mongodb://localhost:27017/ecommerce_db"
```

**For Windows Command Prompt:**
```cmd
set RAZORPAY_KEY_ID=your_razorpay_key_id
set RAZORPAY_KEY_SECRET=your_razorpay_key_secret
set RAZORPAY_WEBHOOK_SECRET=your_webhook_secret
set MONGODB_URI=mongodb://localhost:27017/ecommerce_db
```

### 4. Start MongoDB

```bash
mongod
```

Or use MongoDB Atlas for cloud hosting.

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### Payment Endpoints

#### Create Razorpay Order
```http
POST /api/payments/razorpay/create-order
Content-Type: application/json

{
  "orderId": "order_123",
  "amount": 500.00
}
```

**Response:**
```json
{
  "razorpayOrderId": "order_1A2B3C4D5E6F7G8H",
  "orderId": "order_123",
  "amount": 50000,
  "currency": "INR",
  "keyId": "rzp_test_xxxxxxxxxxxxx"
}
```

#### Verify Payment
```http
POST /api/payments/razorpay/verify
Content-Type: application/json

{
  "razorpayOrderId": "order_1A2B3C4D5E6F7G8H",
  "razorpayPaymentId": "pay_1A2B3C4D5E6F7G8H",
  "razorpaySignature": "signature_from_razorpay"
}
```

#### Create Mock Payment (Testing)
```http
POST /api/payments/create
Content-Type: application/json

{
  "orderId": "order_456",
  "amount": 1000.00
}
```

## Project Structure

```
ecommerce/
├── src/
│   ├── main/
│   │   ├── java/com/example/ecommerce/
│   │   │   ├── config/           # Configuration classes
│   │   │   │   └── RazorpayConfig.java
│   │   │   ├── controller/       # REST endpoints
│   │   │   │   ├── PaymentController.java
│   │   │   │   ├── OrderController.java
│   │   │   │   ├── ProductController.java
│   │   │   │   └── CartController.java
│   │   │   ├── service/          # Business logic
│   │   │   │   ├── PaymentService.java
│   │   │   │   ├── RazorpayService.java
│   │   │   │   ├── OrderService.java
│   │   │   │   ├── ProductService.java
│   │   │   │   └── CartService.java
│   │   │   ├── model/            # Data models
│   │   │   ├── repository/       # Database access
│   │   │   ├── dto/              # Data transfer objects
│   │   │   ├── webhook/          # Webhook handlers
│   │   │   └── EcommerceApplication.java
│   │   └── resources/
│   │       └── application.yaml   # Configuration
│   └── test/                      # Test classes
├── pom.xml                        # Maven configuration
├── RAZORPAY_INTEGRATION.md        # Integration guide
├── FINAL_SETUP_GUIDE.md           # Setup instructions
├── CODE_REVIEW_REPORT.md          # Code verification
└── README.md                      # This file
```

## Razorpay Integration

This project includes full Razorpay payment gateway integration. For detailed setup instructions, see [RAZORPAY_INTEGRATION.md](RAZORPAY_INTEGRATION.md).

### Getting Razorpay Credentials

1. Sign up at [Razorpay Dashboard](https://dashboard.razorpay.com)
2. Navigate to Settings → API Keys
3. Copy your **Key ID** and **Key Secret**
4. For webhooks: Settings → Webhooks → Add webhook → Copy signing secret

## Testing

### Test Mode (No Real Money)

Use Razorpay test credentials and test cards:

- **Success Card**: 4111 1111 1111 1111
- **Failed Card**: 4222 2222 2222 2222

### Using Mock Payment Endpoint

For rapid testing without Razorpay:

```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "test_order_001",
    "amount": 500.00
  }'
```

The mock payment automatically triggers a success webhook after 3 seconds.

## Webhook Configuration

### For Production

1. Deploy your application to a live server
2. In Razorpay Dashboard: Settings → Webhooks
3. Add webhook URL: `https://yourdomain.com/api/webhooks/payment`
4. Select events: `payment.captured`, `payment.failed`
5. Copy the signing secret and set as `RAZORPAY_WEBHOOK_SECRET`

### Local Testing with ngrok

```bash
# Install ngrok from https://ngrok.com/download
ngrok http 8080
# Copy the HTTPS URL and use in Razorpay webhooks
```

## Configuration

### application.yaml

```yaml
server:
  port: 8080

spring:
  application:
    name: ecommerce-backend
  data:
    mongodb:
      uri: mongodb://localhost:27017/ecommerce_db

razorpay:
  key:
    id: ${RAZORPAY_KEY_ID}
    secret: ${RAZORPAY_KEY_SECRET}
  webhook:
    secret: ${RAZORPAY_WEBHOOK_SECRET}
```

## Dependencies

Key dependencies included:

- **Spring Boot Starters**: Web, Data MongoDB, Validation
- **Razorpay SDK**: v1.4.5
- **Lombok**: For reducing boilerplate code
- **GSON**: For JSON processing

See `pom.xml` for complete list.

## Security Considerations

⚠️ **Important Security Notes:**

1. **Never commit credentials** to the repository
2. **Use environment variables** for sensitive data
3. **Enable HTTPS** in production
4. **Verify payment signatures** before processing (already implemented)
5. **Keep Razorpay SDK updated** for security patches
6. **Use strong webhook secrets** (minimum 32 characters)
7. **Validate all inputs** before database operations

## Troubleshooting

### Issue: Java not found
**Solution**: Install Java 17+ and set JAVA_HOME environment variable

### Issue: MongoDB connection failed
**Solution**: Ensure MongoDB is running or configure MongoDB Atlas connection string

### Issue: Razorpay API errors
**Solution**: Verify API credentials are correct and Razorpay account is active

### Issue: Webhook not triggered
**Solution**: Check webhook URL is publicly accessible and signing secret is correct

## Development

### Building the Project
```bash
./mvnw clean install -DskipTests
```

### Running Tests
```bash
./mvnw test
```

### Creating a Production Build
```bash
./mvnw clean package -DskipTests
```

### Running the JAR
```bash
java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
```

## Deployment

### Docker Deployment

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/ecommerce-0.0.1-SNAPSHOT.jar app.jar
ENV RAZORPAY_KEY_ID=${RAZORPAY_KEY_ID}
ENV RAZORPAY_KEY_SECRET=${RAZORPAY_KEY_SECRET}
ENV RAZORPAY_WEBHOOK_SECRET=${RAZORPAY_WEBHOOK_SECRET}
ENTRYPOINT ["java","-jar","app.jar"]
```

### Heroku Deployment

```bash
heroku create your-app-name
heroku config:set RAZORPAY_KEY_ID=your_key_id
heroku config:set RAZORPAY_KEY_SECRET=your_key_secret
heroku config:set RAZORPAY_WEBHOOK_SECRET=your_webhook_secret
git push heroku main
```

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues and questions:

- 📧 Email: support@example.com
- 🐛 Issues: [GitHub Issues](https://github.com/yourusername/ecommerce/issues)
- 💬 Discussions: [GitHub Discussions](https://github.com/yourusername/ecommerce/discussions)

## Resources

- [Razorpay Documentation](https://razorpay.com/docs/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [MongoDB Documentation](https://docs.mongodb.com/)
- [Java Documentation](https://docs.oracle.com/en/java/)

## Acknowledgments

- Razorpay for their excellent payment gateway
- Spring Boot team for the amazing framework
- MongoDB for the flexible database

---

**Happy Coding! 🚀**

Last Updated: January 20, 2026
