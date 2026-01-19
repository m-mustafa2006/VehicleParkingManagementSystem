# Vehicle Parking Management System (VPMS)

A modern, fully-integrated desktop application for managing vehicle parking with a sleek UI, built using Java backend and HTML/CSS/JavaScript frontend packaged with Electron.

## ✨ Features

### 🚗 Core Functionality
- **Add Vehicle Entries** with 10 vehicle types and optional manual slot selection
- **Track Parked Vehicles** with real-time status updates
- **Vehicle Exit** with automatic duration calculation and billing
- **Search Vehicles** by number plate
- **View Recent Exits** (last 5 vehicles)
- **Parking Status Overview** with visual occupancy indicators
- **Waiting Queue** when parking is full

### 🎨 Modern UI/UX
- **Gradient Design** with smooth animations and hover effects
- **Visual Progress Bars** showing parking utilization
- **Responsive Layout** with modern card-based design
- **Loading States** and error handling
- **Icon Navigation** with emoji-based menu items
- **Interactive Elements** with transitions and feedback

### 🔧 Advanced Features
- **Multiple Sorting Options**: By arrival time, slot number, or vehicle number
- **Manual Slot Assignment** with availability validation
- **Real-time Dashboard** with live statistics
- **Integrated Startup** - Single command launches both backend and frontend

## 🛠️ Technology Stack

- **Backend**: Java 24 (pure Java with HttpServer, no frameworks)
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (ES6+)
- **Desktop Container**: Electron 25+
- **Data Structures**: ArrayList, LinkedList (Queue), HashSet
- **Algorithms**: Linear Search, Selection Sort (3 variants)

## 📁 Project Structure

```
VPMS2/
├── electron/
│   └── main.js              # Electron main process (auto-starts Java)
├── java/
│   ├── Vehicle.java         # Vehicle model with getters/setters
│   ├── ParkingManager.java  # Core business logic & data management
│   └── Main.java            # HTTP REST API server (port 8080)
├── web/
│   ├── index.html           # Modern dashboard with progress bars
│   ├── css/
│   │   └── style.css        # Gradient styles & animations
│   ├── js/
│   │   └── common.js        # API utilities & helpers
│   └── pages/
│       ├── add-vehicle.html     # Vehicle entry form
│       ├── active-vehicles.html # Sortable vehicle list
│       ├── exit-vehicle.html    # Vehicle exit interface
│       ├── search.html          # Vehicle search
│       ├── recent-exits.html    # Exit history
│       └── parking-status.html  # Detailed status
├── bin/                       # Compiled Java classes (auto-generated)
├── package.json               # Electron config & scripts
└── README.md                  # This file
```

## 🚀 Quick Start

### Prerequisites
- **Java 24** (or compatible JDK)
- **Node.js** and **npm**

### One-Command Launch
```bash
npm start
```
This automatically:
1. Compiles Java source code
2. Starts the HTTP server on port 8080
3. Launches the Electron desktop application

### Manual Setup (Alternative)
```bash
# Compile Java
javac -d bin java/*.java

# Start Java server
java -cp bin Main

# In new terminal, start Electron
npm start
```

## 📊 Usage Guide

### Dashboard
- View real-time parking statistics
- Occupancy progress bar with percentage
- Quick access to all features

### Adding Vehicles
- Select from 10 vehicle types: Car, Bike, Motorcycle, Scooter, Van, Bus, Truck, Bicycle, Electric Vehicle, Other
- Optional: Specify slot number (1-10) - system validates availability
- Automatic timestamp recording

### Managing Vehicles
- **Sort Options**: Arrival time, slot number, vehicle number (alphabetical)
- **Exit Vehicles**: Automatic duration calculation
- **Search**: Find vehicles by number plate
- **History**: View last 5 exited vehicles

## 🔌 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/status` | Parking overview (total, occupied, available, waiting) |
| POST | `/add` | Add vehicle (vehicleNumber, vehicleType, slotNumber?) |
| GET | `/active?sort=arrival/slot/vehicle` | List parked vehicles with sorting |
| POST | `/exit` | Exit vehicle by number |
| GET | `/search?vehicleNumber=X` | Search specific vehicle |
| GET | `/recent` | Last 5 exited vehicles |

## 💾 Data Management

- **In-Memory Storage**: No database required
- **Thread-Safe**: Single-threaded HTTP server
- **Data Persistence**: While server runs
- **Reset**: Restart Java server to clear data

## 🎯 Key Classes

### Vehicle.java
```java
public class Vehicle {
    private String vehicleNumber, vehicleType;
    private int slotNumber;
    private long arrivalTime, exitTime, parkingDuration;
    // Getters, setters, toString()
}
```

### ParkingManager.java
```java
public class ParkingManager {
    private ArrayList<Vehicle> parkedVehicles;
    private ArrayList<Vehicle> recentExits;
    private Queue<Vehicle> waitingQueue;
    
    // Core methods: addVehicle, removeVehicle, searchVehicle
    // Sorting: sortByArrivalTime, sortBySlotNumber, sortByVehicleNumber
    // Utilities: assignSlot, assignSpecificSlot
}
```

### Main.java
```java
public class Main {
    private static ParkingManager pm = new ParkingManager(10);
    // HTTP server setup with context handlers
}
```

## 🎨 UI Highlights

- **Modern Design**: CSS gradients, shadows, and animations
- **Interactive Elements**: Hover effects and transitions
- **Visual Feedback**: Loading states and error messages
- **Responsive Cards**: Clean, card-based layout
- **Progress Indicators**: Occupancy visualization
- **Icon Integration**: Emoji-based navigation

## 📝 Notes

- **Educational Focus**: Clean, readable code for university projects
- **No External Dependencies**: Pure Java and web technologies
- **Cross-Platform**: Works on Windows, macOS, Linux
- **Production Ready**: Error handling and validation included
- **Extensible**: Easy to add features like user authentication or database

## 🤝 Contributing

Feel free to enhance the system with:
- Database integration
- User authentication
- Advanced reporting
- Mobile app version
- Real-time notifications

---

**Built with ❤️ for efficient parking management**