import { Component, Input, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HospitalizationService } from '../../service/hospitalization/hospitalization';
import { finalize } from 'rxjs/operators';

@Component({
  selector: 'app-clinical-timeline',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './clinical-timeline.html',
  styleUrls: ['./clinical-timeline.css']
})
export class ClinicalTimelineComponent implements OnInit {
  @Input() hospitalizationId!: string; // L'ID passé par le composant parent

  hospitalization: any = null;
  timelineEvents: any[] = [];
  isLoading: boolean = false;

  constructor(
    private hospitalizationService: HospitalizationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    if (this.hospitalizationId) {
      this.loadTimeline();
    }
  }

  loadTimeline() {
    this.isLoading = true;
    this.hospitalizationService.getHospitalizationById(this.hospitalizationId)
      .pipe(finalize(() => { this.isLoading = false; this.cdr.detectChanges(); }))
      .subscribe({
        next: (data) => {
          this.hospitalization = data;
          this.buildTimeline(data);
        },
        error: (err) => console.error('Erreur timeline', err)
      });
  }

  private buildTimeline(data: any) {
    const events = [];

    // 1. Événement d'admission
    events.push({
      date: data.admissionDate,
      type: 'ADMISSION',
      title: 'Patient Admitted',
      content: `Reason: ${data.reason}`,
      icon: 'fa-hospital-user',
      color: '#0d6efd'
    });

    // 2. Événements des rapports médicaux
    if (data.reports) {
      data.reports.forEach((report: any) => {
        events.push({
          date: report.reportDate,
          type: 'REPORT',
          title: report.diagnosis || 'Medical Update',
          content: report.notes,
          treatments: report.treatmentsPerformed,
          icon: 'fa-file-medical',
          color: '#6610f2'
        });
      });
    }

    // 3. Événement de sortie (si applicable)
    if (data.status === 'Discharged') {
      events.push({
        date: data.dischargeDate,
        type: 'DISCHARGE',
        title: 'Patient Discharged',
        content: `Stay duration: ${data.totalStayDays} days`,
        icon: 'fa-door-open',
        color: '#198754'
      });
    }

    // Trier par date (du plus récent au plus ancien)
    this.timelineEvents = events.sort((a, b) =>
      new Date(b.date).getTime() - new Date(a.date).getTime()
    );
  }
}
