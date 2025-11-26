# AIS Dark Vessel Tracker - Frontend

React-based frontend for the AIS Dark Vessel Tracker maritime surveillance system.

## Features

- **Authentication**: JWT-based login system
- **Map View**: Real-time vessel positions on interactive map
- **Vessel Management**: Browse and search vessels with pagination
- **Alerts Dashboard**: View and acknowledge high-risk alerts
- **Analytics**: Monthly statistics and data export
- **System Health**: Real-time system metrics and health status

## Prerequisites

- Node.js 16+ and npm
- Backend API running on http://localhost:8080

## Installation

```bash
npm install
```

## Running the Application

```bash
npm start
```

The application will start on http://localhost:3000

## Building for Production

```bash
npm run build
```

## Environment Variables

Create a `.env` file in the frontend directory:

```
REACT_APP_API_URL=http://localhost:8080/api
PORT=3000
```

## Project Structure

```
src/
├── components/       # Reusable components
├── context/         # React context providers
├── pages/           # Page components
├── services/        # API service layer
├── App.tsx          # Main application component
└── index.tsx        # Application entry point
```

## Default Login

For testing, you'll need to create a user in the backend first. Use the backend API to create an admin user.

## Technologies

- React 18
- TypeScript
- React Router
- Axios
- Leaflet (maps)
- Recharts (analytics)
