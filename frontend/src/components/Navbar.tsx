import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { CalendarCheck, LayoutDashboard, LogOut, ShieldCheck, Ticket, UserCircle2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const Navbar: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="sticky top-0 z-30 bg-[#4F46E5] text-white shadow-md">
      <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
        <Link to="/" className="flex items-center gap-2 text-lg font-bold text-white">
          <CalendarCheck className="h-6 w-6 text-[#F59E0B]" />
          <span>SEMS</span>
          <span className="hidden rounded-full bg-white/15 px-2.5 py-0.5 text-xs font-medium text-white sm:inline">
            Smart Events
          </span>
        </Link>

        <nav className="flex items-center gap-4 text-sm font-medium">
          <Link to="/" className="text-white/90 transition hover:text-[#F59E0B]">
            Explore
          </Link>

          {user && (
            <Link to="/bookings" className="flex items-center gap-1 text-white/90 transition hover:text-[#F59E0B]">
              <Ticket className="h-4 w-4" />
              <span>My Tickets</span>
            </Link>
          )}

          {(user?.role === 'ORGANIZER' || user?.role === 'ADMIN') && (
            <Link to="/organizer" className="flex items-center gap-1 text-white/90 transition hover:text-[#F59E0B]">
              <LayoutDashboard className="h-4 w-4" />
              <span>Organizer Hub</span>
            </Link>
          )}

          {user?.role === 'ADMIN' && (
            <Link to="/admin" className="flex items-center gap-1 text-white/90 transition hover:text-[#F59E0B]">
              <ShieldCheck className="h-4 w-4" />
              <span>Admin Console</span>
            </Link>
          )}

          {user ? (
            <div className="flex items-center gap-3 border-l border-white/25 pl-3">
              <div className="hidden text-right sm:block">
                <div className="text-xs font-semibold text-white">{user.fullName}</div>
                <div className="text-[11px] text-indigo-100">{user.role}</div>
              </div>
              <button
                onClick={handleLogout}
                className="flex items-center gap-1 rounded-lg bg-white/15 px-2.5 py-1.5 text-xs font-semibold text-white transition hover:bg-white/25"
              >
                <LogOut className="h-3.5 w-3.5" />
                <span>Logout</span>
              </button>
            </div>
          ) : (
            <Link
              to="/login"
              className="flex items-center gap-1.5 rounded-lg bg-[#F59E0B] px-3.5 py-1.5 text-xs font-bold text-[#111827] transition hover:bg-amber-400"
            >
              <UserCircle2 className="h-4 w-4" />
              <span>Sign In</span>
            </Link>
          )}
        </nav>
      </div>
    </header>
  );
};
