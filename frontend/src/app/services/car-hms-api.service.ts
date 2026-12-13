import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface User {
  hikerId: string;
  email: string;
  fullName: string | null;
  role: string;
  isOrganizer: boolean;
}

export interface Hike {
  hikeId: string;
  title: string;
  date: string;
  startTime: string;
  trailName: string;
  organizerName: string;
  organizerId: string;
  remainingPlaces: number;
  matchesSkillLevel: boolean | null;
}

export interface HikerNotification {
  id: string;
  subject: string;
  body: string;
}

export interface TrailUsageReport {
  trailId: string;
  trailName: string;
  startDate: string;
  endDate: string;
  numberOfHikes: number;
  numberOfParticipants: number;
  numberOfCancelledHikes: number;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  invitationCode: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone: string;
  address: string;
  dateOfBirth: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  skillLevel: string;
  liabilityWaiverAccepted: boolean;
  guardianAcceptance: boolean;
  guardianName: string | null;
}

export interface UpdateHikerRequest {
  firstName?: string;
  lastName?: string;
  phone?: string;
  address?: string;
  emergencyContactName?: string;
  emergencyContactPhone?: string;
}

export interface CreateHikeRequest {
  trailId: string;
  title: string;
  description: string;
  date: string;
  startTime: string;
  durationMinutes: number;
  registrationDeadline: string;
  capacity: number;
}

@Injectable({ providedIn: 'root' })
export class CarHmsApiService {
  private readonly baseUrl = '/api';

  constructor(private http: HttpClient) {}

  login(request: LoginRequest): Observable<User> {
    return this.http.post<User>(
      `${this.baseUrl}/auth/login`,
      request,
      { withCredentials: true }
    );
  }

  logout(): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/auth/logout`,
      {},
      { withCredentials: true }
    );
  }

  currentUser(): Observable<User> {
    return this.http.get<User>(
      `${this.baseUrl}/auth/me`,
      { withCredentials: true }
    );
  }

  register(request: RegisterRequest): Observable<{ hikerId: string }> {
    return this.http.post<{ hikerId: string }>(
      `${this.baseUrl}/hikers`,
      request
    );
  }

  getNotifications(): Observable<HikerNotification[]> {
    return this.http.get<HikerNotification[]>(
      `${this.baseUrl}/notifications`,
      { withCredentials: true }
    );
  }

  browseHikes(): Observable<Hike[]> {
    return this.http.get<Hike[]>(`${this.baseUrl}/hikes`);
  }

  createHike(request: CreateHikeRequest): Observable<{ hikeId: string }> {
    return this.http.post<{ hikeId: string }>(
      `${this.baseUrl}/hikes`,
      request,
      { withCredentials: true }
    );
  }

  signUp(hikeId: string): Observable<{ registrationId: string }> {
    return this.http.post<{ registrationId: string }>(
      `${this.baseUrl}/hikes/${encodeURIComponent(hikeId)}/signup`,
      {},
      { withCredentials: true }
    );
  }

  cancelSignUp(hikeId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.baseUrl}/hikes/${encodeURIComponent(hikeId)}/signup`,
      { withCredentials: true }
    );
  }

  updateHiker(hikerId: string, request: UpdateHikerRequest): Observable<void> {
    return this.http.put<void>(
      `${this.baseUrl}/hikers/${encodeURIComponent(hikerId)}`,
      request,
      { withCredentials: true }
    );
  }

  cancelHike(hikeId: string, reason: string): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/hikes/${encodeURIComponent(hikeId)}/cancel`,
      { reason },
      { withCredentials: true }
    );
  }

  trailUsageReport(
    trailId: string,
    startDate: string,
    endDate: string
  ): Observable<TrailUsageReport> {
    const params = new HttpParams()
      .set('trailId', trailId)
      .set('startDate', startDate)
      .set('endDate', endDate);

    return this.http.get<TrailUsageReport>(
      `${this.baseUrl}/admin/reports/trail-usage`,
      { params, withCredentials: true }
    );
  }

  closeExpiredHikes(): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(
      `${this.baseUrl}/admin/scheduler/close-expired`,
      {},
      { withCredentials: true }
    );
  }

  sendTomorrowReminders(): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(
      `${this.baseUrl}/admin/scheduler/send-tomorrow-reminders`,
      {},
      { withCredentials: true }
    );
  }
}
