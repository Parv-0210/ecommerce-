# GitHub Setup Guide - Razorpay E-Commerce Integration

This guide walks you through pushing your Razorpay-integrated e-commerce project to GitHub.

## Step 1: Create a New Repository on GitHub

1. Go to [GitHub.com](https://github.com)
2. Sign in to your account (create one if you don't have it)
3. Click the **+** icon in the top right → **New repository**
4. Fill in the details:
   - **Repository name**: `ecommerce` (or your preferred name)
   - **Description**: "E-commerce backend with Razorpay payment integration"
   - **Visibility**: Public (for sharing) or Private (for personal use)
   - **Initialize with**: Don't select anything (we'll push existing code)

5. Click **Create repository**

6. Copy the HTTPS URL that appears (looks like: `https://github.com/yourusername/ecommerce.git`)

## Step 2: Update Local Git Configuration

Configure your Git with your GitHub credentials:

```powershell
# Set your GitHub username
git config --global user.name "Your Name"

# Set your GitHub email
git config --global user.email "your.email@github.com"

# View configuration to verify
git config --global --list
```

## Step 3: Update Remote Repository

Since git is already initialized locally, update the remote to point to your new GitHub repo:

```powershell
# Remove existing remote (if pointing to different repo)
git remote remove origin

# Add new remote pointing to your GitHub repository
git remote add origin https://github.com/yourusername/ecommerce.git

# Verify the remote was added
git remote -v
```

Expected output:
```
origin  https://github.com/yourusername/ecommerce.git (fetch)
origin  https://github.com/yourusername/ecommerce.git (push)
```

## Step 4: Stage and Commit Changes

Add all the new files and changes to git:

```powershell
# Stage all changes
git add .

# Verify what will be committed
git status

# Commit with a descriptive message
git commit -m "feat: integrate Razorpay payment gateway

- Added Razorpay SDK dependency
- Created RazorpayConfig for client initialization
- Implemented RazorpayService for payment operations
- Added payment creation and verification endpoints
- Implemented payment signature verification
- Added webhook handler for payment events
- Included comprehensive documentation
- Humanized code comments for clarity"
```

## Step 5: Push to GitHub

Push your code to the GitHub repository:

```powershell
# Push to main branch
git push -u origin main

# Or if your default branch is different (e.g., master):
# git push -u origin master
```

You'll be prompted to authenticate:
- **Username**: Your GitHub username
- **Password**: Use a Personal Access Token (see below)

### Generate Personal Access Token (Recommended)

Instead of using your GitHub password:

1. Go to GitHub → Settings → Developer settings → Personal access tokens
2. Click **Generate new token**
3. Give it a name: "ecommerce-push"
4. Select scopes:
   - ✅ repo (Full control of private repositories)
   - ✅ workflow (Update GitHub Action workflows)
5. Click **Generate token**
6. Copy the token and paste when prompted for password

## Step 6: Verify on GitHub

1. Go to your repository on GitHub: `https://github.com/yourusername/ecommerce`
2. Verify all files are present:
   - ✅ Source code in `src/`
   - ✅ `pom.xml`
   - ✅ `README.md`
   - ✅ `RAZORPAY_INTEGRATION.md`
   - ✅ `FINAL_SETUP_GUIDE.md`
   - ✅ `CODE_REVIEW_REPORT.md`
   - ✅ `.gitignore`

3. Check the commit history: Click on "X commits" to see all commits

## Step 7: Common Git Operations

### View Commit History
```powershell
git log --oneline
```

### Create a New Branch for Features
```powershell
git checkout -b feature/your-feature-name
# Make changes...
git add .
git commit -m "feat: describe your feature"
git push origin feature/your-feature-name
```

### Pull Latest Changes (if working with team)
```powershell
git pull origin main
```

### Undo Last Commit (before pushing)
```powershell
git reset --soft HEAD~1
git reset --hard HEAD~1  # WARNING: Deletes all changes
```

## Troubleshooting

### Issue: Authentication Failed
**Solution**: Use Personal Access Token instead of password, or use SSH keys

### Issue: "origin already exists"
**Solution**: 
```powershell
git remote remove origin
git remote add origin https://github.com/yourusername/ecommerce.git
```

### Issue: "Permission denied (publickey)"
**Solution**: Generate SSH keys or use HTTPS with Personal Access Token

```powershell
# Generate SSH key
ssh-keygen -t ed25519 -C "your.email@github.com"
# Then add to GitHub → Settings → SSH and GPG keys
```

### Issue: Large files can't be pushed
**Solution**: Files are being ignored by `.gitignore` (this is good!)

## GitHub Features to Use

### 1. GitHub Pages (Optional - Host your docs)
Settings → Pages → Source: main branch → /docs folder

### 2. Issues (For bug tracking)
Click **Issues** tab → **New issue** → Describe problem

### 3. Discussions (For team communication)
Click **Discussions** tab → Start a discussion

### 4. Wiki (For additional documentation)
Click **Wiki** tab → Add pages for setup, troubleshooting, etc.

## Next Steps

1. ✅ Push code to GitHub
2. 📋 Add GitHub Issues for any missing features
3. 🔐 Enable branch protection rules
   - Settings → Branches → Add rule
   - Require pull request reviews
   - Require status checks to pass
4. 📝 Create GitHub Projects for task tracking
5. 🚀 Set up CI/CD (GitHub Actions) for automated testing

## GitHub Actions CI/CD (Optional)

Create `.github/workflows/build.yml`:

```yaml
name: Build and Test

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
    - name: Build with Maven
      run: mvn clean install -DskipTests
```

## Useful GitHub Links

- Your repository: `https://github.com/yourusername/ecommerce`
- Pull requests: `https://github.com/yourusername/ecommerce/pulls`
- Issues: `https://github.com/yourusername/ecommerce/issues`
- Settings: `https://github.com/yourusername/ecommerce/settings`
- Actions: `https://github.com/yourusername/ecommerce/actions`

## Tips for GitHub

1. **Write good commit messages**: Clear, concise, descriptive
2. **Keep commits atomic**: One feature per commit
3. **Use branches**: main for production, develop for development
4. **Document everything**: Update README when adding features
5. **Review code**: Use pull requests even for solo projects
6. **Tag releases**: `git tag -a v1.0.0 -m "Release version 1.0.0"`

## Example Commit Messages

```
feat: add payment webhook handler
fix: correct signature verification logic
docs: update README with new endpoints
chore: update dependencies
test: add payment service tests
refactor: simplify payment processing logic
```

---

**Your GitHub repository is now ready! 🎉**

You can share the repository URL with collaborators, teammates, or the community.

Happy coding! 🚀
