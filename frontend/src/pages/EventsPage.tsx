import React, { useEffect, useState } from 'react';
import { Calendar, MapPin, Search, Sparkles } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { eventApi } from '../services/api';
import { useAuth } from '../context/AuthContext';
import type { EventItem, Venue } from '../types';
import { EventCard } from '../components/EventCard';
import { BookingModal } from '../components/BookingModal';

export const EventsPage: React.FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [events, setEvents] = useState<EventItem[]>([]);
  const [recommended, setRecommended] = useState<EventItem[]>([]);
  const [venues, setVenues] = useState<Venue[]>([]);
  const [category, setCategory] = useState('');
  const [venueId, setVenueId] = useState<string>('');
  const [date, setDate] = useState('');
  const [query, setQuery] = useState('');
  const [selectedEvent, setSelectedEvent] = useState<EventItem | null>(null);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const [list, venueList] = await Promise.all([
        eventApi.list({
          category: category || undefined,
          venueId: venueId ? Number(venueId) : undefined,
          date: date || undefined,
          q: query || undefined,
        }),
        eventApi.venues(),
      ]);
      setEvents(list);
      setVenues(venueList);
      if (user) {
        const recs = await eventApi.recommendations();
        setRecommended(recs);
      } else {
        setRecommended([]);
      }
    } catch {
      setEvents([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [category, venueId, date, user]);

  const handleBookClick = (ev: EventItem) => {
    if (!user) {
      navigate('/login');
      return;
    }
    setSelectedEvent(ev);
  };

  const clearFilters = () => {
    setCategory('');
    setVenueId('');
    setDate('');
    setQuery('');
  };

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      <section className="rounded-3xl bg-[#4F46E5] p-8 text-white shadow-lg">
        <span className="inline-block rounded-full bg-[#F59E0B] px-3 py-1 text-xs font-bold text-[#111827]">
          Smart Campus & Enterprise Events
        </span>
        <h1 className="mt-3 text-3xl font-extrabold tracking-tight sm:text-4xl">
          Discover Workshops, Hackathons & Cultural Events
        </h1>
        <p className="mt-2 max-w-2xl text-sm text-indigo-100">
          Dynamic pricing, instant QR entry passes, auto-waitlist promotion, venue clash protection,
          and PDF attendance certificates.
        </p>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            loadData();
          }}
          className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-5"
        >
          <div className="relative lg:col-span-2">
            <Search className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
            <input
              type="text"
              placeholder="Search title, Workshop, Hackathon, tags..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              className="w-full rounded-xl py-2.5 pl-10 pr-4 text-sm text-[#111827] focus:outline-none"
            />
          </div>

          <select
            value={category}
            onChange={(e) => setCategory(e.target.value)}
            className="rounded-xl px-3 py-2.5 text-sm text-[#111827] focus:outline-none"
          >
            <option value="">All Categories</option>
            <option value="Technology">Technology</option>
            <option value="Innovation">Innovation</option>
            <option value="Cultural">Cultural</option>
          </select>

          <div className="relative">
            <MapPin className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-slate-400" />
            <select
              value={venueId}
              onChange={(e) => setVenueId(e.target.value)}
              className="w-full rounded-xl py-2.5 pl-9 pr-3 text-sm text-[#111827] focus:outline-none"
            >
              <option value="">All Venues</option>
              {venues.map((v) => (
                <option key={v.id} value={v.id}>
                  {v.name} ({v.city})
                </option>
              ))}
            </select>
          </div>

          <div className="flex gap-2">
            <div className="relative flex-1">
              <Calendar className="pointer-events-none absolute left-2.5 top-3 h-4 w-4 text-slate-400" />
              <input
                type="date"
                value={date}
                onChange={(e) => setDate(e.target.value)}
                className="w-full rounded-xl py-2.5 pl-8 pr-2 text-xs text-[#111827] focus:outline-none"
              />
            </div>
            <button
              type="submit"
              className="rounded-xl bg-[#F59E0B] px-4 py-2.5 text-sm font-bold text-[#111827] hover:bg-amber-400"
            >
              Go
            </button>
          </div>
        </form>

        {(category || venueId || date || query) && (
          <button
            onClick={clearFilters}
            className="mt-3 text-xs font-semibold text-amber-200 underline hover:text-white"
          >
            Clear all filters
          </button>
        )}
      </section>

      {recommended.length > 0 && (
        <section className="mt-10">
          <div className="mb-4 flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-[#F59E0B]" />
            <h2 className="text-xl font-bold text-[#111827]">Smart Recommendations For You</h2>
          </div>
          <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
            {recommended.map((ev) => (
              <EventCard key={ev.id} event={ev} recommended onBook={handleBookClick} />
            ))}
          </div>
        </section>
      )}

      <section className="mt-10">
        <h2 className="mb-4 text-xl font-bold text-[#111827]">Upcoming Events</h2>
        {loading ? (
          <p className="text-sm text-slate-500">Loading events...</p>
        ) : events.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500">
            No matching events found. Adjust your filters or ensure the Spring Boot backend is running.
          </div>
        ) : (
          <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
            {events.map((ev) => (
              <EventCard key={ev.id} event={ev} onBook={handleBookClick} />
            ))}
          </div>
        )}
      </section>

      {selectedEvent && (
        <BookingModal
          event={selectedEvent}
          onClose={() => setSelectedEvent(null)}
          onSuccess={() => {
            setSelectedEvent(null);
            navigate('/bookings');
          }}
        />
      )}
    </div>
  );
};
