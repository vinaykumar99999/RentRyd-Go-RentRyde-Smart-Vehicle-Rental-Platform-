import React from 'react';
import { Link } from 'react-router-dom';
import { authService } from '../services/auth';

const Home = () => {
  const isAuthenticated = authService.isAuthenticated();

  return (
    <div className="min-h-screen bg-gradient-to-b from-blue-50 to-gray-50">
      {/* Hero Section */}
      <div className="max-w-7xl mx-auto px-4 py-16">
        <div className="text-center">
          <h1 className="text-5xl font-bold text-blue-600 mb-4">
            Welcome to VehicleRental
          </h1>
          <p className="text-xl text-gray-600 mb-8">
            Rent the perfect vehicle for your journey
          </p>
          
          {!isAuthenticated ? (
            <div className="flex gap-4 justify-center">
              <Link
                to="/login"
                className="btn-primary text-lg"
              >
                Login
              </Link>
              <Link
                to="/register"
                className="px-6 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 font-medium text-lg"
              >
                Register
              </Link>
            </div>
          ) : (
            <Link
              to="/vehicles"
              className="btn-primary text-lg inline-block"
            >
              Browse Vehicles
            </Link>
          )}
        </div>

        {/* Features Section */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8 mt-16">
          <div className="card text-center">
            <div className="text-4xl mb-4">🚗</div>
            <h3 className="text-xl font-bold mb-2">Wide Selection</h3>
            <p className="text-gray-600">
              Choose from our extensive fleet of well-maintained vehicles
            </p>
          </div>

          <div className="card text-center">
            <div className="text-4xl mb-4">💰</div>
            <h3 className="text-xl font-bold mb-2">Affordable Prices</h3>
            <p className="text-gray-600">
              Competitive rates with no hidden charges, transparent pricing
            </p>
          </div>

          <div className="card text-center">
            <div className="text-4xl mb-4">⚡</div>
            <h3 className="text-xl font-bold mb-2">Easy Booking</h3>
            <p className="text-gray-600">
              Quick and hassle-free booking process, instant confirmation
            </p>
          </div>
        </div>

        {/* CTA Section */}
        <div className="mt-16 bg-blue-600 text-white rounded-lg p-12 text-center">
          <h2 className="text-3xl font-bold mb-4">Ready to Hit the Road?</h2>
          <p className="text-lg mb-6">
            Browse our collection and book your perfect vehicle today
          </p>
          {isAuthenticated && (
            <Link
              to="/vehicles"
              className="inline-block px-8 py-3 bg-white text-blue-600 rounded-lg hover:bg-gray-100 font-bold text-lg"
            >
              View Vehicles
            </Link>
          )}
        </div>
      </div>
    </div>
  );
};

export default Home;
