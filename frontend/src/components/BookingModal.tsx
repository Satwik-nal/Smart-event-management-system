import React, { useState } from 'react';
import { X } from 'lucide-react';
import type { EventItem, PaymentMethod } from '../types';
import { bookingApi } from '../services/api';

interface BookingModalProps {
  event: EventItem;
  onClose: () => void;
  onSuccess: () => void;
}

export const BookingModal: React.FC<BookingModalProps> = ({ event, onClose, onSuccess }) => {
  const [tierId, setTierId] = useState<number>(event.tiers[0]?.id ?? 0);
  const [quantity, setQuantity] = useState<number>(1);
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('UPI');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [waitlistMsg, setWaitlistMsg] = useState('');

  const selectedTier = event.tiers.find((t) => t.id === tierId);
  const baseSubtotal = selectedTier ? selectedTier.currentDynamicPrice * quantity : 0;
  const soldOut = selectedTier ? selectedTier.availableSeats < quantity : true;

  const handleConfirm = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedTier) return;
    setLoading(true);
    setError('');
    try {
      await bookingApi.create({
        eventId: event.id,
        tierId: selectedTier.id,
        quantity,
        paymentMethod,
      });
      onSuccess();
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Registration failed. Please sign in and retry.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const handleJoinWaitlist = async () => {
    if (!selectedTier) return;
    setLoading(true);
    setError('');
    try {
      const res = await bookingApi.joinWaitlist(event.id, selectedTier.id, quantity);
      setWaitlistMsg(res.message);
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Could not join waitlist.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
      <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">
        <div className="flex items-start justify-between">
          <div>
            <span className="rounded-full bg-indigo-50 px-2 py-0.5 text-[11px] font-bold text-[#4F46E5]">
              {event.eventKind}
            </span>
            <h2 className="mt-1 text-lg font-bold text-[#111827]">{event.title}</h2>
            <p className="text-xs text-slate-500">{event.locationSummary}</p>
          </div>
          <button onClick={onClose} className="rounded-lg p-1 text-slate-400 hover:bg-slate-100">
            <X className="h-5 w-5" />
          </button>
        </div>

        <p className="mt-3 rounded-xl bg-[#F9FAFB] p-2.5 text-xs text-slate-600">
          {event.eventRules}
        </p>

        <form onSubmit={handleConfirm} className="mt-4 space-y-4">
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600">
              Ticket Tier
            </label>
            <select
              value={tierId}
              onChange={(e) => setTierId(Number(e.target.value))}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
            >
              {event.tiers.map((tier) => (
                <option key={tier.id} value={tier.id}>
                  {tier.tierName} — ₹{tier.currentDynamicPrice} (
                  {tier.availableSeats > 0 ? `${tier.availableSeats} left` : 'SOLD OUT'})
                </option>
              ))}
            </select>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600">
                Seats
              </label>
              <input
                type="number"
                min={1}
                max={10}
                value={quantity}
                onChange={(e) => setQuantity(Math.max(1, Number(e.target.value)))}
                className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600">
                Payment Method
              </label>
              <select
                value={paymentMethod}
                onChange={(e) => setPaymentMethod(e.target.value as PaymentMethod)}
                className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-[#111827]"
              >
                <option value="UPI">UPI</option>
                <option value="CARD">Card</option>
              </select>
            </div>
          </div>

          <div className="rounded-xl bg-[#F9FAFB] p-3 text-sm">
            <div className="flex justify-between text-slate-600">
              <span>Pricing Mode</span>
              <span className="font-semibold text-[#4F46E5]">{selectedTier?.pricingLabel}</span>
            </div>
            <div className="mt-1 flex justify-between text-base font-bold text-[#111827]">
              <span>Estimated Base</span>
              <span>₹{baseSubtotal.toFixed(2)}</span>
            </div>
            <p className="mt-1 text-[11px] text-slate-500">
              Final fee applies {event.eventKind.toLowerCase()} rules (discounts / kit fees) automatically on confirmation.
            </p>
          </div>

          {error && <p className="rounded-lg bg-red-50 p-2.5 text-xs font-medium text-[#DC2626]">{error}</p>}
          {waitlistMsg && (
            <p className="rounded-lg bg-green-50 p-2.5 text-xs font-medium text-[#16A34A]">{waitlistMsg}</p>
          )}

          <div className="flex gap-2 pt-1">
            {soldOut ? (
              <button
                type="button"
                disabled={loading}
                onClick={handleJoinWaitlist}
                className="w-full rounded-xl bg-[#DC2626] py-2.5 text-sm font-bold text-white hover:bg-red-700 disabled:opacity-60"
              >
                {loading ? 'Submitting...' : 'Sold Out — Join Auto-Waitlist'}
              </button>
            ) : (
              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-xl bg-[#F59E0B] py-2.5 text-sm font-bold text-[#111827] hover:bg-amber-400 disabled:opacity-60"
              >
                {loading ? 'Registering...' : 'Register & Generate QR Pass'}
              </button>
            )}
          </div>
        </form>
      </div>
    </div>
  );
};
