export type Role = 'ATTENDEE' | 'ORGANIZER' | 'ADMIN';
export type EventKind = 'WORKSHOP' | 'HACKATHON' | 'CULTURAL';
export type DeliveryMode = 'IN_PERSON' | 'VIRTUAL';
export type PricingMode = 'STANDARD' | 'EARLY_BIRD' | 'DYNAMIC';
export type PaymentMethod = 'CARD' | 'UPI';

export interface AuthUser {
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: Role;
}

export interface TicketTier {
  id: number;
  tierName: string;
  basePrice: number;
  currentDynamicPrice: number;
  pricingLabel: string;
  totalSeats: number;
  availableSeats: number;
  occupancyPercent: number;
}

export interface EventItem {
  id: number;
  eventKind: EventKind;
  deliveryMode: DeliveryMode;
  title: string;
  description: string;
  category: string;
  tags: string;
  startTime: string;
  endTime: string;
  status: string;
  pricingMode: PricingMode;
  venueId?: number;
  hallName?: string;
  locationSummary: string;
  eventRules: string;
  organizerName: string;
  reminderSent: boolean;
  averageRating: number;
  feedbackCount: number;
  tiers: TicketTier[];
}

export interface Venue {
  id: number;
  name: string;
  address: string;
  city: string;
  maxCapacity: number;
}

export interface TicketPass {
  id: number;
  qrToken: string;
  qrCodeBase64: string;
  status: 'VALID' | 'CHECKED_IN' | 'CANCELLED';
  checkedInAt?: string;
}

export interface BookingItem {
  id: number;
  bookingReference: string;
  eventId: number;
  eventKind: EventKind;
  eventTitle: string;
  locationSummary: string;
  eventStartTime: string;
  tierName: string;
  quantity: number;
  totalAmount: number;
  status: 'CONFIRMED' | 'CANCELLED';
  transactionReference: string;
  canDownloadCertificate: boolean;
  tickets: TicketPass[];
}

export interface WaitlistItem {
  id: number;
  eventId: number;
  eventTitle: string;
  tierName: string;
  requestedQuantity: number;
  status: 'WAITING' | 'PROMOTED' | 'EXPIRED';
  createdAt: string;
}

export interface CheckInResult {
  valid: boolean;
  message: string;
  eventTitle: string;
  attendeeName: string;
  tierName: string;
  checkedInAt?: string;
}

export interface FeedbackItem {
  id: number;
  eventId: number;
  attendeeName: string;
  rating: number;
  comment: string;
  createdAt: string;
}

export interface EventMetric {
  eventId: number;
  eventKind: EventKind;
  title: string;
  totalCapacity: number;
  registrations: number;
  attendance: number;
  occupancyPercent: number;
  averageRating: number;
  revenue: number;
}

export interface OrganizerAnalytics {
  totalEvents: number;
  totalRegistrations: number;
  totalAttendance: number;
  overallAverageRating: number;
  totalRevenue: number;
  eventBreakdown: EventMetric[];
}

export interface UserSummary {
  id: number;
  fullName: string;
  email: string;
  phone: string;
  role: Role;
  organizationName?: string;
}

export interface NotificationLogItem {
  id: number;
  channel: 'EMAIL' | 'SMS';
  recipient: string;
  subject: string;
  message: string;
  sentAt: string;
}

export interface AdminOverview {
  totalUsers: number;
  totalEvents: number;
  totalVenues: number;
  totalBookings: number;
  totalCheckedIn: number;
  totalPlatformRevenue: number;
  topEvents: EventMetric[];
}
