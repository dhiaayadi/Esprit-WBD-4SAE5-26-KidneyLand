import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { HospitalizationService } from '../../../service/hospitalization/hospitalization';
import { environment } from '../../../../environments/environment';
@Component({
  selector: 'app-patient-history',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './patient-history.html',
  styleUrls: ['./patient-history.css']
})
export class PatientHistoryComponent implements OnInit {
  searchId: string = '';
  historyList: any[] = [];
  hasSearched: boolean = false;
  isLoading: boolean = false;
  departmentNames: { [key: string]: string } = {};

  constructor(
    private hospitalizationService: HospitalizationService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadDepartments();
  }

  loadDepartments() {
    this.http.get<any[]>(`${environment.apiUrl}/departments`).subscribe({
      next: (depts) => {
        depts.forEach(d => {
          const id = d.id || d._id;
          if (id) this.departmentNames[id] = d.name;
        });
      }
    });
  }

  onSearch() {
    if (!this.searchId.trim()) return;
    this.isLoading = true;
    this.hospitalizationService.getPatientHistory(this.searchId).subscribe({
      next: (data) => {
        this.historyList = data.sort((a: any, b: any) =>
          new Date(b.admissionDate).getTime() - new Date(a.admissionDate).getTime()
        );
        this.hasSearched = true;
        this.isLoading = false;
      },
      error: (err) => {
        this.historyList = [];
        this.hasSearched = true;
        this.isLoading = false;
      }
    });
  }

  calculateDuration(admissionDate: string, dischargeDate: string | null): string {
    if (!dischargeDate) return 'Active';
    const start = new Date(admissionDate);
    const end = new Date(dischargeDate);
    const diffDays = Math.ceil(Math.abs(end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24));
    return diffDays <= 1 ? '1 Day' : `${diffDays} Days`;
  }
}
