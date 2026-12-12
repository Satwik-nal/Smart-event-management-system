import React from 'react';
import { Calendar, Globe, MapPin, Sparkles, Star, TrendingUp } from 'lucide-react';
import type { EventItem } from '../types';

interface EventCardProps {
  event: EventItem;
  recommended?: boolean;
  onBook: (event: EventItem) => void;
}

export const EventCard: React.FC<EventCardProps> = ({ event, recommended, onBook }) => {
  const lowestTier = event.tiers.reduce(
    (min, t) => (t.currentDynamicPrice < min.currentDynamicPrice ? t : min),
    event.tiers[0]
  );
  const totalSeatsLeft = event.tiers.reduce((sum, t) => sum + t.availableSeats, 0);

  return (
    <div className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 shadow-sm transition hover:shadow-md">
      <div>
        <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-1.5">
            <span className="inline-flex items-center gap-1 rounded-full bg-indigo-50 px-2.5 py-0.5 text-xs font-semibold text-[#4F46E5]">
              {event.eventKind}
            </span>
            <span className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-[#111827]">
              {event.deliveryMode === 'VIRTUAL' ? (
                <Globe className="h-3.5 w-3.5 text-[#4F46E5]" />
              ) : (
                <MapPin className="h-3.5 w-3.5 text-[#F59E0B]" />
              )}
              {event.deliveryMode === 'VIRTUAL' ? 'Virtual' : 'In-Person'}
            </span>
          </div>

          <div className="flex items-center gap-1.5">
            {recommended && (
              <span className="inline-flex items-center gap-1 rounded-full bg-[#F59E0B] px-2.5 py-0.5 text-xs font-bold text-[#111827]">
                <Sparkles className="h-3 w-3" /> For You
              </span>
            )}
            {event.feedbackCount > 0 && (
              <span className="inline-flex items-center gap-1 rounded-full bg-amber-50 px-2 py-0.5 text-xs font-semibold text-[#111827]">
                <Star className="h-3.5 w-3.5 fill-[#F59E0B] text-[#F59E0B]" />
                {event.averageRating} ({event.feedbackCount})
              </span>
            )}
          </div>
        </div>

        <h3 className="text-lg font-bold text-[#111827]">{event.title}</h3>
        <p className="mt-1.5 line-clamp-2 text-sm text-slate-600">{event.description}</p>
        <p className="mt-2 rounded-lg bg-[#F9FAFB] px-2.5 py-1.5 text-[11px] font-medium text-slate-600">
          {event.eventRules}
        </p>

        <div className="mt-3 space-y-1.5 text-xs text-slate-600">
          <div className="flex items-center gap-2">
            <Calendar className="h-4 w-4 text-[#4F46E5]" />
            <span>{new Date(event.startTime).toLocaleString()}</span>
          </div>
          <div className="flex items-center gap-2">
            <MapPin className="h-4 w-4 text-[#4F46E5]" />
            <span>{event.locationSummary}</span>
          </div>
        </div>
      </div>

      <div className="mt-5 flex items-center justify-between border-t border-slate-100 pt-4">
        <div>
          {lowestTier && (
            <>
              <div className="flex items-center gap-1.5">
                <span className="text-lg font-bold text-[#111827]">
                  ₹{lowestTier.currentDynamicPrice}
                </span>
                {lowestTier.currentDynamicPrice !== lowestTier.basePrice && (
                  <span className="text-xs text-slate-400 line-through">
                    ₹{lowestTier.basePrice}
                  </span>
                )}
              </div>
              <div className="flex items-center gap-1 text-[11px] font-medium text-[#16A34A]">
                <TrendingUp className="h-3 w-3" />
                <span>{lowestTier.pricingLabel}</span>
              </div>
            </>
          )}
        </div>

        {totalSeatsLeft > 0 ? (
          <button
            onClick={() => onBook(event)}
            className="rounded-xl bg-[#F59E0B] px-4 py-2 text-sm font-bold text-[#111827] shadow-sm transition hover:bg-amber-400"
          >
            Register ({totalSeatsLeft} left)
          </button>
        ) : (
          <button
            onClick={() => onBook(event)}
            className="rounded-xl bg-[#DC2626] px-4 py-2 text-sm font-bold text-white shadow-sm transition hover:bg-red-700"
          >
            Sold Out • Waitlist
          </button>
        )}
      </div>
    </div>
  );
};
