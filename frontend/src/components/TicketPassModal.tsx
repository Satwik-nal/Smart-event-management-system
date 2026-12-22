import React from 'react';
import { QRCodeSVG } from 'qrcode.react';
import { Download, X } from 'lucide-react';
import type { BookingItem } from '../types';

interface TicketPassModalProps {
  booking: BookingItem;
  onClose: () => void;
}

export const TicketPassModal: React.FC<TicketPassModalProps> = ({ booking, onClose }) => {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
      <div className="max-h-[90vh] w-full max-w-lg overflow-y-auto rounded-2xl bg-white p-6 shadow-xl">
        <div className="flex items-start justify-between">
          <div>
            <h2 className="text-lg font-bold text-[#111827]">{booking.eventTitle}</h2>
            <p className="text-xs text-slate-500">
              Ref: {booking.bookingReference} • {booking.tierName}
            </p>
          </div>
          <button onClick={onClose} className="rounded-lg p-1 text-slate-400 hover:bg-slate-100">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="mt-5 space-y-4">
          {booking.tickets.map((ticket, idx) => (
            <div
              key={ticket.id}
              className="flex flex-col items-center gap-3 rounded-2xl border border-slate-200 bg-[#F9FAFB] p-4 sm:flex-row"
            >
              <div className="rounded-xl bg-white p-3 shadow-sm">
                <QRCodeSVG value={ticket.qrToken} size={112} />
              </div>
              <div className="text-center sm:text-left">
                <div className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                  Entry QR Pass #{idx + 1}
                </div>
                <div className="mt-1 break-all font-mono text-xs text-[#111827]">
                  {ticket.qrToken}
                </div>
                <div className="mt-2 flex flex-wrap items-center justify-center gap-2 sm:justify-start">
                  <span
                    className={`inline-block rounded-full px-2.5 py-0.5 text-xs font-bold ${
                      ticket.status === 'VALID'
                        ? 'bg-green-100 text-[#16A34A]'
                        : ticket.status === 'CHECKED_IN'
                        ? 'bg-indigo-100 text-[#4F46E5]'
                        : 'bg-red-100 text-[#DC2626]'
                    }`}
                  >
                    {ticket.status}
                  </span>

                  {ticket.qrCodeBase64 && (
                    <a
                      href={ticket.qrCodeBase64}
                      download={`${ticket.qrToken}.png`}
                      className="inline-flex items-center gap-1 rounded-lg border border-slate-300 bg-white px-2.5 py-1 text-[11px] font-semibold text-[#111827] hover:bg-slate-100"
                    >
                      <Download className="h-3 w-3 text-[#4F46E5]" />
                      <span>Download QR PNG</span>
                    </a>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
