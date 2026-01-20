# Razorpay Payment Gateway Integration Guide

This guide explains how to integrate and use Razorpay payment gateway in your e-commerce application.

## Prerequisites

1. **Razorpay Account**: Create an account at [https://razorpay.com](https://razorpay.com)
2. **API Keys**: Get your API Key ID and Secret from Razorpay Dashboard
3. **Webhook Secret**: Configure webhook signing secret in Razorpay Dashboard

## Configuration

### 1. Add Environment Variables

Set up your Razorpay credentials in `application.yaml`:

```yaml
razorpay:
  key:
    id: ${RAZORPAY_KEY_ID:your_razorpay_key_id}
    secret: ${RAZORPAY_KEY_SECRET:your_razorpay_key_secret}
  webhook:
    secret: ${RAZORPAY_WEBHOOK_SECRET:your_razorpay_webhook_secret}
```

### 2. Environment Variables for Local Development

Create a `.env` file or set system variables:

```bash
export RAZORPAY_KEY_ID=rzp_test_xxxxxxxxxxxxx
export RAZORPAY_KEY_SECRET=your_secret_key
export RAZORPAY_WEBHOOK_SECRET=your_webhook_secret
```

For Windows (PowerShell):
```powershell
$env:RAZORPAY_KEY_ID = "rzp_test_xxxxxxxxxxxxx"
$env:RAZORPAY_KEY_SECRET = "your_secret_key"
$env:RAZORPAY_WEBHOOK_SECRET = "your_webhook_secret"
```

## API Endpoints

### 1. Create Razorpay Order

**Endpoint**: `POST /api/payments/razorpay/create-order`

**Request Body**:
```json
{
  "orderId": "order_123",
  "amount": 1000.50
}
```

**Response**:
```json
{
  "razorpayOrderId": "order_1A2B3C4D5E6F7G8H",
  "orderId": "order_123",
  "amount": 100050,
  "currency": "INR",
  "keyId": "rzp_test_xxxxxxxxxxxxx"
}
```

**Usage**: Call this endpoint to initiate Razorpay payment. Pass the response details to Razorpay checkout form on frontend.

### 2. Verify Payment

**Endpoint**: `POST /api/payments/razorpay/verify`

**Request Body**:
```json
{
  "razorpayOrderId": "order_1A2B3C4D5E6F7G8H",
  "razorpayPaymentId": "pay_1A2B3C4D5E6F7G8H",
  "razorpaySignature": "signature_from_razorpay"
}
```

**Response**: `200 OK` - Payment verified successfully

**Usage**: After successful payment on frontend, call this endpoint with payment details received from Razorpay.

### 3. Mock Payment (Testing)

**Endpoint**: `POST /api/payments/create`

**Request Body**:
```json
{
  "orderId": "order_123",
  "amount": 1000.50
}
```

**Response**:
```json
{
  "id": "payment_id",
  "orderId": "order_123",
  "amount": 1000.50,
  "status": "PENDING",
  "paymentId": "pay_mock_xxxxx",
  "createdAt": "2024-01-20T10:30:00Z"
}
```

**Usage**: Use this for testing without Razorpay. Automatically triggers webhook after 3 seconds.

## Frontend Integration

### 1. Install Razorpay Script

```html
<script src="https://checkout.razorpay.com/v1/checkout.js"></script>
```

### 2. Create Order from Backend

```javascript
async function createRazorpayOrder(orderId, amount) {
  const response = await fetch('/api/payments/razorpay/create-order', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ orderId, amount })
  });
  return response.json();
}
```

### 3. Open Razorpay Checkout

```javascript
async function initiatePayment(orderId, amount) {
  const orderData = await createRazorpayOrder(orderId, amount);
  
  const options = {
    key: orderData.keyId,
    amount: orderData.amount,
    currency: orderData.currency,
    order_id: orderData.razorpayOrderId,
    handler: async function(response) {
      // Verify payment on backend
      await verifyPayment({
        razorpayOrderId: orderData.razorpayOrderId,
        razorpayPaymentId: response.razorpay_payment_id,
        razorpaySignature: response.razorpay_signature
      });
      alert('Payment successful!');
    },
    prefill: {
      name: 'Customer Name',
      email: 'customer@example.com',
      contact: '9999999999'
    },
    theme: {
      color: '#3399cc'
    }
  };
  
  const rzp = new Razorpay(options);
  rzp.open();
}

async function verifyPayment(verifyData) {
  const response = await fetch('/api/payments/razorpay/verify', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(verifyData)
  });
  return response.json();
}
```

## Webhook Configuration

### 1. Setup Webhook in Razorpay Dashboard

- Go to Settings → Webhooks
- Add URL: `https://yourdomain.com/api/webhooks/razorpay`
- Select events: `payment.authorized`, `payment.captured`, `payment.failed`
- Generate webhook signing secret

### 2. Backend Webhook Handler

The `/api/webhooks/razorpay` endpoint automatically handles webhook events:

- **payment.authorized**: Updates order status when payment is authorized
- **payment.captured**: Updates order status when payment is captured
- **payment.failed**: Marks order as payment failed

Webhook signature is verified automatically for security.

## Testing

### 1. Using Razorpay Test Mode

Get test credentials from Razorpay Dashboard:
- Key ID: `rzp_test_xxxxxxxxxxxxx`
- Key Secret: `xxxxxxxxxxxxx`

Use Razorpay test cards:
- **Success**: 4111 1111 1111 1111 (Visa)
- **Failed**: 4222 2222 2222 2222 (Visa)

### 2. Using Mock Payment Endpoint

For quick testing without Razorpay:

```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{"orderId":"order_123","amount":1000.50}'
```

This endpoint automatically triggers a webhook after 3 seconds, simulating real payment flow.

## Files Modified/Created

### New Files:
- `config/RazorpayConfig.java` - Razorpay client configuration
- `service/RazorpayService.java` - Razorpay API operations
- `dto/RazorpayOrderResponse.java` - Order response DTO
- `dto/RazorpayPaymentVerifyRequest.java` - Payment verify request DTO

### Modified Files:
- `pom.xml` - Added Razorpay SDK dependency
- `application.yaml` - Added Razorpay configuration
- `model/Payment.java` - Added Razorpay order/payment ID fields
- `service/PaymentService.java` - Added Razorpay payment methods
- `controller/PaymentController.java` - Added Razorpay endpoints
- `webhook/PaymentWebhookController.java` - Added Razorpay webhook handler
- `repository/PaymentRepository.java` - Added Razorpay finder methods

## Payment Flow

### Razorpay Payment Flow:

```
1. Frontend calls POST /api/payments/razorpay/create-order
   ↓
2. Backend creates Razorpay order
   ↓
3. Frontend opens Razorpay checkout
   ↓
4. Customer completes payment
   ↓
5. Frontend receives payment details (payment ID, signature)
   ↓
6. Frontend calls POST /api/payments/razorpay/verify
   ↓
7. Backend verifies signature and updates order status
   ↓
8. Razorpay sends webhook notification (optional confirmation)
```

### Mock Payment Flow:

```
1. Frontend calls POST /api/payments/create
   ↓
2. Backend creates payment (PENDING status)
   ↓
3. Backend immediately returns response
   ↓
4. After 3 seconds, backend triggers webhook internally
   ↓
5. Order status updates to PAID
```

## Troubleshooting

### 1. Invalid Signature Error

- Verify webhook secret is correct
- Check timestamp (Razorpay signatures are time-sensitive)
- Ensure payload hasn't been modified

### 2. Order Not Found

- Verify orderId exists in database
- Check order status is "CREATED" before payment

### 3. Payment Verification Failed

- Verify all three parameters (orderId, paymentId, signature)
- Check Razorpay credentials in `application.yaml`
- Ensure test/live mode matches your keys

### 4. Webhook Not Being Called

- Verify webhook URL in Razorpay Dashboard
- Check firewall/security groups allow Razorpay IPs
- Verify webhook signing secret is correct

## Security Considerations

1. **Always verify signatures**: Prevents unauthorized payments
2. **Use HTTPS**: For all payment endpoints
3. **Store secrets securely**: Use environment variables, not hardcoded
4. **Validate amounts**: Verify amount matches order total
5. **Enable CORS properly**: Restrict to known domains
6. **Log transactions**: Keep audit trail for disputes

## Support & Documentation

- Razorpay Documentation: https://razorpay.com/docs/
- Razorpay Java SDK: https://github.com/razorpay/razorpay-java
- API Reference: https://razorpay.com/docs/api/payments/

## Next Steps

1. Get Razorpay credentials from https://dashboard.razorpay.com
2. Set environment variables with your credentials
3. Implement frontend checkout using Razorpay.js
4. Test with test mode credentials
5. Deploy to production with live credentials
