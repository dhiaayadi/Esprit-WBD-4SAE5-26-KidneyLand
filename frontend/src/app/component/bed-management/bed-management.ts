import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DragDropModule, CdkDragDrop } from '@angular/cdk/drag-drop';
import { HttpClient } from '@angular/common/http';
import { HospitalizationService } from '../../service/hospitalization/hospitalization';
import { environment } from '../../../environments/environment';
import { finalize } from 'rxjs/operators';
import Swal from 'sweetalert2';
// Importez votre composant Timeline ici s'il est dans un autre fichier
import { ClinicalTimelineComponent } from '../clinical-timeline/clinical-timeline';

@Component({
  selector: 'app-bed-management',
  standalone: true,
  imports: [CommonModule, FormsModule, DragDropModule, ClinicalTimelineComponent],
  templateUrl: './bed-management.html',
  styleUrls: ['./bed-management.css']
})
export class BedManagementComponent implements OnInit {
  departments: any[] = [];
  selectedDepartmentId: string = '';
  layout: any = null;
  isLoading: boolean = false;

  // Pour le Side-Panel
  selectedHospitalizationId: string | null = null;

  constructor(
    private http: HttpClient,
    private hospitalizationService: HospitalizationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadDepartments();
  }

  loadDepartments() {
    this.http.get<any[]>(`${environment.apiUrl}/departments`).subscribe({
      next: (data) => {
        this.departments = data;
        if (this.departments && this.departments.length > 0) {
          this.selectedDepartmentId = this.departments[0].id || this.departments[0]._id;
          this.loadLayout();
        }
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erreur départements', err);
        Swal.fire('Error', 'Could not load departments', 'error');
      }
    });
  }

  loadLayout() {
    if (!this.selectedDepartmentId) return;
    this.isLoading = true;
    this.cdr.detectChanges();

    this.hospitalizationService.getDepartmentLayout(this.selectedDepartmentId)
      .pipe(finalize(() => {
        this.isLoading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (data) => {
          this.layout = data;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Erreur layout', err);
          Swal.fire('Error', 'Unable to load floor plan', 'error');
        }
      });
  }

  // --- Gestion du Side Panel ---
  openPatientDetails(bed: any) {
    if (bed.occupied && bed.currentHospitalizationId) {
      this.selectedHospitalizationId = bed.currentHospitalizationId;
      this.cdr.detectChanges();
    }
  }

  closeSidePanel() {
    this.selectedHospitalizationId = null;
    this.cdr.detectChanges();
  }

  onDepartmentChange() {
    this.loadLayout();
  }

  async onDrop(event: CdkDragDrop<any>) {
    const previousBed = event.previousContainer.data;
    const targetBed = event.container.data;

    if (event.previousContainer === event.container) return;

    if (targetBed.occupied) {
      Swal.fire({ icon: 'warning', title: 'Bed Occupied', text: `Bed ${targetBed.bedNumber} is already taken.` });
      return;
    }

    const hospId = previousBed.currentHospitalizationId;
    if (!hospId) return;

    const result = await Swal.fire({
      title: 'Confirm Transfer?',
      text: `Move patient to Bed ${targetBed.bedNumber}?`,
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Yes, transfer'
    });

    if (result.isConfirmed) {
      this.applyLocalTransfer(previousBed, targetBed);
      this.hospitalizationService.transferPatientBed(hospId, this.selectedDepartmentId, targetBed.bedNumber)
        .subscribe({
          next: () => {
            Swal.fire({ toast: true, position: 'bottom-end', icon: 'success', title: 'Transferred', showConfirmButton: false, timer: 2000 });
            this.loadLayout();
          },
          error: () => {
            Swal.fire('Error', 'Transfer failed', 'error');
            this.loadLayout();
          }
        });
    }
  }

  private applyLocalTransfer(oldBed: any, newBed: any) {
    newBed.occupied = true;
    newBed.currentHospitalizationId = oldBed.currentHospitalizationId;
    newBed.currentPatientId = oldBed.currentPatientId;
    oldBed.occupied = false;
    oldBed.currentHospitalizationId = null;
    oldBed.currentPatientId = null;
    this.cdr.detectChanges();
  }
}
