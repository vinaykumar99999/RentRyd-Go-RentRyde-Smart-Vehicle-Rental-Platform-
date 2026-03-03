import React from 'react';
import { Link } from 'react-router-dom';

const Landing = () => {
  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-500 to-blue-700 flex items-center justify-center p-4">
      <div className="max-w-2xl w-full text-white text-center">
        <h1 className="text-5xl font-bold mb-4">Vehicle Rental System</h1>
        <p className="text-xl mb-8 text-blue-100">Book your perfect vehicle today</p>
        
        <div className="bg-white bg-opacity-20 backdrop-blur-lg rounded-lg p-8 mb-8">
          <p className="text-lg mb-6">Welcome to our vehicle rental platform. Browse our collection of vehicles and book your next adventure.</p>
          
          <div className="space-y-4">
            <Link 
              to="/vehicles" 
              className="block bg-white text-blue-600 hover:bg-blue-50 py-3 rounded-lg font-bold transition"
            >
              Browse Vehicles
            </Link>
            <Link 
              to="/login" 
              className="block bg-blue-600 text-white hover:bg-blue-800 py-3 rounded-lg font-bold transition border-2 border-white"
            >
              Login
            </Link>
            <Link 
              to="/register" 
              className="block bg-transparent text-white hover:bg-white hover:bg-opacity-10 py-3 rounded-lg font-bold transition border-2 border-white"
            >
              Register
            </Link>
          </div>
        </div>

        <div className="bg-white bg-opacity-10 rounded-lg p-6">
          <h2 className="text-2xl font-bold mb-4">Why Choose Us?</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-left">
            <div>
              <h3 className="font-bold mb-2">Wide Selection</h3>
              <p className="text-sm text-blue-100">Choose from our extensive fleet of vehicles</p>
            </div>
            <div>
              <h3 className="font-bold mb-2">Best Prices</h3>
              <p className="text-sm text-blue-100">Competitive rates and special offers</p>
            </div>
            <div>
              <h3 className="font-bold mb-2">Easy Booking</h3>
              <p className="text-sm text-blue-100">Simple and secure booking process</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Landing;
