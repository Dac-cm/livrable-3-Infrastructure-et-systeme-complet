import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import {
  CarHmsApiService,
  User,
  Hike,
  HikerNotification,
  TrailUsageReport,
  RegisterRequest,
  CreateHikeRequest,
  UpdateHikerRequest
} from './services/car-hms-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  user: User | null = null;
  hikes: Hike[] = [];
  notifications: HikerNotification[] = [];
  report: TrailUsageReport | null = null;

  loading = false;
  message = '';
  error = '';

  loginEmail = '';
  loginPassword = '';

  registration: RegisterRequest = {
    invitationCode: '',
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phone: '',
    address: '',
    dateOfBirth: '',
    emergencyContactName: '',
    emergencyContactPhone: '',
    skillLevel: 'BEGINNER',
    liabilityWaiverAccepted: false,
    guardianAcceptance: false,
    guardianName: null
  };

  showRegistration = false;

  profile: UpdateHikerRequest = {
    firstName: '',
    lastName: '',
    phone: '',
    address: '',
    emergencyContactName: '',
    emergencyContactPhone: ''
  };

  cancelReason = '';

  hikeForm: CreateHikeRequest = {
    trailId: 'trail-easy',
    title: '',
    description: '',
    date: '',
    startTime: '09:00',
    durationMinutes: 120,
    registrationDeadline: '',
    capacity: 10
  };

  reportTrailId = 'trail-easy';
  reportStartDate = '';
  reportEndDate = '';

  readonly trails = [
    { id: 'trail-easy', name: 'Easy Trail' },
    { id: 'trail-moderate', name: 'Moderate Trail' },
    { id: 'trail-difficult', name: 'Difficult Trail' }
  ];

  constructor(private api: CarHmsApiService) {}

  ngOnInit(): void {
    this.api.currentUser().subscribe({
      next: user => {
        this.user = user;
        this.loadHikes();
        this.loadNotifications();
      },
      error: () => this.loadHikes()
    });
  }

  login(): void {
    this.clearMessages();
    this.api.login({
      email: this.loginEmail,
      password: this.loginPassword
    }).subscribe({
      next: user => {
        this.user = user;
        this.loadNotifications();
        this.loginPassword = '';
        this.message = 'Login successful.';
        this.loadHikes();
      },
      error: err => this.showError(err, 'Login failed.')
    });
  }

  logout(): void {
    this.api.logout().subscribe({
      next: () => {
        this.user = null;
        this.notifications = [];
        this.report = null;
        this.message = 'You have been logged out.';
        this.loadHikes();
      },
      error: err => this.showError(err, 'Logout failed.')
    });
  }

  register(): void {
    this.clearMessages();
    this.api.register(this.registration).subscribe({
      next: () => {
        this.message = 'Registration successful. You can now log in.';
        this.showRegistration = false;
        this.registration = {
          ...this.registration,
          password: '',
          invitationCode: ''
        };
      },
      error: err => this.showError(err, 'Registration failed.')
    });
  }

  loadHikes(): void {
    this.api.browseHikes().subscribe({
      next: hikes => this.hikes = hikes,
      error: err => this.showError(err, 'Could not load hikes.')
    });
  }

  loadNotifications(): void {
    if (!this.user) {
      this.notifications = [];
      return;
    }

    this.api.getNotifications().subscribe({
      next: notifications => this.notifications = notifications,
      error: err => this.showError(err, 'Could not load your notifications.')
    });
  }

  signUp(hike: Hike): void {
    this.clearMessages();
    this.api.signUp(hike.hikeId).subscribe({
      next: () => {
        this.message = 'You have signed up for the hike.';
        this.loadHikes();
      },
      error: err => this.showError(err, 'Signup failed.')
    });
  }

  cancelSignup(hike: Hike): void {
    this.clearMessages();
    this.api.cancelSignUp(hike.hikeId).subscribe({
      next: () => {
        this.message = 'Your signup has been cancelled.';
        this.loadHikes();
      },
      error: err => this.showError(err, 'Could not cancel signup.')
    });
  }

  updateProfile(): void {
    if (!this.user) return;

    this.clearMessages();
    const changes = Object.fromEntries(
      Object.entries(this.profile).filter(([, value]) => value?.trim())
    ) as UpdateHikerRequest;

    if (Object.keys(changes).length === 0) {
      this.error = 'Enter at least one profile field to update.';
      return;
    }

    this.api.updateHiker(this.user.hikerId, changes).subscribe({
      next: () => this.message = 'Your profile has been updated.',
      error: err => this.showError(err, 'Could not update your profile.')
    });
  }

  cancelHike(hike: Hike): void {
    if (!this.cancelReason.trim()) {
      this.error = 'Enter a reason before cancelling the hike.';
      return;
    }

    this.clearMessages();
    this.api.cancelHike(hike.hikeId, this.cancelReason).subscribe({
      next: () => {
        this.message = 'The hike has been cancelled.';
        this.cancelReason = '';
        this.loadHikes();
      },
      error: err => this.showError(err, 'Could not cancel the hike. Only its organizer or an administrator can do this.')
    });
  }

  createHike(): void {
    this.clearMessages();
    const request: CreateHikeRequest = {
      ...this.hikeForm,
      registrationDeadline: this.hikeForm.registrationDeadline.replace('T', 'T')
    };

    this.api.createHike(request).subscribe({
      next: () => {
        this.message = 'Hike created successfully.';
        this.hikeForm.title = '';
        this.hikeForm.description = '';
        this.loadHikes();
      },
      error: err => this.showError(err, 'Could not create hike.')
    });
  }

  loadReport(): void {
    this.clearMessages();
    this.report = null;
    this.api.trailUsageReport(
      this.reportTrailId,
      this.reportStartDate,
      this.reportEndDate
    ).subscribe({
      next: report => this.report = report,
      error: err => this.showError(err, 'Could not generate report.')
    });
  }

  closeExpiredHikes(): void {
    this.clearMessages();
    this.api.closeExpiredHikes().subscribe({
      next: result => {
        this.message = result.message;
        this.loadHikes();
      },
      error: err => this.showError(err, 'Could not process expired hikes.')
    });
  }

  sendTomorrowReminders(): void {
    this.clearMessages();
    this.api.sendTomorrowReminders().subscribe({
      next: result => this.message = result.message,
      error: err => this.showError(err, 'Could not process tomorrow reminders.')
    });
  }

  private clearMessages(): void {
    this.message = '';
    this.error = '';
  }

  private showError(err: HttpErrorResponse, fallback: string): void {
    this.error = err.error?.error || err.error?.message || fallback;
  }
}
