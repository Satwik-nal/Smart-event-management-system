import React, { useEffect, useState } from 'react';
import { Building2, Mail, ShieldCheck, Users } from 'lucide-react';
import { adminApi, eventApi } from '../services/api';
import type { AdminOverview, NotificationLogItem, UserSummary, Venue } from '../types';
import { AnalyticsChart } from '../components/AnalyticsChart';

export const AdminDashboardPage: React.FC = () => {
  const [overview, setOverview] = useState<AdminOverview | null>(null);
  const [users, setUsers] = useState<UserSummary[]>([]);
  const [venues, setVenues] = useState<Venue[]>([]);
  const [notifications, setNotifications] = useState<NotificationLogItem[]>([]);

  const loadAdmin = async () => {
    try {
      const [ov, us, vs, ns] = await Promise.all([
        adminApi.overview(),
        adminApi.users(),
        eventApi.venues(),
        adminApi.notifications(),
      ]);
      setOverview(ov);
      setUsers(us);
      setVenues(vs);
      setNotifications(ns);
    } catch {
      // Ignore if unauthorized/offline
    }
  };

  useEffect(() => {
    loadAdmin();
  }, []);

  return (
    <div className="mx-auto max-w-6xl space-y-8 px-4 py-8">
      <div className="flex items-center gap-2">
        <ShieldCheck className="h-7 w-7 text-[#4F46E5]" />
        <div>
          <h1 className="text-2xl font-bold text-[#111827]">Admin Console — Platform Governance</h1>
          <p className="text-xs text-slate-500">
            Monitor platform-wide registrations, inspect registered venues, audit users, and view Email/SMS notification logs.
          </p>
        </div>
      </div>

      {overview && (
        <>
          <div className="grid gap-4 sm:grid-cols-3 lg:grid-cols-6">
            <div className="rounded-2xl border border-slate-200 bg-white p-4">
              <div className="text-xs text-slate-500">Users</div>
              <div className="mt-1 text-2xl font-extrabold text-[#111827]">{overview.totalUsers}</div>
            </div>
            <div className="rounded-2xl border border-slate-200 bg-white p-4">
              <div className="text-xs text-slate-500">Events</div>
              <div className="mt-1 text-2xl font-extrabold text-[#4F46E5]">{overview.totalEvents}</div>
            </div>
            <div className="rounded-2xl border border-slate-200 bg-white p-4">
              <div className="text-xs text-slate-500">Venues</div>
              <div className="mt-1 text-2xl font-extrabold text-[#111827]">{overview.totalVenues}</div>
            </div>
            <div className="rounded-2xl border border-slate-200 bg-white p-4">
              <div className="text-xs text-slate-500">Bookings</div>
              <div className="mt-1 text-2xl font-extrabold text-[#4F46E5]">{overview.totalBookings}</div>
            </div>
            <div className="rounded-2xl border border-slate-200 bg-white p-4">
              <div className="text-xs text-slate-500">Checked-In</div>
              <div className="mt-1 text-2xl font-extrabold text-[#16A34A]">{overview.totalCheckedIn}</div>
            </div>
            <div className="rounded-2xl border border-slate-200 bg-white p-4">
              <div className="text-xs text-slate-500">Revenue</div>
              <div className="mt-1 text-xl font-extrabold text-[#111827]">₹{overview.totalPlatformRevenue}</div>
            </div>
          </div>

          <AnalyticsChart metrics={overview.topEvents} title="Platform-Wide Registrations & Attendance" />
        </>
      )}

      <div className="grid gap-6 lg:grid-cols-2">
        {/* Venues Registry (Read-Only) */}
        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-4 flex items-center gap-2 text-lg font-bold text-[#111827]">
            <Building2 className="h-5 w-5 text-[#4F46E5]" />
            <h2>Venues Registry</h2>
          </div>

          <div className="space-y-2">
            {venues.map((v) => (
              <div key={v.id} className="flex justify-between rounded-xl bg-[#F9FAFB] p-3 text-xs">
                <div>
                  <div className="font-bold text-[#111827]">{v.name}</div>
                  <div className="text-slate-500">
                    {v.address}, {v.city}
                  </div>
                </div>
                <span className="font-semibold text-[#4F46E5]">Cap: {v.maxCapacity}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Users Directory */}
        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-4 flex items-center gap-2 text-lg font-bold text-[#111827]">
            <Users className="h-5 w-5 text-[#4F46E5]" />
            <h2>Users (Admin / Organizer / Attendee Inheritance)</h2>
          </div>
          <div className="space-y-2">
            {users.map((u) => (
              <div key={u.id} className="flex items-center justify-between rounded-xl bg-[#F9FAFB] p-3 text-xs">
                <div>
                  <div className="font-bold text-[#111827]">{u.fullName}</div>
                  <div className="text-slate-500">
                    {u.email} {u.organizationName ? `• ${u.organizationName}` : ''}
                  </div>
                </div>
                <span
                  className={`rounded-full px-2.5 py-0.5 font-bold ${
                    u.role === 'ADMIN'
                      ? 'bg-[#111827] text-white'
                      : u.role === 'ORGANIZER'
                      ? 'bg-indigo-100 text-[#4F46E5]'
                      : 'bg-amber-100 text-[#111827]'
                  }`}
                >
                  {u.role}
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Email & SMS Notification Logs */}
      <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="mb-4 flex items-center gap-2 text-lg font-bold text-[#111827]">
          <Mail className="h-5 w-5 text-[#F59E0B]" />
          <h2>NotificationService Logs (Email & SMS Confirmations / Reminders)</h2>
        </div>
        {notifications.length === 0 ? (
          <p className="text-xs text-slate-500">No notifications dispatched yet.</p>
        ) : (
          <div className="space-y-2">
            {notifications.slice(0, 10).map((n) => (
              <div key={n.id} className="rounded-xl bg-[#F9FAFB] p-3 text-xs">
                <div className="flex items-center justify-between">
                  <span className="font-bold text-[#111827]">
                    [{n.channel}] {n.subject}
                  </span>
                  <span className="text-slate-400">{new Date(n.sentAt).toLocaleString()}</span>
                </div>
                <div className="text-slate-600">
                  To: {n.recipient} — {n.message}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
