# 📹 Video Demo Guide - Razorpay E-Commerce Integration

## Recording Your Demo Video

This guide will help you create a professional demo video of your Razorpay payment integration.

---

## 🎥 Tools to Record Video

### Option 1: OBS Studio (Free & Professional)
- **Download**: https://obsproject.com/
- **Best for**: High-quality recordings
- **Features**: Scene management, multiple sources, streaming
- **Time to Learn**: ~15 minutes

### Option 2: ScreenFlow (Mac)
- **Download**: https://www.screenflow.com/
- **Best for**: Mac users
- **Features**: Easy to use, built-in editing

### Option 3: Camtasia (Paid but Easy)
- **Download**: https://www.techsmith.com/camtasia
- **Best for**: Beginners
- **Features**: Built-in editing, templates

### Option 4: Windows Built-in
- **Xbox Game Bar**: Press `Win + G`
- **Best for**: Quick recordings
- **Features**: Simple, no installation needed

### Option 5: Browser Extensions
- **Chrome**: Loom (https://www.loom.com/)
- **Chrome**: Screencastify
- **Best for**: Quick demos, automatic sharing

---

## 📋 Demo Script (15 Minutes)

### Part 1: Introduction (1 minute)
```
"Hello! Today I'm showing you a Spring Boot E-commerce application 
integrated with Razorpay payment gateway.

This demo includes:
- Product management
- Shopping cart
- Razorpay payment processing
- Payment verification
- Mock payment testing

Let me start by showing you the project structure."
```

### Part 2: Project Structure (2 minutes)
Show:
1. Open VS Code
2. Show folder structure
3. Highlight new Razorpay files:
   - RazorpayConfig.java
   - RazorpayService.java
   - PaymentController.java (with new endpoints)
4. Show README.md
5. Show configuration files

### Part 3: Starting the Application (2 minutes)
```powershell
# Show building the project
./mvnw clean install -DskipTests

# Wait for build to complete
# Show: BUILD SUCCESS

# Start the application
./mvnw spring-boot:run

# Show: Application started on http://localhost:8080
```

### Part 4: API Endpoints Demo (5 minutes)

#### 4.1: Create Razorpay Order
```bash
# Show using Postman or cURL
POST http://localhost:8080/api/payments/razorpay/create-order
Content-Type: application/json

{
  "orderId": "demo_order_001",
  "amount": 500.00
}

# Show response with:
# - razorpayOrderId
# - amount in paise
# - currency
# - keyId
```

#### 4.2: Mock Payment (Testing)
```bash
POST http://localhost:8080/api/payments/create
Content-Type: application/json

{
  "orderId": "demo_order_002",
  "amount": 1000.00
}

# Show PENDING status
# Wait 3 seconds
# Show automatic webhook trigger
# Show order status changes to PAID
```

#### 4.3: Payment Verification
```bash
POST http://localhost:8080/api/payments/razorpay/verify
Content-Type: application/json

{
  "razorpayOrderId": "order_xxx",
  "razorpayPaymentId": "pay_yyy",
  "razorpaySignature": "signature_zzz"
}

# Show success response
```

### Part 5: Frontend Integration (3 minutes)
Show:
1. Open HTML file showing Razorpay checkout integration
2. Show JavaScript code for payment form
3. Show payment flow diagram
4. Explain signature verification

### Part 6: Security & Features (2 minutes)
```
Key Features:
✅ HMAC SHA256 signature verification
✅ Order validation before payment
✅ Double-payment prevention
✅ Webhook handling
✅ Mock payment for testing
✅ Environment variable security

Show:
1. Code snippet of signature verification
2. Explain security measures
3. Show .gitignore protecting secrets
```

### Part 7: Closing (1 minute)
```
"This Razorpay integration provides:
- Secure payment processing
- Complete order management
- Testing capabilities with mock payments
- Production-ready code

The entire project is documented and available on GitHub.
Thanks for watching!"
```

---

## 🎬 Recording Steps

### Using OBS Studio (Recommended)

1. **Download & Install**: https://obsproject.com/download
2. **Create New Scene**:
   - Click "+" under Scenes
   - Name it "Razorpay Demo"

3. **Add Sources**:
   - Click "+" under Sources
   - Select "Screen Capture" (or "Window Capture" for specific window)
   - Select your screen/window
   - Click "OK"

4. **Set Recording Settings**:
   - File → Settings
   - Output → Recording → Set path
   - Set quality: 1080p60fps recommended
   - Click "Apply"

5. **Start Recording**:
   - Click "Start Recording" button
   - Or press keyboard shortcut (Ctrl+R)

6. **Stop Recording**:
   - Click "Stop Recording"
   - Video saved to your selected path

7. **Edit (Optional)**:
   - Use OBS's built-in editor or
   - Use DaVinci Resolve (free) or
   - Use Adobe Premiere

---

## 🎥 Simple Recording with Loom (Easiest)

1. Go to https://www.loom.com/
2. Click "Sign up free"
3. Install Chrome extension
4. Click Loom icon when ready
5. Select "Entire Screen"
6. Click "Start Recording"
7. Go through demo script
8. Click "Stop"
9. Loom automatically generates shareable link!

---

## 📹 Recording Checklist

Before you start:
- [ ] Application is running on http://localhost:8080
- [ ] MongoDB is running
- [ ] You have Postman/Insomnia open for API testing
- [ ] VS Code with project open
- [ ] Browser with documentation ready
- [ ] Audio is working (test microphone)
- [ ] Screen resolution is good (1920x1080 minimum)
- [ ] No distracting notifications enabled

During recording:
- [ ] Speak clearly and slowly
- [ ] Pause for 2-3 seconds between sections
- [ ] Point to relevant code/output
- [ ] Show errors gracefully and explain them
- [ ] Keep it under 20 minutes

---

## 📤 Uploading Your Video

### Option 1: YouTube (Best for Sharing)

1. Go to https://youtube.com
2. Click profile → Create a video
3. Upload your video file
4. Add title: "Spring Boot E-Commerce with Razorpay Integration"
5. Add description (copy from below)
6. Add tags: `razorpay`, `spring boot`, `ecommerce`, `payment`
7. Set to "Unlisted" (only shareable via link) or "Public"
8. Click Publish
9. Copy the video URL

### Option 2: Loom (Easiest)
Automatically generates link after recording!

### Option 3: Vimeo
Go to https://vimeo.com/ and upload

---

## 📝 YouTube Description Template

```
Spring Boot E-Commerce Application with Razorpay Payment Integration

This demo shows a complete Spring Boot backend application with integrated 
Razorpay payment gateway.

Topics Covered:
✅ Project structure and setup
✅ Razorpay SDK integration
✅ Payment order creation
✅ Payment verification with signature validation
✅ Mock payment testing
✅ Webhook handling
✅ Security best practices

Key Features:
- HMAC SHA256 signature verification
- Order validation and double-payment prevention
- Complete REST API for payment processing
- Mock payment mode for testing
- Comprehensive error handling

GitHub Repository:
https://github.com/rachit-suresh/simple-ecom

Technologies Used:
- Java 25
- Spring Boot 4.0.1
- MongoDB
- Razorpay Payment Gateway
- Maven

Timestamps:
0:00 - Introduction
0:45 - Project Structure
3:00 - Building & Running Application
5:00 - API Endpoints Demo
10:00 - Frontend Integration
13:00 - Security & Features
14:45 - Closing

For more information, check out the documentation in the repository!

#SpringBoot #Razorpay #Ecommerce #PaymentIntegration #Java
```

---

## 🎯 Video Demo Outline

### Recommended Duration: 15-20 minutes

```
⏱️ 0:00-1:00   Introduction & Overview
⏱️ 1:00-3:00   Project Structure & Files
⏱️ 3:00-5:00   Building & Running Application
⏱️ 5:00-7:00   API Endpoint 1: Create Order
⏱️ 7:00-9:00   API Endpoint 2: Mock Payment
⏱️ 9:00-11:00  API Endpoint 3: Verify Payment
⏱️ 11:00-13:00 Frontend Integration & Code
⏱️ 13:00-15:00 Security Features & Best Practices
⏱️ 15:00-16:00 Closing & Next Steps
```

---

## 💡 Pro Tips for Recording

1. **Close unnecessary apps** to reduce notifications
2. **Use a dark theme** in IDE (easier on eyes)
3. **Increase font size** so text is readable
4. **Move mouse slowly** so viewers can follow
5. **Pause between sections** to let viewers absorb info
6. **Highlight important code** with cursor
7. **Speak naturally** - pauses are okay
8. **Test audio** before recording full video
9. **Do a practice run** before final recording
10. **Keep background clean** and professional

---

## ✏️ Script for Voice-Over

### Introduction
```
"Hello! Today I'm demonstrating a complete Spring Boot e-commerce 
application with Razorpay payment gateway integration. 

This project showcases how to build a secure, production-ready 
payment system using modern Java technologies. Let's dive in!"
```

### Project Overview
```
"Here's our project structure. We have several key components:

1. Configuration - RazorpayConfig sets up the Razorpay client
2. Services - RazorpayService handles all payment operations
3. Controllers - Payment endpoints for creating orders and verifying payments
4. Models - Data entities for payments and orders
5. DTOs - Data transfer objects for request/response handling

All code is well-documented with comprehensive comments."
```

### Building
```
"Let's build the project using Maven. This command downloads all 
dependencies and compiles the code.

The build includes:
- Spring Boot framework
- Razorpay Java SDK
- MongoDB driver
- Testing libraries

Once complete, we're ready to run the application."
```

### Running
```
"Now we're starting the application. You can see it's running 
on port 8080 and has successfully connected to MongoDB.

The application is now ready to accept API requests."
```

### API Demo
```
"Let me demonstrate the three main endpoints:

First, we create a Razorpay order. This endpoint takes an order ID 
and amount, then creates an order on Razorpay's servers.

The response includes the Razorpay order ID and API key ID, which 
the frontend needs to display the payment form.

Next, we test the mock payment endpoint. This is useful for testing 
without actually processing payments.

You can see it immediately creates a payment with PENDING status. 
In the background, our application automatically triggers a webhook 
after 3 seconds, simulating the payment processing.

Finally, we verify a payment. This endpoint validates the payment 
signature to ensure it's authentic, then updates the order status 
to PAID if successful."
```

---

## 🎬 Editing Tips (Optional)

After recording, you can edit to make it professional:

### Cuts to Make
- Remove long pauses
- Remove typos/mistakes
- Remove unnecessary content

### Transitions to Add
- Fade to black between sections
- Fade between code snippets

### Text Overlays
- Add section titles
- Highlight key points
- Add timestamps

### Tools for Editing
- **Free**: DaVinci Resolve (https://www.davinciresolve.com/)
- **Free**: OpenShot (https://www.openshot.org/)
- **Paid**: Adobe Premiere Pro
- **Easy**: iMovie (Mac), Windows Photos (Windows)

---

## 📊 Analytics & Sharing

Once uploaded:

### For YouTube
- Enable comments for questions
- Add to playlists (Spring Boot, Razorpay, etc.)
- Share URL with your GitHub repository
- Add to README.md

### For LinkedIn
- Post video with explanation
- Tag relevant companies
- Share in developer groups

### For GitHub
- Add link in README.md under "Demo"
- Add in Discussions
- Add in Wiki

---

## 🔗 Where to Share

1. **GitHub Repository**: Add link in README.md
2. **LinkedIn**: Post with explanation
3. **Twitter/X**: Tweet about your integration
4. **Dev.to**: Write blog post with video embedded
5. **YouTube**: Upload with full documentation
6. **Portfolio**: Add to your portfolio website

---

## Example README.md Addition

```markdown
## 📹 Demo Video

Watch a complete walkthrough of the Razorpay integration:

[![Razorpay Integration Demo](https://img.youtube.com/vi/YOUR_VIDEO_ID/maxresdefault.jpg)](https://www.youtube.com/watch?v=YOUR_VIDEO_ID)

[Click here to watch the full demo](https://www.youtube.com/watch?v=YOUR_VIDEO_ID)

In this 15-minute demo, you'll see:
- ✅ Project setup and structure
- ✅ Building and running the application
- ✅ Creating payment orders
- ✅ Processing payments
- ✅ Verifying payment signatures
- ✅ Security best practices
```

---

## ⏱️ Time Estimates

| Task | Time |
|------|------|
| Watch this guide | 10 min |
| Set up recording tool | 5 min |
| Do practice run | 10 min |
| Record actual demo | 20 min |
| Edit (optional) | 30 min |
| Upload | 10 min |
| **Total** | **~85 minutes** |

---

## 🎥 Quick Start (Easiest Way)

1. Go to https://www.loom.com/
2. Sign up free
3. Install Chrome extension
4. Click record
5. Go through the demo script
6. Click stop
7. Share the link!

That's it! Loom handles everything. 🚀

---

## 🆘 Troubleshooting

### Bad Audio
- Check microphone is selected
- Test microphone volume
- Use headphones to avoid echo

### Video Too Large
- Reduce resolution in settings
- Compress after recording

### Slow Playback
- Reduce video resolution
- Close other applications

### Codec Issues
- Export in MP4 format
- Use YouTube for automatic conversion

---

## 📋 Final Checklist

Before sharing your video:
- [ ] Audio is clear
- [ ] Video is sharp (1080p minimum)
- [ ] Pacing is good (not too fast)
- [ ] All demo scenarios work
- [ ] No errors shown (or explained)
- [ ] Description is detailed
- [ ] GitHub link is in description
- [ ] Tags are relevant
- [ ] Thumbnail is clear (auto-generated is fine)

---

**Ready to Record? Let's Go! 🎬**

Pick your favorite recording tool, follow the script, and create an awesome demo!

Need help? Refer back to this guide anytime!

---

Last Updated: January 20, 2026
