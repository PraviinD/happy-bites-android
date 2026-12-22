# Happy Bites - Android Bakery Ordering Application

Happy Bites is a native Android bakery ordering application originally developed as an academic project at the Sri Lanka Institute of Information Technology (SLIIT), later restored and modernized for my software development portfolio.

The application provides a complete customer ordering experience, including product browsing, shopping cart management, Firebase authentication, order history, and automated PDF receipts.

## Features

- Customer registration and login
- Password recovery
- Product browsing and search
- Promotional banners
- Shopping cart and quantity management
- Automatic tax and delivery calculations
- Order placement and personal order history
- Automated PDF order receipts
- Customer feedback and ratings
- Customer profile management
- Account-specific cart storage
- Offline demonstration mode
- Firebase Realtime Database integration

## Technologies

| Technology | Purpose |
|---|---|
| Java | Application logic |
| XML | Native Android user interface |
| Firebase Authentication | Customer authentication |
| Firebase Realtime Database | Cloud data storage |
| Android SDK | Native mobile development |
| Gradle 8.9 | Build automation |
| Android Gradle Plugin 8.7.3 | Android build configuration |
| Gson | Data serialization |
| Glide | Image loading |
| Android PdfDocument | PDF receipt generation |
| MediaStore | Saving receipts to Downloads |

## Application Architecture

The online and offline builds share the original Java source code and XML layouts.

- `app/` - Shared application source and legacy build
- `offline/` - Standalone demonstration build
- `online/` - Firebase-connected application
- `tests/` - Order calculations, layout and database rule tests
- `database.rules.json` - Firebase database security rules

## Screenshots

### Authentication

| Welcome | Login | Registration |
| :---: | :---: | :---: |
| <img src="screenshots/welcome.png" width="230"> | <img src="screenshots/login.png" width="230"> | <img src="screenshots/signup.png" width="230"> |

### Shopping Experience

| Dashboard | Product Details | Shopping Cart |
| :---: | :---: | :---: |
| <img src="screenshots/dashboard.png" width="230"> | <img src="screenshots/product-details.png" width="230"> | <img src="screenshots/cart.png" width="230"> |

### Customer Management

| Order History | Profile | Feedback |
| :---: | :---: | :---: |
| <img src="screenshots/orders.png" width="230"> | <img src="screenshots/profile.png" width="230"> | <img src="screenshots/feedback.png" width="230"> |

### Additional Screens

| Application Introduction | Customer Rating |
| :---: | :---: |
| <img src="screenshots/intro.png" width="230"> | <img src="screenshots/rating.png" width="230"> |

## Demonstration Video

Coming soon.

## Development Requirements

- JDK 17 or 21
- Android SDK Platform 35
- Android Build Tools 35.0.0
- Android Studio or Visual Studio Code
- Android emulator or physical Android device

## Running the Offline Version

The offline version does not require a Firebase account or configuration.

From the project root, run:

```powershell
cd offline
.\gradlew.bat installDebug
```

Launch Happy Bites on your Android device or emulator and enter the offline demonstration mode.

## Running the Online Version

1. Create your own Firebase project.
2. Register an Android application with the package name `com.example.project`.
3. Enable Email/Password authentication.
4. Create a Firebase Realtime Database.
5. Review and publish the supplied database security rules to your test database.
6. Configure sample FoodItems and Promotions records.
7. Download your Firebase Android configuration file.
8. Place `google-services.json` inside `online/app/`.

From the project root, run:

```powershell
cd online
.\gradlew.bat installDebug
```

Firebase configuration files and local development settings are excluded from version control.

### Sample Database Catalog

```json
{
  "FoodItems": {
    "cake": {
      "foodName": "Wedding Cake",
      "foodPrice": "4000",
      "foodDesc": "Celebration cake",
      "foodImgLink": "wedding"
    },
    "cup": {
      "foodName": "Cupcakes",
      "foodPrice": "650",
      "foodDesc": "Vanilla cupcakes",
      "foodImgLink": "cupcakes"
    }
  },
  "Promotions": {
    "one": {
      "text1": "Happy Bites",
      "text2": "Fresh cakes"
    }
  }
}
```

## Security

- Firebase Authentication for customer accounts
- User-specific profile and order access rules
- Account-specific shopping cart storage
- Database validation rules
- Password masking
- Exclusion of private configuration files from Git
- Order confirmation before clearing the shopping cart

## Restoration and Modernization

The restoration focused on preserving the original native Android application while improving functionality, reliability and compatibility with modern development environments.

Improvements include:

- Modern Gradle build configurations
- Separate online and offline application builds
- Improved cart and checkout functionality
- Corrected product loading and search
- Customer-specific order history
- Improved profile management
- Automated PDF receipt generation
- Improved navigation and error handling
- Firebase database access restrictions

## Testing

The application was built, installed and manually tested using a Pixel 9a Android emulator running Android 16.

Additional order calculation, layout and Firebase security rule tests are included in the repository.

## Project Limitations

This application is an academic and portfolio demonstration. It does not implement real payment processing or commercial order fulfilment. Pricing is calculated on the client and would require trusted server-side validation for production use.

## Developer

Praveen Dhanaraj

Computer Science - Memorial University of Newfoundland, Canada

Originally developed as a student project at SLIIT.

## Acknowledgements

This project preserves the original academic application's design and source structure. Original team contributions and third-party assets remain subject to their respective ownership and permissions.

