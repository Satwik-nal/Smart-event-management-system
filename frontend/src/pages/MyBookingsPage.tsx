import React, { useEffect, useState } from 'react';
import { Award, Clock, QrCode, Star, XCircle } from 'lucide-react';
import { bookingApi, feedbackApi } from '../services/api';
import type { BookingItem, WaitlistItem } from '../types';
import { TicketPassModal } from '../components/TicketPassModal';

export const MyBookingsPage: React.FC = () => {
  const [bookings, setBookings] = useState<BookingItem[]>([]);
  const [waitlist, setWaitlist] = useState<WaitlistItem[]>([]);
  const [activePass, setActivePass] = useState<BookingItem | null>(null);
  const [ratingTarget, setRatingTarget] = useState<BookingItem | null>(null);
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [statusMsg, setStatusMsg] = useState('');
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const [b, w] = await Promise.all([bookingApi.myBookings(), bookingApi.myWaitlist()]);
      setBookings(b);
      setWaitlist(w);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleCancel = async (id: number) => {
    await bookingApi.cancel(id);
    setStatusMsg('Registration cancelled. Any next waitlist attendee has been auto-promoted!');
    await loadData();
  };

  const handleFeedbackSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!ratingTarget) return;
    await feedbackApi.submit(ratingTarget.eventId, rating, comment);
    setRatingTarget(null);
    setComment('');
    setStatusMsg('Thank you! Your rating and feedback have been saved.');
  };

  return (
    <div className="mx-auto max-w-5xl space-y-8 px-4 py-8">
      <div>
        <h1 className="text-2xl font-bold text-[#111827]">Attendee Dashboard — My Tickets & Certificates</h1>
        <p className="text-xs text-slate-500">
          View QR entry passes, download PDF certificates after check-in, rate attended events, or track waitlist promotions.
        </p>
      </div>

      {statusMsg && (
        <div className="rounded-xl bg-green-50 p-3 text-xs font-semibold text-[#16A34A]">
          {statusMsg}
        </div>
      )}

      {loading ? (
        <p className="text-sm text-slate-500">Loading your registrations...</p>
      ) : bookings.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500">
          You have not registered for any events yet.
        </div>
      ) : (
        <div className="space-y-4">
          {bookings.map((b) => (
            <div
              key={b.id}
              className="flex flex-col justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:flex-row sm:items-center"
            >
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-mono text-xs font-bold text-[#4F46E5]">
                    {b.bookingReference}
                  </span>
                  <span className="rounded bg-indigo-50 px-2 py-0.5 text-[10px] font-bold text-[#4F46E5]">
                    {b.eventKind}
                  </span>
                  <span
                    className={`rounded-full px-2 py-0.5 text-[11px] font-bold ${
                      b.status === 'CONFIRMED'
                        ? 'bg-green-100 text-[#16A34A]'
                        : 'bg-red-100 text-[#DC2626]'
                    }`}
                  >
                    {b.status}
                  </span>
                </div>
                <h2 className="mt-1 text-lg font-bold text-[#111827]">{b.eventTitle}</h2>
                <p className="text-xs text-slate-500">
                  {b.locationSummary} • {new Date(b.eventStartTime).toLocaleString()}
                </p>
                <p className="mt-1 text-sm text-[#111827]">
                  {b.quantity} × {b.tierName} — <strong>₹{b.totalAmount}</strong>
                </p>
              </div>

              <div className="flex flex-wrap items-center gap-2">
                <button
                  onClick={() => setActivePass(b)}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-[#4F46E5] px-3.5 py-2 text-xs font-semibold text-white hover:bg-indigo-700"
                >
                  <QrCode className="h-4 w-4" />
                  <span>QR Pass ({b.tickets.length})</span>
                </button>

                {b.canDownloadCertificate && (
                  <button
                    onClick={() => bookingApi.downloadCertificate(b.id)}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-[#16A34A] px-3.5 py-2 text-xs font-semibold text-white hover:bg-green-700"
                  >
                    <Award className="h-4 w-4" />
                    <span>PDF Certificate</span>
                  </button>
                )}

                {b.status === 'CONFIRMED' && (
                  <>
                    <button
                      onClick={() => {
                        setRatingTarget(b);
                        setRating(5);
                      }}
                      className="inline-flex items-center gap-1 rounded-xl bg-[#F59E0B] px-3 py-2 text-xs font-bold text-[#111827] hover:bg-amber-400"
                    >
                      <Star className="h-3.5 w-3.5" />
                      <span>Rate</span>
                    </button>

                    <button
                      onClick={() => handleCancel(b.id)}
                      className="inline-flex items-center gap-1 rounded-xl border border-[#DC2626] px-3 py-2 text-xs font-semibold text-[#DC2626] hover:bg-red-50"
                    >
                      <XCircle className="h-4 w-4" />
                      <span>Cancel</span>
                    </button>
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Smart Waitlist Section */}
      {waitlist.length > 0 && (
        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-3 flex items-center gap-2 text-lg font-bold text-[#111827]">
            <Clock className="h-5 w-5 text-[#F59E0B]" />
            <h2>My Smart Waitlist Queue</h2>
          </div>
          <div className="space-y-2.5">
            {waitlist.map((w) => (
              <div
                key={w.id}
                className="flex items-center justify-between rounded-xl bg-[#F9FAFB] p-3 text-xs"
              >
                <div>
                  <div className="font-bold text-[#111827]">{w.eventTitle}</div>
                  <div className="text-slate-500">
                    Tier: {w.tierName} • Requested: {w.requestedQuantity} seat(s)
                  </div>
                </div>
                <span
                  className={`rounded-full px-2.5 py-1 font-bold ${
                    w.status === 'PROMOTED'
                      ? 'bg-green-100 text-[#16A34A]'
                      : 'bg-amber-100 text-[#111827]'
                  }`}
                >
                  {w.status}
                </span>
              </div>
            ))}
          </div>
        </section>
      )}

      {activePass && (
        <TicketPassModal booking={activePass} onClose={() => setActivePass(null)} />
      )}

      {ratingTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <form
            onSubmit={handleFeedbackSubmit}
            className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl"
          >
            <h3 className="text-lg font-bold text-[#111827]">Rate {ratingTarget.eventTitle}</h3>
            <div className="mt-4">
              <label className="block text-xs font-semibold text-slate-600">Rating (1-5)</label>
              <select
                value={rating}
                onChange={(e) => setRating(Number(e.target.value))}
                className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
              >
                {[5, 4, 3, 2, 1].map((n) => (
                  <option key={n} value={n}>
                    {n} Star{n > 1 ? 's' : ''}
                  </option>
                ))}
              </select>
            </div>
            <div className="mt-3">
              <label className="block text-xs font-semibold text-slate-600">Review Comment</label>
              <textarea
                rows={3}
                value={comment}
                onChange={(e) => setComment(e.target.value)}
                placeholder="Share your experience..."
                className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setRatingTarget(null)}
                className="rounded-xl border border-slate-300 px-4 py-2 text-xs font-semibold text-slate-600"
              >
                Close
              </button>
              <button
                type="submit"
                className="rounded-xl bg-[#F59E0B] px-4 py-2 text-xs font-bold text-[#111827]"
              >
                Submit Feedback
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
