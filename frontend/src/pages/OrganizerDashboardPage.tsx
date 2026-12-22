import React, { useEffect, useState } from 'react';
import { AlertTriangle, Bell, CheckCircle2, PlusCircle, QrCode } from 'lucide-react';
import { eventApi, organizerApi } from '../services/api';
import type {
  CheckInResult,
  DeliveryMode,
  EventItem,
  EventKind,
  OrganizerAnalytics,
  PricingMode,
  Venue,
} from '../types';
import { AnalyticsChart } from '../components/AnalyticsChart';
import { QrScannerBox } from '../components/QrScannerBox';

export const OrganizerDashboardPage: React.FC = () => {
  const [analytics, setAnalytics] = useState<OrganizerAnalytics | null>(null);
  const [myEvents, setMyEvents] = useState<EventItem[]>([]);
  const [venues, setVenues] = useState<Venue[]>([]);
  const [qrInput, setQrInput] = useState('');
  const [checkInRes, setCheckInRes] = useState<CheckInResult | null>(null);
  const [reminderNotice, setReminderNotice] = useState('');

  // Create Event Form
  const [eventKind, setEventKind] = useState<EventKind>('WORKSHOP');
  const [deliveryMode, setDeliveryMode] = useState<DeliveryMode>('IN_PERSON');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [category, setCategory] = useState('Technology');
  const [tags, setTags] = useState('Java,Spring,OOP');
  const [pricingMode, setPricingMode] = useState<PricingMode>('DYNAMIC');
  const [venueId, setVenueId] = useState<number>(1);
  const [hallName, setHallName] = useState('Lab Hall A');
  const [startDateTime, setStartDateTime] = useState(() =>
    new Date(Date.now() + 7 * 86400_000).toISOString().slice(0, 16)
  );
  const [endDateTime, setEndDateTime] = useState(() =>
    new Date(Date.now() + 7 * 86400_000 + 14400_000).toISOString().slice(0, 16)
  );
  const [platform, setPlatform] = useState('Zoom');
  const [streamUrl, setStreamUrl] = useState('https://stream.sems.io/live');
  const [instructorName, setInstructorName] = useState('Dr. Vikram Mehta');
  const [theme, setTheme] = useState('AI for Smart Cities');
  const [headliner, setHeadliner] = useState('Midnight Echoes');
  const [tierName, setTierName] = useState('Standard Pass');
  const [basePrice, setBasePrice] = useState(799);
  const [totalSeats, setTotalSeats] = useState(100);
  const [createError, setCreateError] = useState('');
  const [createdMsg, setCreatedMsg] = useState('');

  const loadDashboard = async () => {
    try {
      const [a, v, evs] = await Promise.all([
        organizerApi.analytics(),
        eventApi.venues(),
        eventApi.organizerEvents(),
      ]);
      setAnalytics(a);
      setVenues(v);
      setMyEvents(evs);
      if (v[0] && !venueId) setVenueId(v[0].id);
    } catch {
      // Ignore when offline
    }
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  const verifyToken = async (token: string) => {
    const trimmed = token.trim();
    if (!trimmed) return;
    setQrInput(trimmed);
    try {
      const res = await organizerApi.verifyCheckIn(trimmed);
      setCheckInRes(res);
      await loadDashboard();
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Invalid QR Token';
      setCheckInRes({
        valid: false,
        message: msg,
        eventTitle: '-',
        attendeeName: '-',
        tierName: '-',
      });
    }
  };

  const handleCheckIn = async (e: React.FormEvent) => {
    e.preventDefault();
    await verifyToken(qrInput);
  };

  const handleSendReminder = async (eventId: number) => {
    const res = await eventApi.sendReminders(eventId);
    setReminderNotice(res.message);
    await loadDashboard();
  };

  const handleCreateEvent = async (e: React.FormEvent) => {
    e.preventDefault();
    setCreateError('');
    setCreatedMsg('');
    try {
      await eventApi.create({
        eventKind,
        deliveryMode,
        title,
        description,
        category,
        tags,
        startTime: startDateTime.length === 16 ? `${startDateTime}:00` : startDateTime,
        endTime: endDateTime.length === 16 ? `${endDateTime}:00` : endDateTime,
        pricingMode,
        venueId: deliveryMode === 'IN_PERSON' ? venueId : undefined,
        hallName: deliveryMode === 'IN_PERSON' ? hallName : undefined,
        platform: deliveryMode === 'VIRTUAL' ? platform : undefined,
        streamUrl: deliveryMode === 'VIRTUAL' ? streamUrl : undefined,
        instructorName: eventKind === 'WORKSHOP' ? instructorName : undefined,
        theme: eventKind === 'HACKATHON' ? theme : undefined,
        headliner: eventKind === 'CULTURAL' ? headliner : undefined,
        tiers: [{ tierName, basePrice, totalSeats }],
      });
      setTitle('');
      setDescription('');
      setCreatedMsg('Event published successfully with zero venue clashes!');
      await loadDashboard();
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Failed to publish event.';
      setCreateError(msg);
    }
  };

  return (
    <div className="mx-auto max-w-6xl space-y-8 px-4 py-8">
      <div>
        <h1 className="text-2xl font-bold text-[#111827]">Organizer Hub — Operations & Analytics</h1>
        <p className="text-xs text-slate-500">
          Create Workshop/Hackathon/Cultural events (with automatic venue clash detection), scan QR entry passes, and track attendance charts.
        </p>
      </div>

      {/* KPI Cards */}
      {analytics && (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
          <div className="rounded-2xl border border-slate-200 bg-white p-5">
            <div className="text-xs font-semibold text-slate-500">Events</div>
            <div className="mt-1 text-2xl font-extrabold text-[#111827]">
              {analytics.totalEvents}
            </div>
          </div>
          <div className="rounded-2xl border border-slate-200 bg-white p-5">
            <div className="text-xs font-semibold text-slate-500">Registrations</div>
            <div className="mt-1 text-2xl font-extrabold text-[#4F46E5]">
              {analytics.totalRegistrations}
            </div>
          </div>
          <div className="rounded-2xl border border-slate-200 bg-white p-5">
            <div className="text-xs font-semibold text-slate-500">Attendance (Checked-In)</div>
            <div className="mt-1 text-2xl font-extrabold text-[#16A34A]">
              {analytics.totalAttendance}
            </div>
          </div>
          <div className="rounded-2xl border border-slate-200 bg-white p-5">
            <div className="text-xs font-semibold text-slate-500">Avg Rating</div>
            <div className="mt-1 text-2xl font-extrabold text-[#F59E0B]">
              {analytics.overallAverageRating > 0 ? `${analytics.overallAverageRating} ★` : '—'}
            </div>
          </div>
          <div className="rounded-2xl border border-slate-200 bg-white p-5">
            <div className="text-xs font-semibold text-slate-500">Total Revenue</div>
            <div className="mt-1 text-2xl font-extrabold text-[#111827]">
              ₹{analytics.totalRevenue}
            </div>
          </div>
        </div>
      )}

      {analytics && <AnalyticsChart metrics={analytics.eventBreakdown} />}

      <div className="grid gap-6 lg:grid-cols-2">
        {/* QR Entry Check-In + Reminders */}
        <div className="space-y-6">
          <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
            <div className="flex items-center gap-2 text-lg font-bold text-[#111827]">
              <QrCode className="h-5 w-5 text-[#4F46E5]" />
              <h2>Entry Gate QR Scanner / Check-In</h2>
            </div>
            <form onSubmit={handleCheckIn} className="mt-4 flex gap-2">
              <input
                required
                placeholder="Scan or paste QR token (e.g. TKT-DEMO-ALICE-001)"
                value={qrInput}
                onChange={(e) => setQrInput(e.target.value)}
                className="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
              />
              <button
                type="submit"
                className="rounded-xl bg-[#16A34A] px-4 py-2 text-sm font-semibold text-white hover:bg-green-700"
              >
                Mark Entry
              </button>
            </form>

            <QrScannerBox onDetected={verifyToken} />

            {checkInRes && (
              <div
                className={`mt-4 rounded-xl p-4 text-sm ${
                  checkInRes.valid
                    ? 'bg-green-50 text-[#16A34A]'
                    : 'bg-red-50 text-[#DC2626]'
                }`}
              >
                <div className="flex items-center gap-1.5 font-bold">
                  <CheckCircle2 className="h-4 w-4" />
                  <span>{checkInRes.message}</span>
                </div>
                <p className="mt-1 text-xs text-[#111827]">
                  Attendee: {checkInRes.attendeeName} • Tier: {checkInRes.tierName}
                </p>
              </div>
            )}
          </div>

          <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
            <div className="flex items-center gap-2 text-lg font-bold text-[#111827]">
              <Bell className="h-5 w-5 text-[#F59E0B]" />
              <h2>Email & SMS Event Reminders</h2>
            </div>
            {reminderNotice && (
              <p className="mt-2 rounded-lg bg-green-50 p-2 text-xs font-semibold text-[#16A34A]">
                {reminderNotice}
              </p>
            )}
            <div className="mt-4 space-y-2.5">
              {myEvents.map((ev) => (
                <div
                  key={ev.id}
                  className="flex items-center justify-between rounded-xl bg-[#F9FAFB] p-3 text-xs"
                >
                  <div>
                    <div className="font-bold text-[#111827]">{ev.title}</div>
                    <div className="text-slate-500">
                      {ev.locationSummary} • {new Date(ev.startTime).toLocaleDateString()}
                    </div>
                  </div>
                  <button
                    onClick={() => handleSendReminder(ev.id)}
                    className="rounded-lg bg-[#4F46E5] px-3 py-1.5 font-semibold text-white hover:bg-indigo-700"
                  >
                    {ev.reminderSent ? 'Resend Reminder' : 'Send Reminders'}
                  </button>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Create Polymorphic Event with Venue Clash Detection */}
        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="flex items-center gap-2 text-lg font-bold text-[#111827]">
            <PlusCircle className="h-5 w-5 text-[#4F46E5]" />
            <h2>Create Event (Polymorphic + Clash Guard)</h2>
          </div>

          <form onSubmit={handleCreateEvent} className="mt-4 space-y-3 text-sm">
            <div className="grid grid-cols-3 gap-2">
              <select
                value={eventKind}
                onChange={(e) => setEventKind(e.target.value as EventKind)}
                className="rounded-xl border border-slate-300 px-3 py-2 font-semibold text-[#4F46E5]"
              >
                <option value="WORKSHOP">Workshop</option>
                <option value="HACKATHON">Hackathon</option>
                <option value="CULTURAL">CulturalEvent</option>
              </select>

              <select
                value={deliveryMode}
                onChange={(e) => setDeliveryMode(e.target.value as DeliveryMode)}
                className="rounded-xl border border-slate-300 px-3 py-2"
              >
                <option value="IN_PERSON">In-Person</option>
                <option value="VIRTUAL">Virtual</option>
              </select>

              <select
                value={pricingMode}
                onChange={(e) => setPricingMode(e.target.value as PricingMode)}
                className="rounded-xl border border-slate-300 px-3 py-2"
              >
                <option value="DYNAMIC">Dynamic</option>
                <option value="EARLY_BIRD">Early Bird</option>
                <option value="STANDARD">Standard</option>
              </select>
            </div>

            <input
              required
              placeholder="Event Title"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="w-full rounded-xl border border-slate-300 px-3 py-2"
            />
            <textarea
              required
              rows={2}
              placeholder="Event Description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              className="w-full rounded-xl border border-slate-300 px-3 py-2"
            />

            <div className="grid grid-cols-2 gap-3">
              <input
                required
                placeholder="Category"
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="rounded-xl border border-slate-300 px-3 py-2"
              />
              <input
                placeholder="Tags (Java,AI,Music)"
                value={tags}
                onChange={(e) => setTags(e.target.value)}
                className="rounded-xl border border-slate-300 px-3 py-2"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="text-[11px] font-semibold text-slate-500">Start Time</label>
                <input
                  type="datetime-local"
                  required
                  value={startDateTime}
                  onChange={(e) => setStartDateTime(e.target.value)}
                  className="mt-0.5 w-full rounded-xl border border-slate-300 px-3 py-2 text-xs"
                />
              </div>
              <div>
                <label className="text-[11px] font-semibold text-slate-500">End Time</label>
                <input
                  type="datetime-local"
                  required
                  value={endDateTime}
                  onChange={(e) => setEndDateTime(e.target.value)}
                  className="mt-0.5 w-full rounded-xl border border-slate-300 px-3 py-2 text-xs"
                />
              </div>
            </div>

            {deliveryMode === 'IN_PERSON' ? (
              <div className="grid grid-cols-2 gap-3">
                <select
                  value={venueId}
                  onChange={(e) => setVenueId(Number(e.target.value))}
                  className="rounded-xl border border-slate-300 px-3 py-2"
                >
                  {venues.map((v) => (
                    <option key={v.id} value={v.id}>
                      {v.name} ({v.city})
                    </option>
                  ))}
                </select>
                <input
                  required
                  placeholder="Hall Name (checked for clash)"
                  value={hallName}
                  onChange={(e) => setHallName(e.target.value)}
                  className="rounded-xl border border-slate-300 px-3 py-2"
                />
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-3">
                <input
                  required
                  placeholder="Platform (Zoom / Meet)"
                  value={platform}
                  onChange={(e) => setPlatform(e.target.value)}
                  className="rounded-xl border border-slate-300 px-3 py-2"
                />
                <input
                  required
                  placeholder="Stream URL"
                  value={streamUrl}
                  onChange={(e) => setStreamUrl(e.target.value)}
                  className="rounded-xl border border-slate-300 px-3 py-2"
                />
              </div>
            )}

            {eventKind === 'WORKSHOP' && (
              <input
                placeholder="Instructor Name"
                value={instructorName}
                onChange={(e) => setInstructorName(e.target.value)}
                className="w-full rounded-xl border border-slate-300 px-3 py-2"
              />
            )}
            {eventKind === 'HACKATHON' && (
              <input
                placeholder="Hackathon Theme"
                value={theme}
                onChange={(e) => setTheme(e.target.value)}
                className="w-full rounded-xl border border-slate-300 px-3 py-2"
              />
            )}
            {eventKind === 'CULTURAL' && (
              <input
                placeholder="Headliner Artist / Group"
                value={headliner}
                onChange={(e) => setHeadliner(e.target.value)}
                className="w-full rounded-xl border border-slate-300 px-3 py-2"
              />
            )}

            <div className="grid grid-cols-3 gap-2">
              <input
                required
                placeholder="Tier Name"
                value={tierName}
                onChange={(e) => setTierName(e.target.value)}
                className="rounded-xl border border-slate-300 px-3 py-2"
              />
              <input
                type="number"
                required
                min={0}
                placeholder="Price"
                value={basePrice}
                onChange={(e) => setBasePrice(Number(e.target.value))}
                className="rounded-xl border border-slate-300 px-3 py-2"
              />
              <input
                type="number"
                required
                min={1}
                placeholder="Seats"
                value={totalSeats}
                onChange={(e) => setTotalSeats(Number(e.target.value))}
                className="rounded-xl border border-slate-300 px-3 py-2"
              />
            </div>

            {createError && (
              <div className="flex items-start gap-2 rounded-xl bg-red-50 p-3 text-xs font-semibold text-[#DC2626]">
                <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0" />
                <span>{createError}</span>
              </div>
            )}

            {createdMsg && (
              <p className="rounded-xl bg-green-50 p-2.5 text-xs font-semibold text-[#16A34A]">
                {createdMsg}
              </p>
            )}

            <button
              type="submit"
              className="w-full rounded-xl bg-[#4F46E5] py-2.5 font-semibold text-white hover:bg-indigo-700"
            >
              Publish Event
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};
