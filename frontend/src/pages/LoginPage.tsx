import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../services/api';
import { useAuth } from '../context/AuthContext';
import type { Role } from '../types';

export const LoginPage: React.FC = () => {
  const { setSession } = useAuth();
  const navigate = useNavigate();
  const [isRegister, setIsRegister] = useState(false);
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('alice@sems.io');
  const [password, setPassword] = useState('Password@123');
  const [role, setRole] = useState<Role>('ATTENDEE');
  const [organizationName, setOrganizationName] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const authUser = isRegister
        ? await authApi.register({
            fullName,
            email,
            password,
            role,
            organizationName: role === 'ORGANIZER' ? organizationName : undefined,
            interests: ['AI', 'Workshop', 'Java'],
          })
        : await authApi.login(email, password);
      setSession(authUser);
      if (authUser.role === 'ADMIN') navigate('/admin');
      else if (authUser.role === 'ORGANIZER') navigate('/organizer');
      else navigate('/');
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Authentication failed';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (demoEmail: string) => {
    setIsRegister(false);
    setEmail(demoEmail);
    setPassword('Password@123');
  };

  return (
    <div className="mx-auto flex max-w-md flex-col justify-center px-4 py-12">
      <div className="rounded-2xl border border-slate-200 bg-white p-7 shadow-sm">
        <h1 className="text-2xl font-bold text-[#111827]">
          {isRegister ? 'Create SEMS Account' : 'Sign In to SEMS'}
        </h1>

        {!isRegister && (
          <div className="mt-3 flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => fillDemo('alice@sems.io')}
              className="rounded-lg bg-[#F59E0B] px-2.5 py-1 text-xs font-bold text-[#111827]"
            >
              Demo Attendee
            </button>
            <button
              type="button"
              onClick={() => fillDemo('organizer@sems.io')}
              className="rounded-lg bg-[#4F46E5] px-2.5 py-1 text-xs font-semibold text-white"
            >
              Demo Organizer
            </button>
            <button
              type="button"
              onClick={() => fillDemo('admin@sems.io')}
              className="rounded-lg bg-[#111827] px-2.5 py-1 text-xs font-semibold text-white"
            >
              Demo Admin
            </button>
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-5 space-y-4">
          {isRegister && (
            <>
              <div>
                <label className="block text-xs font-semibold text-slate-600">Full Name</label>
                <input
                  required
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600">Role</label>
                <select
                  value={role}
                  onChange={(e) => setRole(e.target.value as Role)}
                  className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
                >
                  <option value="ATTENDEE">Attendee</option>
                  <option value="ORGANIZER">Organizer</option>
                </select>
              </div>

              {role === 'ORGANIZER' && (
                <div>
                  <label className="block text-xs font-semibold text-slate-600">
                    Organization Name
                  </label>
                  <input
                    required
                    value={organizationName}
                    onChange={(e) => setOrganizationName(e.target.value)}
                    className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
                  />
                </div>
              )}
            </>
          )}

          <div>
            <label className="block text-xs font-semibold text-slate-600">Email</label>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-600">Password</label>
            <input
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
            />
          </div>

          {error && <p className="rounded-lg bg-red-50 p-2.5 text-xs font-medium text-[#DC2626]">{error}</p>}

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-xl bg-[#4F46E5] py-2.5 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-60"
          >
            {loading ? 'Please wait...' : isRegister ? 'Register Account' : 'Sign In'}
          </button>
        </form>

        <button
          onClick={() => setIsRegister(!isRegister)}
          className="mt-4 w-full text-center text-xs font-semibold text-[#4F46E5] hover:underline"
        >
          {isRegister ? 'Already have an account? Sign in' : "Don't have an account? Register"}
        </button>
      </div>
    </div>
  );
};
