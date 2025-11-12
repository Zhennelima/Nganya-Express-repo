# NganyaExpress 🚌

A modern Android app that improves commuter convenience by providing reliable real-time information on matatu routes, availability, and expected arrival times.

## 🚀 Features

### 🏠 **Home Screen**
- Welcome dashboard with quick actions
- Popular and recent routes
- Real-time updates indicator
- Quick search functionality

### 🛣️ **Route Management**
- Browse all available matatu routes
- Search routes by destination, route number, or stop
- Detailed route information including:
  - Start and end points
  - Estimated duration
  - Fare information
  - Operating hours
  - Frequency between matatus

### 📍 **Real-time Tracking**
- Live matatu locations and movement
- Real-time speed and direction tracking
- Passenger capacity information
- Stop selection and arrival predictions
- Visual route progression

### ⭐ **Favorites & History**
- Save favorite routes for quick access
- View recent routes
- Quick actions to manage favorites

### ⚙️ **Settings & Preferences**
- Notification preferences
- Location services control
- Dark mode toggle
- Auto-refresh settings
- Privacy and data management

## 🏗️ **Architecture**

### **Data Models**
- `Matatu`: Vehicle information with capacity and availability
- `Route`: Complete route details with stops and schedule
- `MatatuLocation`: Real-time GPS coordinates and movement data
- `ArrivalPrediction`: Estimated arrival times with confidence levels
- `UserFavorite`: Saved routes and stops

### **Repository Pattern**
- `MatatuRepository`: Centralized data management
- Mock data for demonstration
- Real-time updates simulation
- Search and filtering capabilities

### **Modern Android Architecture**
- **Jetpack Compose** for modern UI
- **Material 3** design system
- **Navigation Component** for screen management
- **Coroutines** for asynchronous operations
- **State Management** with Compose state

## 🎨 **UI/UX Features**

### **Material 3 Design**
- Dynamic theming (Android 12+)
- Dark/light mode support
- Consistent color palette
- Modern typography

### **User Experience**
- Intuitive bottom navigation
- Card-based information display
- Real-time status indicators
- Smooth animations and transitions
- Accessibility support

## 📱 **Screens**

1. **Home**: Dashboard with quick actions and popular routes
2. **Routes**: Browse and search all available routes
3. **Tracking**: Real-time matatu tracking with stop selection
4. **Favorites**: Saved routes and recent history
5. **Settings**: App preferences and configuration

## 🔧 **Technical Implementation**

### **Dependencies**
- Navigation Compose
- ViewModel Compose
- Coroutines
- Google Play Services (Location, Maps)
- Accompanist Permissions

### **Permissions**
- Fine and coarse location access
- Background location (for continuous tracking)
- Internet and network state
- Post notifications

### **Mock Data**
- 3 sample routes with realistic data
- Simulated matatu movement
- Real-time location updates
- Arrival time predictions

## 🚀 **Getting Started**

1. Clone the repository
2. Open in Android Studio
3. Sync project with Gradle files
4. Run on Android device or emulator

## 🎯 **Key Benefits**

- **Reduced Waiting Time**: Real-time tracking helps users time their arrival
- **Better Planning**: Route information and schedules improve trip planning
- **User-Friendly**: Intuitive interface designed for all users
- **Offline Capable**: Core functionality works without constant internet
- **Privacy Focused**: Minimal data collection, user-controlled permissions

## 🔮 **Future Enhancements**

- Integration with real matatu tracking systems
- Push notifications for arrival alerts
- Offline route maps
- Social features (route sharing, reviews)
- Payment integration
- Multi-language support

## 📄 **License**

This project is part of the NganyaExpress initiative to improve public transportation in Kenya.

---

**NganyaExpress** - Making your commute easier! 🚌✨
