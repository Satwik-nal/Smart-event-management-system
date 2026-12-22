import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../services/api';
import { useAuth } from '../context/AuthContext';
import type { Role } from '../types';

function validateIndianPhone(raw: string): { valid: boolean; normalized: string; message: string } {
  const trimmed = raw.trim();
  if (!trimmed) {
    return { valid: false, normalized: '', message: 'Phone number is required.' };
  }
  if (trimmed.startsWith('+') && !trimmed.startsWith('+91')) {
    return {
      valid: false,
      normalized: '',
      message: 'Only Indian phone numbers (+91) with 10 digits are allowed.',
    };
  }

  let local = trimmed;
  if (local.startsWith('+91')) {
    local = local.slice(3).replace(/^[\s-]+/, '');
  }

  if (!/^\d+$/.test(local)) {
    return {
      valid: false,
      normalized: '',
      message: 'Phone number must contain digits only (10 digits, Indian mobile).',
    };
  }
  if (local.length !== 10) {
    return {
      valid: false,
      normalized: '',
      message: `Phone number must be exactly 10 digits (entered ${local.length}).`,
    };
  }
  if (!/^[6-9]\d{9}$/.test(local)) {
    return {
      valid: false,
      normalized: '',
      message: 'Invalid Indian mobile number. Must start with 6, 7, 8, or 9.',
    };
  }
  return { valid: true, normalized: `+91-${local}`, message: '' };
}

export const LoginPage: React.FC = () => {
  const { setSession } = useAuth();
  const navigate = useNavigate();
  const [isRegister, setIsRegister] = useState(false);
  const [selectedRole, setSelectedRole] = useState<Role | null>(null);
  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [phoneError, setPhoneError] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<Role>('ATTENDEE');
  const [organizationName, setOrganizationName] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const completeLogin = (authUser: Awaited<ReturnType<typeof authApi.login>>) => {
    setEmail('');
    setPassword('');
    setPhone('');
    setPhoneError('');
    setSession(authUser);
    if (authUser.role === 'ADMIN') navigate('/admin');
    else if (authUser.role === 'ORGANIZER') navigate('/organizer');
    else navigate('/');
  };

  const handlePhoneChange = (value: string) => {
    setPhone(value);
    if (!value.trim()) {
      setPhoneError('');
      return;
    }
    const check = validateIndianPhone(value);
    setPhoneError(check.valid ? '' : check.message);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    const phoneCheck = validateIndianPhone(phone);
    if (!phoneCheck.valid) {
      setPhoneError(phoneCheck.message);
      return;
    }

    setLoading(true);
    try {
      const authUser = isRegister
        ? await authApi.register({
            fullName,
            email,
            password,
            phone: phoneCheck.normalized,
            role,
            organizationName: role === 'ORGANIZER' ? organizationName : undefined,
            interests: ['AI', 'Workshop', 'Java'],
          })
        : await authApi.login(email, password, phoneCheck.normalized);
      completeLogin(authUser);
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'This email is not registered. Please sign up first to login.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const selectLoginRole = (loginRole: Role) => {
    setIsRegister(false);
    setSelectedRole(loginRole);
    setEmail('');
    setPassword('');
    setPhone('');
    setPhoneError('');
    setError('');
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
              onClick={() => selectLoginRole('ATTENDEE')}
              className={`rounded-lg bg-[#F59E0B] px-2.5 py-1 text-xs font-bold text-[#111827] transition ${
                selectedRole === 'ATTENDEE' ? 'ring-2 ring-[#111827] ring-offset-1' : 'opacity-90 hover:opacity-100'
              }`}
            >
              Demo Attendee
            </button>
            <button
              type="button"
              onClick={() => selectLoginRole('ORGANIZER')}
              className={`rounded-lg bg-[#4F46E5] px-2.5 py-1 text-xs font-semibold text-white transition ${
                selectedRole === 'ORGANIZER' ? 'ring-2 ring-[#111827] ring-offset-1' : 'opacity-90 hover:opacity-100'
              }`}
            >
              Demo Organizer
            </button>
            <button
              type="button"
              onClick={() => selectLoginRole('ADMIN')}
              className={`rounded-lg bg-[#111827] px-2.5 py-1 text-xs font-semibold text-white transition ${
                selectedRole === 'ADMIN' ? 'ring-2 ring-[#F59E0B] ring-offset-1' : 'opacity-90 hover:opacity-100'
              }`}
            >
              Demo Admin
            </button>
          </div>
        )}

        <form onSubmit={handleSubmit} autoComplete="off" className="mt-5 space-y-4">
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
            <label className="block text-xs font-semibold text-slate-600">
              Phone Number (India +91, 10 digits)
            </label>
            <div className="mt-1 flex overflow-hidden rounded-xl border border-slate-300 focus-within:border-[#4F46E5]">
              <span className="flex items-center border-r border-slate-300 bg-slate-100 px-3 text-xs font-bold text-[#111827]">
                +91
              </span>
              <input
                type="tel"
                inputMode="numeric"
                required
                autoComplete="off"
                placeholder="10-digit mobile (e.g. 9876543210)"
                value={phone}
                onChange={(e) => handlePhoneChange(e.target.value)}
                className="w-full px-3 py-2 text-sm text-[#111827] focus:outline-none"
              />
            </div>
            {phoneError ? (
              <p className="mt-1 text-[11px] font-medium text-[#DC2626]">{phoneError}</p>
            ) : phone.trim() && validateIndianPhone(phone).valid ? (
              <p className="mt-1 text-[11px] font-medium text-[#16A34A]">
                Valid 10-digit Indian mobile number
              </p>
            ) : null}
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-600">Email</label>
            <input
              type="email"
              required
              autoComplete="off"
              placeholder="you@example.com"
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
              autoComplete="new-password"
              placeholder="Enter password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
            />
          </div>

          {error && (
            <div className="rounded-lg bg-red-50 p-2.5 text-xs font-medium text-[#DC2626]">
              <span>{error}</span>
              {!isRegister && error.toLowerCase().includes('not registered') && (
                <button
                  type="button"
                  onClick={() => {
                    setIsRegister(true);
                    setError('');
                  }}
                  className="ml-1.5 font-bold text-[#4F46E5] underline"
                >
                  Sign up now
                </button>
              )}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-xl bg-[#4F46E5] py-2.5 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-60"
          >
            {loading
              ? 'Please wait...'
              : isRegister
              ? 'Register Account'
              : selectedRole
              ? `Sign In as ${selectedRole.charAt(0) + selectedRole.slice(1).toLowerCase()}`
              : 'Sign In'}
          </button>
        </form>

        <button
          onClick={() => {
            setIsRegister(!isRegister);
            setSelectedRole(null);
            setEmail('');
            setPassword('');
            setPhone('');
            setPhoneError('');
            setFullName('');
            setOrganizationName('');
            setError('');
          }}
          className="mt-4 w-full text-center text-xs font-semibold text-[#4F46E5] hover:underline"
        >
          {isRegister ? 'Already have an account? Sign in' : "Don't have an account? Register"}
        </button>
      </div>
    </div>
  );
};
