import axios from 'axios';
import type {
  AdminOverview,
  AuthUser,
  BookingItem,
  CheckInResult,
  DeliveryMode,
  EventItem,
  EventKind,
  FeedbackItem,
  NotificationLogItem,
  OrganizerAnalytics,
  PaymentMethod,
  PricingMode,
  Role,
  UserSummary,
  Venue,
  WaitlistItem,
} from '../types';

const api = axios.create({
  baseURL: '/api',
});

api.interceptors.request.use((config) => {
  const raw = localStorage.getItem('sems_auth');
  if (raw) {
    const user: AuthUser = JSON.parse(raw);
    config.headers.Authorization = `Bearer ${user.token}`;
  }
  return config;
});

export const authApi = {
  login: async (email: string, password: string, phone: string) => {
    const { data } = await api.post<AuthUser>('/auth/login', { email, password, phone });
    return data;
  },
  register: async (payload: {
    fullName: string;
    email: string;
    password: string;
    phone: string;
    role: Role;
    organizationName?: string;
    interests?: string[];
  }) => {
    const { data } = await api.post<AuthUser>('/auth/register', payload);
    return data;
  },
};

export const eventApi = {
  list: async (params?: { category?: string; venueId?: number; date?: string; q?: string }) => {
    const { data } = await api.get<EventItem[]>('/events', {
      params: {
        category: params?.category || undefined,
        venueId: params?.venueId || undefined,
        date: params?.date || undefined,
        q: params?.q || undefined,
      },
    });
    return data;
  },
  recommendations: async () => {
    const { data } = await api.get<EventItem[]>('/events/recommendations');
    return data;
  },
  organizerEvents: async () => {
    const { data } = await api.get<EventItem[]>('/events/organizer');
    return data;
  },
  create: async (payload: {
    eventKind: EventKind;
    deliveryMode: DeliveryMode;
    title: string;
    description: string;
    category: string;
    tags: string;
    startTime: string;
    endTime: string;
    pricingMode: PricingMode;
    venueId?: number;
    hallName?: string;
    platform?: string;
    streamUrl?: string;
    instructorName?: string;
    materialFee?: number;
    theme?: string;
    minTeamSize?: number;
    maxTeamSize?: number;
    prizePool?: number;
    headliner?: string;
    ageRestriction?: string;
    tiers: { tierName: string; basePrice: number; totalSeats: number }[];
  }) => {
    const { data } = await api.post<EventItem>('/events', payload);
    return data;
  },
  sendReminders: async (eventId: number) => {
    const { data } = await api.post<{ message: string; notifiedRegistrations: number }>(
      `/events/${eventId}/reminders`
    );
    return data;
  },
  venues: async () => {
    const { data } = await api.get<Venue[]>('/venues');
    return data;
  },
};

export const bookingApi = {
  create: async (payload: {
    eventId: number;
    tierId: number;
    quantity: number;
    paymentMethod: PaymentMethod;
  }) => {
    const { data } = await api.post<BookingItem>('/bookings', payload);
    return data;
  },
  cancel: async (bookingId: number) => {
    const { data } = await api.post<BookingItem>(`/bookings/${bookingId}/cancel`);
    return data;
  },
  myBookings: async () => {
    const { data } = await api.get<BookingItem[]>('/bookings/my');
    return data;
  },
  joinWaitlist: async (eventId: number, tierId: number, requestedQuantity: number) => {
    const { data } = await api.post<{ message: string }>('/bookings/waitlist', {
      eventId,
      tierId,
      requestedQuantity,
    });
    return data;
  },
  myWaitlist: async () => {
    const { data } = await api.get<WaitlistItem[]>('/bookings/waitlist/my');
    return data;
  },
  downloadCertificate: async (bookingId: number) => {
    const { data } = await api.get<Blob>(`/certificates/booking/${bookingId}`, {
      responseType: 'blob',
    });
    const url = window.URL.createObjectURL(new Blob([data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `SEMS-Certificate-${bookingId}.pdf`);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};

export const feedbackApi = {
  submit: async (eventId: number, rating: number, comment: string) => {
    const { data } = await api.post<FeedbackItem>('/feedback', { eventId, rating, comment });
    return data;
  },
  listForEvent: async (eventId: number) => {
    const { data } = await api.get<FeedbackItem[]>(`/events/${eventId}/feedback`);
    return data;
  },
};

export const organizerApi = {
  analytics: async () => {
    const { data } = await api.get<OrganizerAnalytics>('/analytics/organizer');
    return data;
  },
  verifyCheckIn: async (qrToken: string) => {
    const { data } = await api.post<CheckInResult>('/checkin/verify', { qrToken });
    return data;
  },
};

export const adminApi = {
  overview: async () => {
    const { data } = await api.get<AdminOverview>('/admin/overview');
    return data;
  },
  users: async () => {
    const { data } = await api.get<UserSummary[]>('/admin/users');
    return data;
  },
  createVenue: async (payload: { name: string; address: string; city: string; maxCapacity: number }) => {
    const { data } = await api.post<Venue>('/admin/venues', payload);
    return data;
  },
  notifications: async () => {
    const { data } = await api.get<NotificationLogItem[]>('/admin/notifications');
    return data;
  },
};
