export type UserRole = 'CLIENT' | 'ADMIN';
export type SeatType = 'STANDARD' | 'COUPLE';
export type ScreeningTechnology = 'REGULAR' | 'THREE_D' | 'IMAX';
export type ReservationStatus = 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'EXPIRED';
export type FileFormat = 'json' | 'xml';

export interface AuthResponse {
  token: string;
  email: string;
  role: UserRole;
}

export interface Credentials {
  email: string;
  password: string;
}

export interface Film {
  id: number;
  title: string;
  description: string;
  durationMinutes: number;
  genre: string;
}

export type FilmRequest = Omit<Film, 'id'>;

export interface Hall {
  id: number;
  name: string;
}

export type HallRequest = Omit<Hall, 'id'>;

export interface Seat {
  id: number;
  hallId: number;
  row: number;
  number: number;
  type: SeatType;
}

export type SeatRequest = Omit<Seat, 'id' | 'hallId'>;

export interface Screening {
  id: number;
  filmId: number;
  hallId: number;
  startTime: string;
  endTime: string;
  technology: ScreeningTechnology;
  basePrice: number;
}

export type ScreeningRequest = Omit<Screening, 'id' | 'endTime'>;

export interface SeatAvailability {
  seatId: number;
  row: number;
  number: number;
  type: SeatType;
  price: number;
  available: boolean;
}

export interface ReservedSeat {
  seatId: number;
  row: number;
  number: number;
  type: SeatType;
  price: number;
}

export interface Reservation {
  id: number;
  userId: number;
  userEmail: string;
  screeningId: number;
  status: ReservationStatus;
  totalPrice: number;
  createdAt: string;
  paymentDeadline: string;
  confirmedAt: string | null;
  seats: ReservedSeat[];
}

export interface CreateReservationRequest {
  screeningId: number;
  seatIds: number[];
}

export interface PaymentRequest {
  cardHolder: string;
  cardNumber: string;
  expiryDate: string;
  cvv: string;
}

export interface HallImportResult {
  hallsCreated: number;
  seatsCreated: number;
}

export interface ScreeningFilter {
  filmId?: number;
  date?: string;
}
