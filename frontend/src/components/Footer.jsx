import React from 'react';

const Footer = () => {
  return (
    <footer className="bg-gray-800 text-white mt-12 py-8">
      <div className="max-w-7xl mx-auto px-4">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div>
            <h3 className="text-lg font-bold mb-4">VehicleRental</h3>
            <p className="text-gray-400">Your trusted vehicle rental partner</p>
          </div>
          <div>
            <h4 className="font-bold mb-4">Quick Links</h4>
            <ul className="text-gray-400 space-y-2">
              <li><a href="/" className="hover:text-white">Home</a></li>
              <li><a href="/vehicles" className="hover:text-white">Vehicles</a></li>
              <li><a href="/about" className="hover:text-white">About</a></li>
            </ul>
          </div>
          <div>
            <h4 className="font-bold mb-4">Support</h4>
            <ul className="text-gray-400 space-y-2">
              <li><a href="/contact" className="hover:text-white">Contact Us</a></li>
              <li><a href="/faq" className="hover:text-white">FAQ</a></li>
              <li><a href="/terms" className="hover:text-white">Terms</a></li>
            </ul>
          </div>
          <div>
            <h4 className="font-bold mb-4">Contact</h4>
            <p className="text-gray-400">Email: info@vehiclerental.com</p>
            <p className="text-gray-400">Phone: +1-800-123-4567</p>
          </div>
        </div>
        <hr className="my-8 border-gray-700" />
        <div className="text-center text-gray-400">
          <p>&copy; 2024 VehicleRental System. All rights reserved.</p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
