import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

const AdminLogin = () => {
  const navigate = useNavigate();

  useEffect(() => {
    // Redirect to main login page - it handles admin login automatically
    navigate('/login', { state: { isAdmin: true } });
  }, [navigate]);

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-600 via-indigo-600 to-purple-700 flex items-center justify-center p-4">
      <div className="text-center">
        <div className="inline-flex items-center justify-center w-20 h-20 bg-white/20 backdrop-blur-sm rounded-2xl mb-4">
          <span className="text-4xl">🔄</span>
        </div>
        <h1 className="text-2xl font-bold text-white">Redirecting to Admin Login...</h1>
      </div>
    </div>
  );
};

export default AdminLogin;
